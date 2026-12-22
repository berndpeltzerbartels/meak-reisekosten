package de.example.reisekosten.trip;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Pure business rules for dates, amounts, categories and receipts.
 * Free of framework code so that they can be unit tested directly.
 */
final class TripRules {

    static final String ENTWURF = "ENTWURF";
    static final String EINGEREICHT = "EINGEREICHT";
    static final String GENEHMIGT = "GENEHMIGT";
    static final String ABGELEHNT = "ABGELEHNT";

    static final List<String> KATEGORIEN =
            List.of("Fahrtkosten", "Übernachtung", "Verpflegung", "Bewirtung", "Sonstiges");

    static final BigDecimal MAX_AMOUNT = new BigDecimal("10000.00");
    private static final Set<String> RECEIPT_TYPES = Set.of("application/pdf", "image/png", "image/jpeg");
    private static final Map<String, String> STATUS_LABELS = Map.of(
            ENTWURF, "Entwurf",
            EINGEREICHT, "Eingereicht",
            GENEHMIGT, "Genehmigt",
            ABGELEHNT, "Abgelehnt");

    private TripRules() {}

    static String statusLabel(String status) {
        return STATUS_LABELS.getOrDefault(status, status);
    }

    /** Trips may be changed while they are drafts or after a rejection (correct and resubmit). */
    static boolean isEditable(String status) {
        return ENTWURF.equals(status) || ABGELEHNT.equals(status);
    }

    static boolean isKnownCategory(String category) {
        return category != null && KATEGORIEN.contains(category);
    }

    /** Returns a message key for an invalid trip period, or null. A one-day trip (start == end) is valid. */
    static String tripPeriodError(LocalDate start, LocalDate end) {
        if (start == null || end == null) return "trip.date.required";
        if (end.isBefore(start)) return "trip.date.order";
        return null;
    }

    /** True when the receipt date lies inside the trip period, both days included. */
    static boolean isWithinTrip(LocalDate date, LocalDate start, LocalDate end) {
        return date != null && !date.isBefore(start) && !date.isAfter(end);
    }

    /** Returns a message key for an invalid amount, or null. */
    static String amountError(BigDecimal amount) {
        if (amount == null) return "expense.amount.required";
        if (amount.signum() <= 0) return "expense.amount.positive";
        if (amount.stripTrailingZeros().scale() > 2) return "expense.amount.scale";
        if (amount.compareTo(MAX_AMOUNT) > 0) return "expense.amount.max";
        return null;
    }

    static boolean isAllowedReceiptType(String contentType) {
        return contentType != null && RECEIPT_TYPES.contains(contentType.toLowerCase(Locale.ROOT));
    }

    static String money(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(amount);
    }
}
