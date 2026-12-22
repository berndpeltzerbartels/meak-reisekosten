package de.example.reisekosten.trip;

import dev.meak.sql.CrudRepository;
import dev.meak.sql.Param;
import dev.meak.sql.Repository;
import dev.meak.sql.Select;
import java.util.List;

@Repository
public interface TripRepository extends CrudRepository<TripEntity, Long> {
    @Select("SELECT * FROM trips WHERE owner_id = {owner}")
    List<TripEntity> findByOwner(@Param("owner") String owner);

    @Select("SELECT * FROM trips WHERE status = {status} ORDER BY start_date DESC")
    List<TripEntity> findByStatus(@Param("status") String status);
}
