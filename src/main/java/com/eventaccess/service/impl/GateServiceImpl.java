package com.eventaccess.service.impl;

import com.eventaccess.dto.gate.GateCreateRequest;
import com.eventaccess.dto.gate.GateResponse;
import com.eventaccess.entity.Gate;
import com.eventaccess.entity.Zone;
import com.eventaccess.exception.ResourceNotFoundException;
import com.eventaccess.mapper.GateMapper;
import com.eventaccess.repository.EventRepository;
import com.eventaccess.repository.GateRepository;
import com.eventaccess.repository.ZoneRepository;
import com.eventaccess.service.GateService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GateServiceImpl implements GateService {

    private final EventRepository eventRepository;
    private final ZoneRepository zoneRepository;
    private final GateRepository gateRepository;
    private final GateMapper gateMapper;

    public GateServiceImpl(
        EventRepository eventRepository,
        ZoneRepository zoneRepository,
        GateRepository gateRepository,
        GateMapper gateMapper
    ) {
        this.eventRepository = eventRepository;
        this.zoneRepository = zoneRepository;
        this.gateRepository = gateRepository;
        this.gateMapper = gateMapper;
    }

    @Override
    @Transactional
    public GateResponse create(Long zoneId, GateCreateRequest request) {
        Zone zone = zoneRepository.findById(zoneId)
            .orElseThrow(() -> new ResourceNotFoundException("Zone %d was not found".formatted(zoneId)));
        Gate gate = gateMapper.toEntity(request);
        gate.setZone(zone);
        gate.setActive(true);
        return gateMapper.toResponse(gateRepository.save(gate));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GateResponse> findByEventId(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event %d was not found".formatted(eventId));
        }
        return gateRepository.findByZoneEventId(eventId).stream()
            .map(gateMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GateResponse> findByZoneId(Long zoneId) {
        if (!zoneRepository.existsById(zoneId)) {
            throw new ResourceNotFoundException("Zone %d was not found".formatted(zoneId));
        }
        return gateRepository.findByZoneId(zoneId).stream()
            .map(gateMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional
    public GateResponse deactivate(Long gateId) {
        Gate gate = gateRepository.findById(gateId)
            .orElseThrow(() -> new ResourceNotFoundException("Gate %d was not found".formatted(gateId)));
        gate.setActive(false);
        return gateMapper.toResponse(gate);
    }
}
