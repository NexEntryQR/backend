package com.eventaccess.mapper;

import com.eventaccess.dto.event.EventCreateRequest;
import com.eventaccess.dto.event.EventResponse;
import com.eventaccess.dto.event.EventSummaryResponse;
import com.eventaccess.entity.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Event toEntity(EventCreateRequest request);

    EventResponse toResponse(Event event);

    EventSummaryResponse toSummaryResponse(Event event);
}
