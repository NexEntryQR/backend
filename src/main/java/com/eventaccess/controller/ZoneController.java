package com.eventaccess.controller;

import com.eventaccess.dto.zone.ZoneCreateRequest;
import com.eventaccess.dto.zone.ZoneOccupancyResponse;
import com.eventaccess.dto.zone.ZoneResponse;
import com.eventaccess.dto.zone.ZoneUpdateRequest;
import com.eventaccess.service.ZoneService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ZoneController {

    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @PostMapping("/events/{eventId}/zones")
    @ResponseStatus(HttpStatus.CREATED)
    ZoneResponse create(@PathVariable Long eventId, @Valid @RequestBody ZoneCreateRequest request) {
        return zoneService.create(eventId, request);
    }

    @PutMapping("/zones/{id}")
    ZoneResponse update(@PathVariable Long id, @Valid @RequestBody ZoneUpdateRequest request) {
        return zoneService.update(id, request);
    }

    @DeleteMapping("/zones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        zoneService.delete(id);
    }

    @GetMapping("/events/{eventId}/zones")
    List<ZoneResponse> findByEventId(@PathVariable Long eventId) {
        return zoneService.findByEventId(eventId);
    }

    @GetMapping("/zones/{id}/occupancy")
    ZoneOccupancyResponse getOccupancy(@PathVariable Long id) {
        return zoneService.getOccupancy(id);
    }
}
