package de.example.reisekosten.trip;

import dev.meak.validation.Mandatory;
import dev.meak.validation.MaxLength;
import java.time.LocalDate;

public class TripForm {
    @Mandatory
    @MaxLength(254)
    public String destination;
    @Mandatory
    @MaxLength(254)
    public String purpose;
    @Mandatory
    public LocalDate startDate;
    @Mandatory
    public LocalDate endDate;
}
