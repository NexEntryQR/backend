package com.eventaccess.service.impl;

import com.eventaccess.dto.attendance.ScanRequest;
import com.eventaccess.dto.attendance.ScanResponse;
import com.eventaccess.entity.Attendance;
import com.eventaccess.entity.Gate;
import com.eventaccess.entity.Zone;
import com.eventaccess.entity.ZoneCode;
import com.eventaccess.entity.enums.AttendanceDirection;
import com.eventaccess.entity.enums.GateDirectionMode;
import com.eventaccess.exception.DuplicateResourceException;
import com.eventaccess.exception.InvalidRequestException;
import com.eventaccess.exception.ResourceNotFoundException;
import com.eventaccess.repository.AttendanceRepository;
import com.eventaccess.repository.GateRepository;
import com.eventaccess.repository.ZoneCodeRepository;
import com.eventaccess.repository.ZoneRepository;
import com.eventaccess.service.AttendanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final GateRepository gateRepository;
    private final ZoneRepository zoneRepository;
    private final ZoneCodeRepository zoneCodeRepository;
    private final AttendanceRepository attendanceRepository;

    public AttendanceServiceImpl(
        GateRepository gateRepository,
        ZoneRepository zoneRepository,
        ZoneCodeRepository zoneCodeRepository,
        AttendanceRepository attendanceRepository
    ) {
        this.gateRepository = gateRepository;
        this.zoneRepository = zoneRepository;
        this.zoneCodeRepository = zoneCodeRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @Override
    @Transactional
    public ScanResponse scan(Long gateId, ScanRequest request) {
        Gate gate = gateRepository.findById(gateId)
            .orElseThrow(() -> new ResourceNotFoundException("Gate %d was not found".formatted(gateId)));
        if (!gate.isActive()) {
            throw new InvalidRequestException("Gate %d is deactivated".formatted(gateId));
        }

        Zone gateZone = gate.getZone();
        Long eventId = gateZone.getEvent().getId();
        ZoneCode zoneCode = zoneCodeRepository.findByEventIdAndCode(eventId, request.code())
            .orElseThrow(() -> new ResourceNotFoundException("Code %d was not found for this event".formatted(request.code())));

        // A regular-zone gate is the shared venue boundary: any code from the event may pass
        // through it. A sub-zone gate (VIP, backstage, ...) only admits codes minted for that
        // specific zone, and only once the code is already inside the regular zone.
        if (gateZone.isRegular()) {
            return scanRegularZoneGate(gate, gateZone, zoneCode);
        }

        if (!zoneCode.getZone().getId().equals(gateZone.getId())) {
            throw new InvalidRequestException(
                "Code %d belongs to zone '%s', not '%s'".formatted(request.code(), zoneCode.getZone().getName(), gateZone.getName())
            );
        }
        Zone regularZone = zoneRepository.findByEventIdAndRegularTrue(eventId)
            .orElseThrow(() -> new InvalidRequestException("Event %d has no regular zone configured".formatted(eventId)));
        return scanSubZoneGate(gate, gateZone, regularZone, zoneCode);
    }

    private ScanResponse scanRegularZoneGate(Gate gate, Zone regularZone, ZoneCode zoneCode) {
        Zone current = zoneCode.getCurrentZone();
        AttendanceDirection direction = resolveDirection(gate, regularZone, current);

        if (direction == AttendanceDirection.IN) {
            if (current != null) {
                if (current.getId().equals(regularZone.getId())) {
                    throw new DuplicateResourceException(
                        "Code %d is already inside zone '%s'".formatted(zoneCode.getCode(), regularZone.getName())
                    );
                }
                throw new InvalidRequestException("Code %d is already inside the venue".formatted(zoneCode.getCode()));
            }
            if (regularZone.getOccupied() >= regularZone.getCapacity()) {
                throw new InvalidRequestException("Zone '%s' is at capacity".formatted(regularZone.getName()));
            }
            regularZone.setOccupied(regularZone.getOccupied() + 1);
            zoneCode.setCurrentZone(regularZone);
        } else {
            if (current == null) {
                throw new InvalidRequestException(
                    "Code %d is not currently inside zone '%s'".formatted(zoneCode.getCode(), regularZone.getName())
                );
            }
            if (!current.getId().equals(regularZone.getId())) {
                throw new InvalidRequestException(
                    "Code %d must exit zone '%s' before leaving '%s'".formatted(zoneCode.getCode(), current.getName(), regularZone.getName())
                );
            }
            regularZone.setOccupied(regularZone.getOccupied() - 1);
            zoneCode.setCurrentZone(null);
        }

        return recordScan(gate, regularZone, zoneCode, direction);
    }

    private ScanResponse scanSubZoneGate(Gate gate, Zone subZone, Zone regularZone, ZoneCode zoneCode) {
        Zone current = zoneCode.getCurrentZone();
        AttendanceDirection direction = resolveDirection(gate, subZone, current);

        if (direction == AttendanceDirection.IN) {
            if (current != null && current.getId().equals(subZone.getId())) {
                throw new DuplicateResourceException(
                    "Code %d is already inside zone '%s'".formatted(zoneCode.getCode(), subZone.getName())
                );
            }
            if (current == null || !current.getId().equals(regularZone.getId())) {
                throw new InvalidRequestException(
                    "Code %d must enter zone '%s' before entering '%s'".formatted(zoneCode.getCode(), regularZone.getName(), subZone.getName())
                );
            }
            if (subZone.getOccupied() >= subZone.getCapacity()) {
                throw new InvalidRequestException("Zone '%s' is at capacity".formatted(subZone.getName()));
            }
            subZone.setOccupied(subZone.getOccupied() + 1);
            zoneCode.setCurrentZone(subZone);
        } else {
            if (current == null || !current.getId().equals(subZone.getId())) {
                throw new InvalidRequestException(
                    "Code %d is not currently inside zone '%s'".formatted(zoneCode.getCode(), subZone.getName())
                );
            }
            subZone.setOccupied(subZone.getOccupied() - 1);
            zoneCode.setCurrentZone(regularZone);
        }

        return recordScan(gate, subZone, zoneCode, direction);
    }

    private AttendanceDirection resolveDirection(Gate gate, Zone targetZone, Zone current) {
        if (gate.getDirectionMode() == GateDirectionMode.IN) {
            return AttendanceDirection.IN;
        }
        if (gate.getDirectionMode() == GateDirectionMode.OUT) {
            return AttendanceDirection.OUT;
        }
        boolean currentlyInTargetZone = current != null && current.getId().equals(targetZone.getId());
        return currentlyInTargetZone ? AttendanceDirection.OUT : AttendanceDirection.IN;
    }

    private ScanResponse recordScan(Gate gate, Zone zone, ZoneCode zoneCode, AttendanceDirection direction) {
        Attendance attendance = new Attendance();
        attendance.setZoneCode(zoneCode);
        attendance.setGate(gate);
        attendance.setDirection(direction);
        attendance = attendanceRepository.save(attendance);

        return new ScanResponse(
            attendance.getId(),
            zoneCode.getCode(),
            zone.getId(),
            zone.getName(),
            gate.getId(),
            gate.getName(),
            direction,
            attendance.getScannedAt(),
            zone.getOccupied(),
            zone.getCapacity()
        );
    }
}
