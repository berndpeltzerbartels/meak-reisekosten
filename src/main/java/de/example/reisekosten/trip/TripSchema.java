package de.example.reisekosten.trip;

import dev.meak.ddl.Change;
import dev.meak.ddl.ChangeSet;
import dev.meak.ddl.DDL;

@ChangeSet("trips")
public class TripSchema {
    @Change("001-create")
    public void createTrips(DDL ddl) {
        var table = ddl.createTable("trips");
        table.addColumn("id").bigint().generatedIdentity().primaryKey();
        table.addColumn("owner_id").varchar(254).notNull();
        table.addColumn("destination").varchar(254).notNull();
        table.addColumn("purpose").varchar(254).notNull();
        table.addColumn("start_date").date().notNull();
        table.addColumn("end_date").date().notNull();
        table.addColumn("status").varchar(20).notNull();
        table.addColumn("decision_note").varchar(1000);
    }
}
