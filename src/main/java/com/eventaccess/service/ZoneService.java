package com.eventaccess.service;

import com.eventaccess.dto.zone.ZoneCreateRequest;
import com.eventaccess.dto.zone.ZoneOccupancyResponse;
import com.eventaccess.dto.zone.ZoneResponse;
import com.eventaccess.dto.zone.ZoneUpdateRequest;
import java.util.List;

public interface ZoneService {

    ZoneResponse create(Long eventId, ZoneCreateRequest request);

    ZoneResponse update(Long id, ZoneUpdateRequest request);

    void delete(Long id);

    List<ZoneResponse> findByEventId(Long eventId);

    ZoneOccupancyResponse getOccupancy(Long zoneId);
}
