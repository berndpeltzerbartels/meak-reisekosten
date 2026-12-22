package de.example.reisekosten.trip;

import de.example.reisekosten.trip.TripViews.ApprovalRow;
import de.example.reisekosten.trip.TripViews.OverviewRow;
import de.example.reisekosten.trip.TripViews.TripDetail;
import de.example.reisekosten.trip.TripViews.TripRow;
import java.util.List;

interface TripService {
    List<TripRow> myTrips(String userId);

    TripForm tripForm(String userId, Long id);

    Long saveTrip(String userId, Long id, TripForm form);

    void deleteTrip(String userId, Long id);

    TripDetail detail(String userId, Long id);

    void addExpense(String userId, Long tripId, ExpenseForm form);

    void deleteExpense(String userId, Long expenseId);

    void submit(String userId, Long tripId);

    List<ApprovalRow> submitted();

    void approve(String managerId, Long tripId);

    void reject(String managerId, Long tripId, String reason);

    List<OverviewRow> overview(String userId, String month, String status);

    String overviewTotal(String userId, String month, String status);
}
