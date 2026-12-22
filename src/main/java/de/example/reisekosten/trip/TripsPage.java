package de.example.reisekosten.trip;

import dev.meak.Authenticated;
import dev.meak.ModelData;
import dev.meak.Page;
import dev.meak.UserId;

@Page("/trips.html")
@Authenticated
class TripsPage {

    @ModelData("user")
    String user(@UserId String userId) {
        return userId;
    }
}
