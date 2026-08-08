package com.eventaccess.dto.event;

import com.eventaccess.entity.enums.EventStatus;
import java.time.LocalDateTime;

public record EventSummaryResponse(
    Long id,
    String name,
    EventStatus status,
    LocalDateTime startDatetime,
    LocalDateTime endDatetime
) {
}
