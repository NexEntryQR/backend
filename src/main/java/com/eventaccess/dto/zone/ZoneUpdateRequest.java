package com.eventaccess.dto.zone;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ZoneUpdateRequest(
    @Size(max = 120) String name,
    @Min(1) Integer capacity
) {
}
