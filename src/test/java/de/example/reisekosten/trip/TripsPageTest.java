package de.example.reisekosten.trip;

import dev.meak.auth.UserAccountImpl;
import dev.meak.context.IntegrationTestContext;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripsPageTest {
    @Test
    void savesOnlyValidTripsAndRestrictsAccessToOwner() {
        var user = new UserAccountImpl();
        user.setUserId("anna");
        user.setPreferredUsername("anna");
        user.setRoles(Set.of("USER"));
        var context = IntegrationTestContext.builder()
                .withSingleton(TripsPage.class)
                .withSingleton(TripListFrontlet.class)
                .withSingleton(TripDetailFrontlet.class)
                .withSingleton(TripFormFrontlet.class)
                .withSingleton(TripServiceImpl.class)
                .withSingleton(TripMapperImpl.class)
                .withSingleton(TripRepository.class)
                .withSingleton(ExpenseRepository.class)
                .withSingleton(TripSchema.class)
                .withSingleton(ExpenseSchema.class)
                .withLoggedInUser(user)
                .build();
        var trips = context.getSingleton(TripService.class);
        var doc = context.openPage("/trips.html").getDocument();
        doc.getElementById("add").click();
        doc.getInputElementById("destination").setValue("Kiel");
        doc.getInputElementById("purpose").setValue("Schulung");
        doc.getInputElementById("startDate").setValue("2028-02-29");
        doc.getInputElementById("endDate").setValue("2028-02-28");
        doc.getElementById("save").click();
        assertTrue(trips.myTrips("anna").isEmpty());
        doc.getInputElementById("endDate").setValue("2028-03-01");
        doc.getElementById("save").click();
        var id = trips.myTrips("anna").getFirst().id();
        assertTrue(trips.myTrips("ben").isEmpty());
        assertThrows(IllegalStateException.class, () -> trips.tripForm("ben", id));
        assertThrows(IllegalStateException.class, () -> trips.deleteTrip("ben", id));
        doc.getElementById("edit-" + id).click();
        assertEquals("Kiel", doc.getInputElementById("destination").getValue());
        doc.getInputElementById("destination").setValue("Bonn");
        doc.getElementById("save").click();
        assertEquals("Bonn", trips.myTrips("anna").getFirst().destination());
        doc.getElementById("delete-" + id).click();
        assertTrue(trips.myTrips("anna").isEmpty());
    }
}
