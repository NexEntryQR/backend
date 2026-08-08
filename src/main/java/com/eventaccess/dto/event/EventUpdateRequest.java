package com.eventaccess.dto.event;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EventUpdateRequest(
    @Size(max = 160) String name,
    @Size(max = 200) String venue,
    String description,
    @Future LocalDateTime startDatetime,
    @Future LocalDateTime endDatetime
) {
}
