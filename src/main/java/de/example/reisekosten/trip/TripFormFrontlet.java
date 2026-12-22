package de.example.reisekosten.trip;

import dev.meak.Action;
import dev.meak.Authenticated;
import dev.meak.FormData;
import dev.meak.Frontlet;
import dev.meak.FrontletParameter;
import dev.meak.FrontletResponse;
import dev.meak.NullAllowed;
import dev.meak.UserId;

@Frontlet
@Authenticated
class TripFormFrontlet {
    private final TripService service;

    TripFormFrontlet(TripService service) {
        this.service = service;
    }

    @FormData("trip")
    TripForm form(@UserId String userId, @FrontletParameter("id") @NullAllowed Long id) {
        return service.tripForm(userId, id);
    }

    @Action("save")
    FrontletResponse save(@UserId String userId, @FrontletParameter("id") @NullAllowed Long id, @FormData("trip") TripForm form) {
        service.saveTrip(userId, id, form);
        return new FrontletResponse(TripListFrontlet.class);
    }

    @Action("cancel")
    FrontletResponse cancel() {
        return new FrontletResponse(TripListFrontlet.class);
    }
}
