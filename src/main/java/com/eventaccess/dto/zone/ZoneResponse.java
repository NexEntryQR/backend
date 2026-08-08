package com.eventaccess.dto.zone;

import com.eventaccess.entity.enums.ZoneType;
import java.time.LocalDateTime;

public record ZoneResponse(
    Long id,
    Long eventId,
    String name,
    ZoneType type,
    boolean regular,
    int capacity,
    int occupied,
    int available,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
