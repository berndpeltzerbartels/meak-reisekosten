package de.example.reisekosten.trip;

import dev.meak.Action;
import dev.meak.FormData;
import dev.meak.Frontlet;
import dev.meak.FrontletParameter;
import dev.meak.FrontletResponse;
import dev.meak.Roles;
import dev.meak.UserId;

@Frontlet
@Roles("MANAGER")
class RejectFrontlet {
    private final TripService service;

    RejectFrontlet(TripService service) {
        this.service = service;
    }

    @FormData("rejection")
    RejectionForm form() {
        return new RejectionForm();
    }

    @Action("reject")
    FrontletResponse reject(@UserId String managerId, @FrontletParameter("id") Long id,
                            @FormData("rejection") RejectionForm form) {
        service.reject(managerId, id, form.reason);
        return new FrontletResponse(ApprovalListFrontlet.class);
    }

    @Action("cancel")
    FrontletResponse cancel() {
        return new FrontletResponse(ApprovalListFrontlet.class);
    }
}
