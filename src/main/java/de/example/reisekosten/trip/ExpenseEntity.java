package de.example.reisekosten.trip;

import dev.meak.sql.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity("expenses")
public class ExpenseEntity {
    public Long id;
    public Long tripId;
    public LocalDate expenseDate;
    public String category;
    public BigDecimal amount;
    public String receiptName;
    public String receiptType;
}
