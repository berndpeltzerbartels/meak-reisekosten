package de.example.reisekosten.trip;

import dev.meak.UploadedFile;
import dev.meak.context.AppContextInitializedEvent;
import dev.meak.context.Component;
import dev.meak.context.EventListener;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.imageio.ImageIO;

/** Fictive demo data for local testing. Runs only when the trips table is still empty. */
@Component
class DemoData {

    private final TripService service;
    private final TripRepository trips;

    DemoData(TripService service, TripRepository trips) {
        this.service = service;
        this.trips = trips;
    }

    @EventListener
    public void seed(AppContextInitializedEvent event) {
        if (!trips.findAll().isEmpty()) return;

        // Anna: approved trip
        Long hamburg = trip("anna", "Hamburg", "Kundentermin Logistik-Partner",
                LocalDate.of(2026, 11, 24), LocalDate.of(2026, 11, 26));
        expense("anna", hamburg, LocalDate.of(2026, 11, 24), "Fahrtkosten", "89.90", "Zugticket");
        expense("anna", hamburg, LocalDate.of(2026, 11, 24), "Übernachtung", "129.00", "Hotel Beispiel");
        expense("anna", hamburg, LocalDate.of(2026, 11, 25), "Verpflegung", "34.50", "Restaurant Beispiel");
        service.submit("anna", hamburg);
        service.approve("vera", hamburg);

        // Anna: submitted trip across a month boundary (30.11. to 02.12.)
        Long leipzig = trip("anna", "Leipzig", "Messebesuch Maschinenbau",
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 2));
        expense("anna", leipzig, LocalDate.of(2026, 11, 30), "Übernachtung", "110.00", "Hotel Messe");
        expense("anna", leipzig, LocalDate.of(2026, 12, 1), "Verpflegung", "42.80", "Mittagessen");
        expense("anna", leipzig, LocalDate.of(2026, 12, 2), "Fahrtkosten", "61.20", "Taxi");
        service.submit("anna", leipzig);

        // Anna: one-day draft
        Long muenchen = trip("anna", "München", "Schulung Datenschutz",
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 15));
        expense("anna", muenchen, LocalDate.of(2026, 12, 15), "Fahrtkosten", "45.00", "Zugticket");

        // Ben: rejected trip that needs correction
        Long koeln = trip("ben", "Köln", "Workshop Vertrieb",
                LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 9));
        expense("ben", koeln, LocalDate.of(2026, 12, 8), "Übernachtung", "149.00", "Hotel Rhein");
        expense("ben", koeln, LocalDate.of(2026, 12, 9), "Verpflegung", "27.40", "Imbiss");
        service.submit("ben", koeln);
        service.reject("vera", koeln, "Bitte den Hotelbeleg mit vollständiger Rechnungsadresse nachreichen.");
    }

    private Long trip(String owner, String destination, String purpose, LocalDate start, LocalDate end) {
        TripForm form = new TripForm();
        form.destination = destination;
        form.purpose = purpose;
        form.startDate = start;
        form.endDate = end;
        return service.saveTrip(owner, null, form);
    }

    private void expense(String owner, Long tripId, LocalDate date, String category, String amount, String title) {
        ExpenseForm form = new ExpenseForm();
        form.expenseDate = date;
        form.category = category;
        form.amount = new BigDecimal(amount);
        form.receipt = demoReceipt(title, amount + " EUR");
        service.addExpense(owner, tripId, form);
    }

    /** A small generated PNG so that the receipt preview has something to show. */
    private static UploadedFile demoReceipt(String title, String amount) {
        var image = new BufferedImage(640, 360, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(new Color(252, 250, 244));
        g.fillRect(0, 0, 640, 360);
        g.setColor(new Color(40, 40, 40));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        g.drawString("Beleg (Demo)", 40, 70);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 24));
        g.drawString(title, 40, 130);
        g.drawString(amount, 40, 170);
        g.dispose();
        try {
            var out = new ByteArrayOutputStream();
            ImageIO.write(image, "png", out);
            return new UploadedFile("receipt", title + ".png", "image/png", out.toByteArray());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
