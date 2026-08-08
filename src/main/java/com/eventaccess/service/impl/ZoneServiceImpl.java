package com.eventaccess.service.impl;

import com.eventaccess.dto.zone.ZoneCreateRequest;
import com.eventaccess.dto.zone.ZoneOccupancyResponse;
import com.eventaccess.dto.zone.ZoneResponse;
import com.eventaccess.dto.zone.ZoneUpdateRequest;
import com.eventaccess.entity.Event;
import com.eventaccess.entity.Zone;
import com.eventaccess.entity.ZoneCode;
import com.eventaccess.exception.DuplicateResourceException;
import com.eventaccess.exception.InvalidRequestException;
import com.eventaccess.exception.ResourceNotFoundException;
import com.eventaccess.mapper.ZoneMapper;
import com.eventaccess.repository.AttendanceRepository;
import com.eventaccess.repository.EventRepository;
import com.eventaccess.repository.GateRepository;
import com.eventaccess.repository.ZoneCodeRepository;
import com.eventaccess.repository.ZoneRepository;
import com.eventaccess.service.ZoneService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ZoneServiceImpl implements ZoneService {

    private final EventRepository eventRepository;
    private final ZoneRepository zoneRepository;
    private final GateRepository gateRepository;
    private final ZoneCodeRepository zoneCodeRepository;
    private final AttendanceRepository attendanceRepository;
    private final ZoneMapper zoneMapper;

    public ZoneServiceImpl(
        EventRepository eventRepository,
        ZoneRepository zoneRepository,
        GateRepository gateRepository,
        ZoneCodeRepository zoneCodeRepository,
        AttendanceRepository attendanceRepository,
        ZoneMapper zoneMapper
    ) {
        this.eventRepository = eventRepository;
        this.zoneRepository = zoneRepository;
        this.gateRepository = gateRepository;
        this.zoneCodeRepository = zoneCodeRepository;
        this.attendanceRepository = attendanceRepository;
        this.zoneMapper = zoneMapper;
    }

    @Override
    @Transactional
    public ZoneResponse create(Long eventId, ZoneCreateRequest request) {
        // Pessimistic lock serializes concurrent zone creations for this event, so the
        // max-code read below and the code inserts in generateZoneCodes can't interleave
        // across transactions and allocate overlapping ZoneCode ranges.
        Event event = eventRepository.findByIdForUpdate(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event %d was not found".formatted(eventId)));
        if (zoneRepository.existsByEventIdAndNameIgnoreCase(eventId, request.name())) {
            throw new DuplicateResourceException("Zone name '%s' already exists for event %d".formatted(request.name(), eventId));
        }
        if (request.regular() && zoneRepository.existsByEventIdAndRegularTrue(eventId)) {
            throw new DuplicateResourceException("Event %d already has a regular zone".formatted(eventId));
        }
        Zone zone = zoneMapper.toEntity(request);
        zone.setEvent(event);
        zone.setOccupied(0);
        zone = zoneRepository.save(zone);
        generateZoneCodes(event, zone);
        return zoneMapper.toResponse(zone);
    }

    private void generateZoneCodes(Event event, Zone zone) {
        int startCode = zoneCodeRepository.findMaxCodeByEventId(event.getId()) + 1;
        List<ZoneCode> codes = new ArrayList<>(zone.getCapacity());
        for (int i = 0; i < zone.getCapacity(); i++) {
            ZoneCode code = new ZoneCode();
            code.setEvent(event);
            code.setZone(zone);
            code.setCode(startCode + i);
            codes.add(code);
        }
        zoneCodeRepository.saveAll(codes);
    }

    @Override
    @Transactional
    public ZoneResponse update(Long id, ZoneUpdateRequest request) {
        Zone zone = getZone(id);
        if (request.name() != null && !request.name().equalsIgnoreCase(zone.getName())) {
            zoneRepository.findByEventIdAndNameIgnoreCase(zone.getEvent().getId(), request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                        "Zone name '%s' already exists for event %d".formatted(request.name(), zone.getEvent().getId())
                    );
                });
            zone.setName(request.name());
        }
        if (request.capacity() != null) {
            if (request.capacity() < zone.getOccupied()) {
                throw new InvalidRequestException("Zone capacity cannot be lower than current occupied count");
            }
            zone.setCapacity(request.capacity());
        }
        return zoneMapper.toResponse(zone);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!zoneRepository.existsById(id)) {
            throw new ResourceNotFoundException("Zone %d was not found".formatted(id));
        }
        if (gateRepository.existsByZoneId(id)) {
            throw new DuplicateResourceException("Zone %d cannot be deleted while gates exist".formatted(id));
        }
        if (attendanceRepository.existsByZoneCode_ZoneId(id)) {
            throw new DuplicateResourceException("Zone %d cannot be deleted: it has recorded attendance history".formatted(id));
        }
        if (zoneCodeRepository.existsByCurrentZoneId(id)) {
            throw new DuplicateResourceException("Zone %d cannot be deleted while codes are currently inside it".formatted(id));
        }
        zoneCodeRepository.deleteByZoneId(id);
        zoneRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZoneResponse> findByEventId(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event %d was not found".formatted(eventId));
        }
        return zoneRepository.findByEventId(eventId).stream()
            .map(zoneMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ZoneOccupancyResponse getOccupancy(Long zoneId) {
        return zoneMapper.toOccupancyResponse(getZone(zoneId));
    }

    private Zone getZone(Long id) {
        return zoneRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Zone %d was not found".formatted(id)));
    }
}
