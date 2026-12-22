package de.example.reisekosten.trip;

import dev.meak.RefreshEventPublisher;
import dev.meak.UploadedFile;
import dev.meak.context.Component;
import dev.meak.validation.ValidationFailedException;
import de.example.reisekosten.trip.TripViews.ApprovalRow;
import de.example.reisekosten.trip.TripViews.ExpenseRow;
import de.example.reisekosten.trip.TripViews.OverviewRow;
import de.example.reisekosten.trip.TripViews.TripDetail;
import de.example.reisekosten.trip.TripViews.TripRow;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Component
class TripServiceImpl implements TripService {

    static final Path RECEIPTS = Path.of("data", "receipts");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMANY);

    private final TripMapper mapper;
    private final TripRepository trips;
    private final ExpenseRepository expenses;
    private final RefreshEventPublisher events;

    TripServiceImpl(TripMapper mapper, TripRepository trips, ExpenseRepository expenses, RefreshEventPublisher events) {
        this.mapper = mapper;
        this.trips = trips;
        this.expenses = expenses;
        this.events = events;
    }

    @Override
    public List<TripRow> myTrips(String userId) {
        return trips.findByOwner(userId).stream()
                .sorted(Comparator.comparing((TripEntity t) -> t.startDate).reversed())
                .map(this::tripRow)
                .toList();
    }

    @Override
    public TripForm tripForm(String userId, Long id) {
        if (id == null) return new TripForm();
        return mapper.toForm(owned(userId, id));
    }

    @Override
    public Long saveTrip(String userId, Long id, TripForm form) {
        String error = TripRules.tripPeriodError(form.startDate, form.endDate);
        if (error != null) throw new ValidationFailedException("/trip/endDate", error);

        TripEntity t;
        if (id == null) {
            t = new TripEntity();
            t.ownerId = userId;
            t.status = TripRules.ENTWURF;
        } else {
            t = owned(userId, id);
            if (!TripRules.isEditable(t.status)) throw new ValidationFailedException("/trip/destination", "trip.locked");
            for (ExpenseEntity e : expensesOf(id)) {
                if (!TripRules.isWithinTrip(e.expenseDate, form.startDate, form.endDate)) {
                    throw new ValidationFailedException("/trip/endDate", "trip.expenses.outside");
                }
            }
        }
        mapper.update(form, t);
        trips.save(t);
        return t.id;
    }

    @Override
    public void deleteTrip(String userId, Long id) {
        TripEntity t = owned(userId, id);
        if (!TripRules.ENTWURF.equals(t.status)) {
            throw new IllegalStateException("Nur Entwürfe können gelöscht werden.");
        }
        for (ExpenseEntity e : expensesOf(id)) {
            deleteReceipt(e.id);
            expenses.deleteById(e.id);
        }
        trips.deleteById(id);
    }

    @Override
    public TripDetail detail(String userId, Long id) {
        TripEntity t = owned(userId, id);
        List<ExpenseEntity> list = expensesOf(id);
        return new TripDetail(t.id, t.destination, t.purpose, period(t), t.status,
                TripRules.statusLabel(t.status), TripRules.money(sum(list)),
                TripRules.isEditable(t.status), TripRules.isEditable(t.status) && !list.isEmpty(),
                TripRules.ABGELEHNT.equals(t.status), noteOf(t),
                list.stream().map(this::expenseRow).toList());
    }

    @Override
    public void addExpense(String userId, Long tripId, ExpenseForm form) {
        TripEntity t = owned(userId, tripId);
        if (!TripRules.isEditable(t.status)) throw new ValidationFailedException("/expense/amount", "trip.locked");
        if (!TripRules.isWithinTrip(form.expenseDate, t.startDate, t.endDate)) {
            throw new ValidationFailedException("/expense/expenseDate", "expense.date.outside");
        }
        if (!TripRules.isKnownCategory(form.category)) {
            throw new ValidationFailedException("/expense/category", "expense.category.unknown");
        }
        String amountError = TripRules.amountError(form.amount);
        if (amountError != null) throw new ValidationFailedException("/expense/amount", amountError);

        UploadedFile receipt = form.receipt;
        if (receipt == null || receipt.getSize() == 0) {
            throw new ValidationFailedException("/expense/receipt", "expense.receipt.required");
        }
        if (!TripRules.isAllowedReceiptType(receipt.getContentType())) {
            throw new ValidationFailedException("/expense/receipt", "expense.receipt.type");
        }

        var e = new ExpenseEntity();
        e.tripId = tripId;
        e.expenseDate = form.expenseDate;
        e.category = form.category;
        e.amount = form.amount.setScale(2, RoundingMode.HALF_UP);
        e.receiptName = safeName(receipt.getFileName());
        e.receiptType = receipt.getContentType().toLowerCase(Locale.ROOT);
        expenses.save(e);
        writeReceipt(e.id, receipt.getBytes());
    }

    @Override
    public void deleteExpense(String userId, Long expenseId) {
        ExpenseEntity e = expenses.findById(expenseId)
                .orElseThrow(() -> new IllegalStateException("Die Ausgabe wurde nicht gefunden."));
        TripEntity t = owned(userId, e.tripId);
        if (!TripRules.isEditable(t.status)) throw new IllegalStateException("Diese Reise ist gesperrt.");
        expenses.deleteById(expenseId);
        deleteReceipt(expenseId);
    }

    @Override
    public void submit(String userId, Long tripId) {
        TripEntity t = owned(userId, tripId);
        if (!TripRules.isEditable(t.status)) throw new IllegalStateException("Diese Reise ist bereits eingereicht.");
        if (expensesOf(tripId).isEmpty()) {
            throw new IllegalStateException("Bitte erfassen Sie mindestens eine Ausgabe, bevor Sie einreichen.");
        }
        t.status = TripRules.EINGEREICHT;
        t.decisionNote = null;
        trips.save(t);
        events.publishToAllUsers("approvals-changed");
    }

    @Override
    public List<ApprovalRow> submitted() {
        return trips.findByStatus(TripRules.EINGEREICHT).stream()
                .sorted(Comparator.comparing((TripEntity t) -> t.startDate))
                .map(t -> {
                    var items = expensesOf(t.id);
                    return new ApprovalRow(t.id, t.ownerId, t.destination, t.purpose, period(t),
                            TripRules.money(sum(items)), items.stream().map(this::expenseRow).toList());
                })
                .toList();
    }

    @Override
    public void approve(String managerId, Long tripId) {
        TripEntity t = submittedTrip(tripId);
        t.status = TripRules.GENEHMIGT;
        t.decisionNote = null;
        trips.save(t);
        notifyDecision(t);
    }

    @Override
    public void reject(String managerId, Long tripId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new ValidationFailedException("/rejection/reason", "rejection.reason.required");
        }
        TripEntity t = submittedTrip(tripId);
        t.status = TripRules.ABGELEHNT;
        t.decisionNote = reason.trim();
        trips.save(t);
        notifyDecision(t);
    }

    @Override
    public List<OverviewRow> overview(String userId, String month, String status) {
        return hits(userId, month, status).stream()
                .map(h -> new OverviewRow(h.expense().expenseDate.format(DATE), h.trip().destination,
                        h.expense().category, TripRules.money(h.expense().amount), h.trip().status,
                        TripRules.statusLabel(h.trip().status)))
                .toList();
    }

    @Override
    public String overviewTotal(String userId, String month, String status) {
        return TripRules.money(hits(userId, month, status).stream()
                .map(h -> h.expense().amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    // ---------- helpers ----------

    private record Hit(TripEntity trip, ExpenseEntity expense) {}

    /** Expenses of the user, filtered by the receipt date's month and the trip status. */
    private List<Hit> hits(String userId, String monthParam, String statusParam) {
        YearMonth month = parseMonth(monthParam);
        String status = statusParam == null || statusParam.isBlank() ? null : statusParam;
        var result = new ArrayList<Hit>();
        for (TripEntity t : trips.findByOwner(userId)) {
            if (status != null && !status.equals(t.status)) continue;
            for (ExpenseEntity e : expensesOf(t.id)) {
                if (month != null && !YearMonth.from(e.expenseDate).equals(month)) continue;
                result.add(new Hit(t, e));
            }
        }
        result.sort(Comparator.comparing((Hit h) -> h.expense().expenseDate).thenComparing(h -> h.expense().id));
        return result;
    }

    private static YearMonth parseMonth(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private TripEntity owned(String userId, Long id) {
        if (id == null) throw new IllegalStateException("Die Reise wurde nicht gefunden.");
        TripEntity t = trips.findById(id)
                .orElseThrow(() -> new IllegalStateException("Die Reise wurde nicht gefunden."));
        if (!userId.equals(t.ownerId)) throw new IllegalStateException("Diese Reise gehört einer anderen Person.");
        return t;
    }

    private TripEntity submittedTrip(Long tripId) {
        TripEntity t = trips.findById(tripId)
                .orElseThrow(() -> new IllegalStateException("Die Reise wurde nicht gefunden."));
        if (!TripRules.EINGEREICHT.equals(t.status)) {
            throw new IllegalStateException("Nur eingereichte Reisen können entschieden werden.");
        }
        return t;
    }

    private void notifyDecision(TripEntity t) {
        events.publishToAllUsers("approvals-changed");
        events.publishToUser("trip-decided", t.ownerId);
    }

    private List<ExpenseEntity> expensesOf(Long tripId) {
        return expenses.findByTrip(tripId).stream()
                .sorted(Comparator.comparing((ExpenseEntity e) -> e.expenseDate).thenComparing(e -> e.id))
                .toList();
    }

    private static BigDecimal sum(List<ExpenseEntity> list) {
        return list.stream().map(e -> e.amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String period(TripEntity t) {
        return t.startDate.format(DATE) + " – " + t.endDate.format(DATE);
    }

    private static String noteOf(TripEntity t) {
        return t.decisionNote == null ? "" : t.decisionNote;
    }

    private TripRow tripRow(TripEntity t) {
        return new TripRow(t.id, t.destination, t.purpose, period(t), t.status,
                TripRules.statusLabel(t.status), TripRules.money(sum(expensesOf(t.id))),
                TripRules.isEditable(t.status), TripRules.ENTWURF.equals(t.status),
                TripRules.ABGELEHNT.equals(t.status), noteOf(t));
    }

    private ExpenseRow expenseRow(ExpenseEntity e) {
        return new ExpenseRow(e.id, e.expenseDate.format(DATE), e.category,
                TripRules.money(e.amount), e.receiptName, receiptUri(e));
    }

    private static String receiptUri(ExpenseEntity e) {
        Path file = RECEIPTS.resolve(e.id + ".bin");
        if (!Files.exists(file)) return "";
        try {
            return "data:" + e.receiptType + ";base64," + Base64.getEncoder().encodeToString(Files.readAllBytes(file));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static void writeReceipt(Long expenseId, byte[] bytes) {
        try {
            Files.createDirectories(RECEIPTS);
            Files.write(RECEIPTS.resolve(expenseId + ".bin"), bytes);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static void deleteReceipt(Long expenseId) {
        try {
            Files.deleteIfExists(RECEIPTS.resolve(expenseId + ".bin"));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** Keeps only harmless characters of the uploaded file name. */
    private static String safeName(String name) {
        String cleaned = name == null ? "Beleg" : name.replaceAll("[^\\p{L}\\p{N}._ -]", "_");
        return cleaned.length() > 120 ? cleaned.substring(cleaned.length() - 120) : cleaned;
    }
}
