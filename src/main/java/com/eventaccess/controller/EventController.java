package com.eventaccess.controller;

import com.eventaccess.dto.common.PageResponse;
import com.eventaccess.dto.event.EventCreateRequest;
import com.eventaccess.dto.event.EventResponse;
import com.eventaccess.dto.event.EventSummaryResponse;
import com.eventaccess.dto.event.EventUpdateRequest;
import com.eventaccess.service.EventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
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
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    EventResponse create(@Valid @RequestBody EventCreateRequest request) {
        return eventService.create(request);
    }

    @PutMapping("/{id}")
    EventResponse update(@PathVariable Long id, @Valid @RequestBody EventUpdateRequest request) {
        return eventService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        eventService.delete(id);
    }

    @GetMapping("/{id}")
    EventResponse findById(@PathVariable Long id) {
        return eventService.findById(id);
    }

    @GetMapping
    PageResponse<EventSummaryResponse> findAll(Pageable pageable) {
        return eventService.findAll(pageable);
    }
}
