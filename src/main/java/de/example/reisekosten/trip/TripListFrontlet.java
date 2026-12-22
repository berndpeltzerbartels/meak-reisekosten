package de.example.reisekosten.trip;

import de.example.reisekosten.trip.TripViews.TripRow;
import dev.meak.Action;
import dev.meak.ActionParameter;
import dev.meak.Authenticated;
import dev.meak.Frontlet;
import dev.meak.ModelData;
import dev.meak.RefreshOnUpdateEvents;
import dev.meak.UserId;
import java.util.List;

@Frontlet
@Authenticated
@RefreshOnUpdateEvents("trip-decided")
class TripListFrontlet {
    private final TripService service;

    TripListFrontlet(TripService service) {
        this.service = service;
    }

    @ModelData("items")
    List<TripRow> items(@UserId String userId) {
        return service.myTrips(userId);
    }

    @Action("delete")
    void delete(@UserId String userId, @ActionParameter("id") Long id) {
        service.deleteTrip(userId, id);
    }
}
