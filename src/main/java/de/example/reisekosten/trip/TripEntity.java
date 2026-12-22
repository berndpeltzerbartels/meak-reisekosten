package de.example.reisekosten.trip;

import dev.meak.sql.Entity;
import java.time.LocalDate;

@Entity("trips")
public class TripEntity {
    public Long id;
    public String ownerId;
    public String destination;
    public String purpose;
    public LocalDate startDate;
    public LocalDate endDate;
    public String status;
    public String decisionNote;
}
