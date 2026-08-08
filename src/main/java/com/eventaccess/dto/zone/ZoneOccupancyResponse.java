package com.eventaccess.dto.zone;

public record ZoneOccupancyResponse(
    Long id,
    String name,
    int capacity,
    int occupied,
    int available
) {
}
