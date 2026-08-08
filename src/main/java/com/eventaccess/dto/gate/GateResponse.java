package com.eventaccess.dto.gate;

import com.eventaccess.entity.enums.GateDirectionMode;

public record GateResponse(
    Long id,
    Long zoneId,
    String name,
    GateDirectionMode directionMode,
    boolean active
) {
}
