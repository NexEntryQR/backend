package com.eventaccess.controller;

import com.eventaccess.dto.gate.GateCreateRequest;
import com.eventaccess.dto.gate.GateResponse;
import com.eventaccess.service.GateService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GateController {

    private final GateService gateService;

    public GateController(GateService gateService) {
        this.gateService = gateService;
    }

    @PostMapping("/zones/{zoneId}/gates")
    @ResponseStatus(HttpStatus.CREATED)
    GateResponse create(@PathVariable Long zoneId, @Valid @RequestBody GateCreateRequest request) {
        return gateService.create(zoneId, request);
    }

    @GetMapping("/events/{eventId}/gates")
    List<GateResponse> findByEventId(@PathVariable Long eventId) {
        return gateService.findByEventId(eventId);
    }

    @GetMapping("/zones/{zoneId}/gates")
    List<GateResponse> findByZoneId(@PathVariable Long zoneId) {
        return gateService.findByZoneId(zoneId);
    }

    @PatchMapping("/gates/{gateId}/deactivate")
    GateResponse deactivate(@PathVariable Long gateId) {
        return gateService.deactivate(gateId);
    }
}
