package com.eventaccess.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eventaccess.dto.attendance.ScanRequest;
import com.eventaccess.dto.attendance.ScanResponse;
import com.eventaccess.entity.Event;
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
import com.eventaccess.service.impl.AttendanceServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AttendanceServiceTest {

    private final GateRepository gateRepository = Mockito.mock(GateRepository.class);
    private final ZoneRepository zoneRepository = Mockito.mock(ZoneRepository.class);
    private final ZoneCodeRepository zoneCodeRepository = Mockito.mock(ZoneCodeRepository.class);
    private final AttendanceRepository attendanceRepository = Mockito.mock(AttendanceRepository.class);
    private final AttendanceService attendanceService = new AttendanceServiceImpl(
        gateRepository,
        zoneRepository,
        zoneCodeRepository,
        attendanceRepository
    );

    private Event event(long id) {
        Event event = new Event();
        event.setId(id);
        return event;
    }

    private Zone zone(long id, Event event, String name, boolean regular, int capacity, int occupied) {
        Zone zone = new Zone();
        zone.setId(id);
        zone.setEvent(event);
        zone.setName(name);
        zone.setRegular(regular);
        zone.setCapacity(capacity);
        zone.setOccupied(occupied);
        return zone;
    }

    private Gate gate(long id, Zone zone, GateDirectionMode directionMode, boolean active) {
        Gate gate = new Gate();
        gate.setId(id);
        gate.setZone(zone);
        gate.setName("Gate " + id);
        gate.setDirectionMode(directionMode);
        gate.setActive(active);
        return gate;
    }

    private ZoneCode zoneCode(long id, Event event, Zone zone, int code, Zone currentZone) {
        ZoneCode zoneCode = new ZoneCode();
        zoneCode.setId(id);
        zoneCode.setEvent(event);
        zoneCode.setZone(zone);
        zoneCode.setCode(code);
        zoneCode.setCurrentZone(currentZone);
        return zoneCode;
    }

    @Test
    void scanAtRegularInGateMarksAttendanceAndIncrementsOccupancy() {
        Event event = event(1L);
        Zone regularZone = zone(10L, event, "General Admission", true, 100, 5);
        Gate gate = gate(100L, regularZone, GateDirectionMode.IN, true);
        ZoneCode zoneCode = zoneCode(1000L, event, regularZone, 1, null);

        Mockito.when(gateRepository.findById(100L)).thenReturn(Optional.of(gate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 1)).thenReturn(Optional.of(zoneCode));
        Mockito.when(attendanceRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScanResponse response = attendanceService.scan(100L, new ScanRequest(1));

        assertThat(response.code()).isEqualTo(1);
        assertThat(response.zoneId()).isEqualTo(10L);
        assertThat(response.gateId()).isEqualTo(100L);
        assertThat(response.direction()).isEqualTo(AttendanceDirection.IN);
        assertThat(response.occupied()).isEqualTo(6);
        assertThat(regularZone.getOccupied()).isEqualTo(6);
        assertThat(zoneCode.getCurrentZone()).isEqualTo(regularZone);
    }

    @Test
    void scanThrowsWhenGateInactive() {
        Event event = event(1L);
        Zone zone = zone(10L, event, "General Admission", true, 100, 0);
        Gate gate = gate(100L, zone, GateDirectionMode.IN, false);

        Mockito.when(gateRepository.findById(100L)).thenReturn(Optional.of(gate));

        assertThatThrownBy(() -> attendanceService.scan(100L, new ScanRequest(1)))
            .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void scanThrowsWhenCodeNotFoundForEvent() {
        Event event = event(1L);
        Zone zone = zone(10L, event, "General Admission", true, 100, 0);
        Gate gate = gate(100L, zone, GateDirectionMode.IN, true);

        Mockito.when(gateRepository.findById(100L)).thenReturn(Optional.of(gate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attendanceService.scan(100L, new ScanRequest(999)))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void scanAtSubZoneGateThrowsWhenCodeBelongsToDifferentZone() {
        Event event = event(1L);
        Zone vipZone = zone(10L, event, "VIP", false, 100, 0);
        Zone otherZone = zone(20L, event, "Backstage", false, 100, 0);
        Gate gate = gate(100L, vipZone, GateDirectionMode.IN, true);
        ZoneCode zoneCode = zoneCode(1000L, event, otherZone, 101, null);

        Mockito.when(gateRepository.findById(100L)).thenReturn(Optional.of(gate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 101)).thenReturn(Optional.of(zoneCode));

        assertThatThrownBy(() -> attendanceService.scan(100L, new ScanRequest(101)))
            .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void scanThrowsWhenCodeAlreadyInsideTargetZone() {
        Event event = event(1L);
        Zone zone = zone(10L, event, "General Admission", true, 100, 1);
        Gate gate = gate(100L, zone, GateDirectionMode.IN, true);
        ZoneCode zoneCode = zoneCode(1000L, event, zone, 1, zone);

        Mockito.when(gateRepository.findById(100L)).thenReturn(Optional.of(gate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 1)).thenReturn(Optional.of(zoneCode));

        assertThatThrownBy(() -> attendanceService.scan(100L, new ScanRequest(1)))
            .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void scanThrowsWhenZoneAtCapacity() {
        Event event = event(1L);
        Zone zone = zone(10L, event, "General Admission", true, 1, 1);
        Gate gate = gate(100L, zone, GateDirectionMode.IN, true);
        ZoneCode zoneCode = zoneCode(1000L, event, zone, 1, null);

        Mockito.when(gateRepository.findById(100L)).thenReturn(Optional.of(gate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 1)).thenReturn(Optional.of(zoneCode));

        assertThatThrownBy(() -> attendanceService.scan(100L, new ScanRequest(1)))
            .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void regularZoneOutScanDecrementsOccupancyAndAllowsReEntry() {
        Event event = event(1L);
        Zone zone = zone(10L, event, "General Admission", true, 100, 5);
        Gate outGate = gate(101L, zone, GateDirectionMode.OUT, true);
        ZoneCode zoneCode = zoneCode(1000L, event, zone, 1, zone);

        Mockito.when(gateRepository.findById(101L)).thenReturn(Optional.of(outGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 1)).thenReturn(Optional.of(zoneCode));
        Mockito.when(attendanceRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScanResponse response = attendanceService.scan(101L, new ScanRequest(1));

        assertThat(response.direction()).isEqualTo(AttendanceDirection.OUT);
        assertThat(zone.getOccupied()).isEqualTo(4);
        assertThat(zoneCode.getCurrentZone()).isNull();
    }

    @Test
    void regularZoneOutScanThrowsWhenNotCurrentlyInside() {
        Event event = event(1L);
        Zone zone = zone(10L, event, "General Admission", true, 100, 0);
        Gate outGate = gate(101L, zone, GateDirectionMode.OUT, true);
        ZoneCode zoneCode = zoneCode(1000L, event, zone, 1, null);

        Mockito.when(gateRepository.findById(101L)).thenReturn(Optional.of(outGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 1)).thenReturn(Optional.of(zoneCode));

        assertThatThrownBy(() -> attendanceService.scan(101L, new ScanRequest(1)))
            .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void subZoneInScanThrowsWhenCodeHasNotEnteredRegularZoneYet() {
        Event event = event(1L);
        Zone regularZone = zone(10L, event, "General Admission", true, 100, 0);
        Zone vipZone = zone(20L, event, "VIP", false, 50, 0);
        Gate vipGate = gate(200L, vipZone, GateDirectionMode.IN, true);
        ZoneCode zoneCode = zoneCode(2000L, event, vipZone, 500, null);

        Mockito.when(gateRepository.findById(200L)).thenReturn(Optional.of(vipGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 500)).thenReturn(Optional.of(zoneCode));
        Mockito.when(zoneRepository.findByEventIdAndRegularTrue(1L)).thenReturn(Optional.of(regularZone));

        assertThatThrownBy(() -> attendanceService.scan(200L, new ScanRequest(500)))
            .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void subZoneInScanSucceedsAfterCodeIsInsideRegularZone() {
        Event event = event(1L);
        Zone regularZone = zone(10L, event, "General Admission", true, 100, 20);
        Zone vipZone = zone(20L, event, "VIP", false, 50, 3);
        Gate vipGate = gate(200L, vipZone, GateDirectionMode.IN, true);
        ZoneCode zoneCode = zoneCode(2000L, event, vipZone, 500, regularZone);

        Mockito.when(gateRepository.findById(200L)).thenReturn(Optional.of(vipGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 500)).thenReturn(Optional.of(zoneCode));
        Mockito.when(zoneRepository.findByEventIdAndRegularTrue(1L)).thenReturn(Optional.of(regularZone));
        Mockito.when(attendanceRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScanResponse response = attendanceService.scan(200L, new ScanRequest(500));

        assertThat(response.direction()).isEqualTo(AttendanceDirection.IN);
        assertThat(vipZone.getOccupied()).isEqualTo(4);
        assertThat(regularZone.getOccupied()).isEqualTo(20);
        assertThat(zoneCode.getCurrentZone()).isEqualTo(vipZone);
    }

    @Test
    void regularZoneOutScanThrowsWhileStillInsideSubZone() {
        Event event = event(1L);
        Zone regularZone = zone(10L, event, "General Admission", true, 100, 20);
        Zone vipZone = zone(20L, event, "VIP", false, 50, 4);
        Gate regularOutGate = gate(101L, regularZone, GateDirectionMode.OUT, true);
        ZoneCode zoneCode = zoneCode(2000L, event, vipZone, 500, vipZone);

        Mockito.when(gateRepository.findById(101L)).thenReturn(Optional.of(regularOutGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 500)).thenReturn(Optional.of(zoneCode));

        assertThatThrownBy(() -> attendanceService.scan(101L, new ScanRequest(500)))
            .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void subZoneOutScanReturnsCodeToRegularZoneOnly() {
        Event event = event(1L);
        Zone regularZone = zone(10L, event, "General Admission", true, 100, 20);
        Zone vipZone = zone(20L, event, "VIP", false, 50, 4);
        Gate vipGate = gate(200L, vipZone, GateDirectionMode.OUT, true);
        ZoneCode zoneCode = zoneCode(2000L, event, vipZone, 500, vipZone);

        Mockito.when(gateRepository.findById(200L)).thenReturn(Optional.of(vipGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 500)).thenReturn(Optional.of(zoneCode));
        Mockito.when(zoneRepository.findByEventIdAndRegularTrue(1L)).thenReturn(Optional.of(regularZone));
        Mockito.when(attendanceRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScanResponse response = attendanceService.scan(200L, new ScanRequest(500));

        assertThat(response.direction()).isEqualTo(AttendanceDirection.OUT);
        assertThat(vipZone.getOccupied()).isEqualTo(3);
        assertThat(zoneCode.getCurrentZone()).isEqualTo(regularZone);
    }

    @Test
    void regularZoneGateAcceptsCodeMintedForAnotherZone() {
        Event event = event(1L);
        Zone regularZone = zone(10L, event, "General Admission", true, 100, 5);
        Zone vipZone = zone(20L, event, "VIP", false, 50, 0);
        Gate regularGate = gate(100L, regularZone, GateDirectionMode.IN, true);
        ZoneCode zoneCode = zoneCode(2000L, event, vipZone, 500, null);

        Mockito.when(gateRepository.findById(100L)).thenReturn(Optional.of(regularGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 500)).thenReturn(Optional.of(zoneCode));
        Mockito.when(attendanceRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScanResponse response = attendanceService.scan(100L, new ScanRequest(500));

        assertThat(response.direction()).isEqualTo(AttendanceDirection.IN);
        assertThat(regularZone.getOccupied()).isEqualTo(6);
        assertThat(zoneCode.getCurrentZone()).isEqualTo(regularZone);
    }

    @Test
    void bothDirectionGateTogglesBetweenInAndOut() {
        Event event = event(1L);
        Zone zone = zone(10L, event, "General Admission", true, 100, 0);
        Gate bothGate = gate(102L, zone, GateDirectionMode.BOTH, true);
        ZoneCode zoneCode = zoneCode(1000L, event, zone, 1, null);

        Mockito.when(gateRepository.findById(102L)).thenReturn(Optional.of(bothGate));
        Mockito.when(zoneCodeRepository.findByEventIdAndCode(1L, 1)).thenReturn(Optional.of(zoneCode));
        Mockito.when(attendanceRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScanResponse first = attendanceService.scan(102L, new ScanRequest(1));
        assertThat(first.direction()).isEqualTo(AttendanceDirection.IN);
        assertThat(zone.getOccupied()).isEqualTo(1);

        ScanResponse second = attendanceService.scan(102L, new ScanRequest(1));
        assertThat(second.direction()).isEqualTo(AttendanceDirection.OUT);
        assertThat(zone.getOccupied()).isEqualTo(0);
    }
}
