package de.example.reisekosten.trip;

import dev.meak.sql.CrudRepository;
import dev.meak.sql.Param;
import dev.meak.sql.Repository;
import dev.meak.sql.Select;
import java.util.List;

@Repository
public interface ExpenseRepository extends CrudRepository<ExpenseEntity, Long> {
    @Select("SELECT * FROM expenses WHERE trip_id = {trip}")
    List<ExpenseEntity> findByTrip(@Param("trip") Long trip);
}
