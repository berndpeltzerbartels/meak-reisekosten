package de.example.reisekosten.trip;

import de.example.reisekosten.trip.TripViews.ApprovalRow;
import dev.meak.Action;
import dev.meak.ActionParameter;
import dev.meak.Frontlet;
import dev.meak.ModelData;
import dev.meak.RefreshOnUpdateEvents;
import dev.meak.Roles;
import dev.meak.UserId;
import java.util.List;

@Frontlet
@Roles("MANAGER")
@RefreshOnUpdateEvents("approvals-changed")
class ApprovalListFrontlet {
    private final TripService service;

    ApprovalListFrontlet(TripService service) {
        this.service = service;
    }

    @ModelData("items")
    List<ApprovalRow> items() {
        return service.submitted();
    }

    @Action("approve")
    @Roles("MANAGER")
    void approve(@UserId String managerId, @ActionParameter("id") Long id) {
        service.approve(managerId, id);
    }
}
