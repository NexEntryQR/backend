package com.eventaccess.dto.gate;

import com.eventaccess.entity.enums.GateDirectionMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GateCreateRequest(
    @NotBlank @Size(max = 120) String name,
    @NotNull GateDirectionMode directionMode
) {
}
