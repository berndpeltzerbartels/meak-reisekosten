package de.example.reisekosten.trip;

import de.example.reisekosten.trip.TripViews.TripDetail;
import dev.meak.Action;
import dev.meak.ActionParameter;
import dev.meak.Authenticated;
import dev.meak.FormData;
import dev.meak.Frontlet;
import dev.meak.FrontletParameter;
import dev.meak.FrontletResponse;
import dev.meak.ModelData;
import dev.meak.RefreshOnUpdateEvents;
import dev.meak.UserId;

@Frontlet
@Authenticated
@RefreshOnUpdateEvents("trip-decided")
class TripDetailFrontlet {
    private final TripService service;

    TripDetailFrontlet(TripService service) {
        this.service = service;
    }

    @ModelData("trip")
    TripDetail trip(@UserId String userId, @FrontletParameter("id") Long id) {
        return service.detail(userId, id);
    }

    @FormData("expense")
    ExpenseForm expense() {
        return new ExpenseForm();
    }

    @Action("addExpense")
    void addExpense(@UserId String userId, @FrontletParameter("id") Long id, @FormData("expense") ExpenseForm form) {
        service.addExpense(userId, id, form);
    }

    @Action("deleteExpense")
    void deleteExpense(@UserId String userId, @ActionParameter("expenseId") Long expenseId) {
        service.deleteExpense(userId, expenseId);
    }

    @Action("submit")
    void submit(@UserId String userId, @FrontletParameter("id") Long id) {
        service.submit(userId, id);
    }

    @Action("back")
    FrontletResponse back() {
        return new FrontletResponse(TripListFrontlet.class);
    }
}
