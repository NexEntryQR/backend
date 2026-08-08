package com.eventaccess.dto.attendance;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ScanRequest(
    @NotNull @Positive Integer code
) {
}
