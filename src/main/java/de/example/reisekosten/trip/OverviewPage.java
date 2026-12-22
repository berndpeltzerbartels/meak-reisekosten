package de.example.reisekosten.trip;

import de.example.reisekosten.trip.TripViews.OverviewRow;
import dev.meak.Authenticated;
import dev.meak.ModelData;
import dev.meak.NullAllowed;
import dev.meak.Page;
import dev.meak.QueryParameter;
import dev.meak.UserId;
import java.util.List;

@Page("/uebersicht.html")
@Authenticated
class OverviewPage {
    private final TripService service;

    OverviewPage(TripService service) {
        this.service = service;
    }

    @ModelData("user")
    String user(@UserId String userId) {
        return userId;
    }

    @ModelData("monat")
    String monat(@QueryParameter("monat") @NullAllowed String monat) {
        return monat == null ? "" : monat;
    }

    @ModelData("status")
    String status(@QueryParameter("status") @NullAllowed String status) {
        return status == null ? "" : status;
    }

    @ModelData("rows")
    List<OverviewRow> rows(@UserId String userId,
                           @QueryParameter("monat") @NullAllowed String monat,
                           @QueryParameter("status") @NullAllowed String status) {
        return service.overview(userId, monat, status);
    }

    @ModelData("total")
    String total(@UserId String userId,
                 @QueryParameter("monat") @NullAllowed String monat,
                 @QueryParameter("status") @NullAllowed String status) {
        return service.overviewTotal(userId, monat, status);
    }
}
