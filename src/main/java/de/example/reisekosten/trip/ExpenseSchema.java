package de.example.reisekosten.trip;

import dev.meak.ddl.Change;
import dev.meak.ddl.ChangeSet;
import dev.meak.ddl.DDL;

@ChangeSet("expenses")
public class ExpenseSchema {
    @Change("001-create")
    public void createExpenses(DDL ddl) {
        var table = ddl.createTable("expenses");
        table.addColumn("id").bigint().generatedIdentity().primaryKey();
        table.addColumn("trip_id").bigint().notNull();
        table.addColumn("expense_date").date().notNull();
        table.addColumn("category").varchar(50).notNull();
        table.addColumn("amount").decimal(12, 2).notNull();
        table.addColumn("receipt_name").varchar(254).notNull();
        table.addColumn("receipt_type").varchar(100).notNull();
    }
}
