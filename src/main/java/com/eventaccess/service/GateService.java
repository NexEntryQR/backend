package com.eventaccess.service;

import com.eventaccess.dto.gate.GateCreateRequest;
import com.eventaccess.dto.gate.GateResponse;
import java.util.List;

public interface GateService {

    GateResponse create(Long zoneId, GateCreateRequest request);

    List<GateResponse> findByEventId(Long eventId);

    List<GateResponse> findByZoneId(Long zoneId);

    GateResponse deactivate(Long gateId);
}
