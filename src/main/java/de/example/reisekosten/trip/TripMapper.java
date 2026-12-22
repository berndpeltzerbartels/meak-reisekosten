package de.example.reisekosten.trip;

import dev.meak.context.Component;
import org.mapstruct.AfterMapping;
import org.mapstruct.AnnotateWith;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
@AnnotateWith(Component.class)
abstract class TripMapper {
    public abstract TripForm toForm(TripEntity row);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "decisionNote", ignore = true)
    public abstract void update(TripForm form, @MappingTarget TripEntity row);

    @AfterMapping
    protected void normalize(@MappingTarget TripEntity row) {
        row.destination = row.destination.trim();
        row.purpose = row.purpose.trim();
    }
}
