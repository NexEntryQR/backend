package com.eventaccess.mapper;

import com.eventaccess.dto.gate.GateCreateRequest;
import com.eventaccess.dto.gate.GateResponse;
import com.eventaccess.entity.Gate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GateMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "zone", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Gate toEntity(GateCreateRequest request);

    @Mapping(target = "zoneId", source = "zone.id")
    GateResponse toResponse(Gate gate);
}
