package com.eventaccess.dto.zone;

import com.eventaccess.entity.enums.ZoneType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ZoneCreateRequest(
    @NotBlank @Size(max = 120) String name,
    @NotNull ZoneType type,
    boolean regular,
    @Min(1) int capacity
) {
}
