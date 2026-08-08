package com.eventaccess.dto.event;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EventCreateRequest(
    @NotBlank @Size(max = 160) String name,
    @NotBlank @Size(max = 200) String venue,
    String description,
    @NotNull @Future LocalDateTime startDatetime,
    @NotNull @Future LocalDateTime endDatetime
) {
}
