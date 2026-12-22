package de.example.reisekosten.trip;

import java.util.List;

/** Presentation records for the templates. Dates and amounts are already formatted for German users. */
public final class TripViews {

    private TripViews() {}

    public record TripRow(Long id, String destination, String purpose, String period, String status,
                          String statusLabel, String total, boolean editable, boolean draft,
                          boolean rejected, String decisionNote) {}

    public record ExpenseRow(Long id, String date, String category, String amount,
                             String receiptName, String receiptUri) {}

    public record TripDetail(Long id, String destination, String purpose, String period, String status,
                             String statusLabel, String total, boolean editable, boolean submittable,
                             boolean rejected, String decisionNote, List<ExpenseRow> expenses) {}

    public record ApprovalRow(Long id, String owner, String destination, String purpose, String period,
                              String total, List<ExpenseRow> expenses) {}

    public record OverviewRow(String date, String destination, String category, String amount,
                              String status, String statusLabel) {}
}
