package de.example.reisekosten.trip;

import dev.meak.Upload;
import dev.meak.UploadedFile;
import dev.meak.validation.Mandatory;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseForm {
    @Mandatory
    public LocalDate expenseDate;
    @Mandatory
    public String category;
    @Mandatory
    public BigDecimal amount;
    @Upload(maxSize = 5 * 1024 * 1024)
    public UploadedFile receipt;
}
