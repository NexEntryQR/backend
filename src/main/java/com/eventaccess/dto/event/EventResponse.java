package com.eventaccess.dto.event;

import com.eventaccess.entity.enums.EventStatus;
import java.time.LocalDateTime;

public record EventResponse(
    Long id,
    String name,
    String venue,
    String description,
    LocalDateTime startDatetime,
    LocalDateTime endDatetime,
    EventStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
