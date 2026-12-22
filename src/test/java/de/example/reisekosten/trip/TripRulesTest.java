package de.example.reisekosten.trip;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripRulesTest {

    @Test
    void oneDayTripIsValid() {
        var day = LocalDate.of(2026, 12, 15);
        assertNull(TripRules.tripPeriodError(day, day));
    }

    @Test
    void endBeforeStartIsRejected() {
        assertEquals("trip.date.order",
                TripRules.tripPeriodError(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 11, 30)));
    }

    @Test
    void tripAcrossMonthBoundaryIsValid() {
        var start = LocalDate.of(2026, 11, 30);
        var end = LocalDate.of(2026, 12, 2);
        assertNull(TripRules.tripPeriodError(start, end));
        assertTrue(TripRules.isWithinTrip(LocalDate.of(2026, 11, 30), start, end));
        assertTrue(TripRules.isWithinTrip(LocalDate.of(2026, 12, 2), start, end));
        assertFalse(TripRules.isWithinTrip(LocalDate.of(2026, 12, 3), start, end));
        assertFalse(TripRules.isWithinTrip(LocalDate.of(2026, 11, 29), start, end));
    }

    @Test
    void amountRules() {
        assertEquals("expense.amount.required", TripRules.amountError(null));
        assertEquals("expense.amount.positive", TripRules.amountError(BigDecimal.ZERO));
        assertEquals("expense.amount.positive", TripRules.amountError(new BigDecimal("-1.00")));
        assertEquals("expense.amount.scale", TripRules.amountError(new BigDecimal("1.234")));
        assertNull(TripRules.amountError(new BigDecimal("89.90")));
        assertNull(TripRules.amountError(new BigDecimal("12.500")));
        assertEquals("expense.amount.max", TripRules.amountError(new BigDecimal("10000.01")));
    }

    @Test
    void receiptTypesAndStatusRules() {
        assertTrue(TripRules.isAllowedReceiptType("application/pdf"));
        assertTrue(TripRules.isAllowedReceiptType("image/PNG"));
        assertFalse(TripRules.isAllowedReceiptType("text/html"));
        assertTrue(TripRules.isEditable(TripRules.ENTWURF));
        assertTrue(TripRules.isEditable(TripRules.ABGELEHNT));
        assertFalse(TripRules.isEditable(TripRules.EINGEREICHT));
        assertFalse(TripRules.isEditable(TripRules.GENEHMIGT));
        assertTrue(TripRules.isKnownCategory("Verpflegung"));
        assertFalse(TripRules.isKnownCategory("Luxus"));
    }
}
