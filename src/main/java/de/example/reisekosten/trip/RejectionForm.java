package de.example.reisekosten.trip;

import dev.meak.validation.Mandatory;
import dev.meak.validation.MaxLength;

public class RejectionForm {
    @Mandatory
    @MaxLength(1000)
    public String reason;
}
