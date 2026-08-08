package com.eventaccess.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eventaccess.dto.zone.ZoneCreateRequest;
import com.eventaccess.entity.Event;
import com.eventaccess.entity.enums.ZoneType;
import com.eventaccess.exception.DuplicateResourceException;
import com.eventaccess.mapper.ZoneMapperImpl;
import com.eventaccess.repository.AttendanceRepository;
import com.eventaccess.repository.EventRepository;
import com.eventaccess.repository.GateRepository;
import com.eventaccess.repository.ZoneCodeRepository;
import com.eventaccess.repository.ZoneRepository;
import com.eventaccess.service.impl.ZoneServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ZoneServiceTest {

    private final EventRepository eventRepository = Mockito.mock(EventRepository.class);
    private final ZoneRepository zoneRepository = Mockito.mock(ZoneRepository.class);
    private final GateRepository gateRepository = Mockito.mock(GateRepository.class);
    private final ZoneCodeRepository zoneCodeRepository = Mockito.mock(ZoneCodeRepository.class);
    private final AttendanceRepository attendanceRepository = Mockito.mock(AttendanceRepository.class);
    private final ZoneService zoneService = new ZoneServiceImpl(
        eventRepository,
        zoneRepository,
        gateRepository,
        zoneCodeRepository,
        attendanceRepository,
        new ZoneMapperImpl()
    );

    @Test
    void createThrowsWhenZoneNameAlreadyExistsForEvent() {
        Event event = new Event();
        event.setId(10L);
        Mockito.when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(event));
        Mockito.when(zoneRepository.existsByEventIdAndNameIgnoreCase(10L, "VIP West")).thenReturn(true);

        ZoneCreateRequest request = new ZoneCreateRequest("VIP West", ZoneType.VIP, false, 100);

        assertThatThrownBy(() -> zoneService.create(10L, request))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("VIP West");
    }

    @Test
    void createThrowsWhenEventAlreadyHasARegularZone() {
        Event event = new Event();
        event.setId(10L);
        Mockito.when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(event));
        Mockito.when(zoneRepository.existsByEventIdAndRegularTrue(10L)).thenReturn(true);

        ZoneCreateRequest request = new ZoneCreateRequest("General Admission", ZoneType.REGULAR, true, 100);

        assertThatThrownBy(() -> zoneService.create(10L, request))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("regular zone");
    }

    @Test
    void deleteThrowsWhenZoneHasAttendanceHistory() {
        Mockito.when(zoneRepository.existsById(5L)).thenReturn(true);
        Mockito.when(gateRepository.existsByZoneId(5L)).thenReturn(false);
        Mockito.when(attendanceRepository.existsByZoneCode_ZoneId(5L)).thenReturn(true);

        assertThatThrownBy(() -> zoneService.delete(5L))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("attendance history");

        Mockito.verify(zoneRepository, Mockito.never()).deleteById(Mockito.any());
        Mockito.verify(zoneCodeRepository, Mockito.never()).deleteByZoneId(Mockito.any());
    }

    @Test
    void deleteThrowsWhileCodesAreCurrentlyInsideZone() {
        Mockito.when(zoneRepository.existsById(5L)).thenReturn(true);
        Mockito.when(gateRepository.existsByZoneId(5L)).thenReturn(false);
        Mockito.when(attendanceRepository.existsByZoneCode_ZoneId(5L)).thenReturn(false);
        Mockito.when(zoneCodeRepository.existsByCurrentZoneId(5L)).thenReturn(true);

        assertThatThrownBy(() -> zoneService.delete(5L))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("currently inside");

        Mockito.verify(zoneRepository, Mockito.never()).deleteById(Mockito.any());
        Mockito.verify(zoneCodeRepository, Mockito.never()).deleteByZoneId(Mockito.any());
    }

    @Test
    void deleteCascadesUnusedZoneCodesWhenNoAttendanceExists() {
        Mockito.when(zoneRepository.existsById(5L)).thenReturn(true);
        Mockito.when(gateRepository.existsByZoneId(5L)).thenReturn(false);
        Mockito.when(attendanceRepository.existsByZoneCode_ZoneId(5L)).thenReturn(false);
        Mockito.when(zoneCodeRepository.existsByCurrentZoneId(5L)).thenReturn(false);

        zoneService.delete(5L);

        Mockito.verify(zoneCodeRepository).deleteByZoneId(5L);
        Mockito.verify(zoneRepository).deleteById(5L);
    }
}
