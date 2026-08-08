package com.eventaccess.mapper;

import com.eventaccess.dto.zone.ZoneCreateRequest;
import com.eventaccess.dto.zone.ZoneOccupancyResponse;
import com.eventaccess.dto.zone.ZoneResponse;
import com.eventaccess.entity.Zone;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ZoneMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "event", ignore = true)
    @Mapping(target = "occupied", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Zone toEntity(ZoneCreateRequest request);

    @Mapping(target = "eventId", source = "event.id")
    @Mapping(target = "available", expression = "java(zone.getCapacity() - zone.getOccupied())")
    ZoneResponse toResponse(Zone zone);

    @Mapping(target = "available", expression = "java(zone.getCapacity() - zone.getOccupied())")
    ZoneOccupancyResponse toOccupancyResponse(Zone zone);
}
