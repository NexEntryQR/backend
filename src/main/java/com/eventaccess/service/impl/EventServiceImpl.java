package com.eventaccess.service.impl;

import com.eventaccess.dto.common.PageResponse;
import com.eventaccess.dto.event.EventCreateRequest;
import com.eventaccess.dto.event.EventResponse;
import com.eventaccess.dto.event.EventSummaryResponse;
import com.eventaccess.dto.event.EventUpdateRequest;
import com.eventaccess.entity.Event;
import com.eventaccess.exception.DuplicateResourceException;
import com.eventaccess.exception.InvalidRequestException;
import com.eventaccess.exception.ResourceNotFoundException;
import com.eventaccess.mapper.EventMapper;
import com.eventaccess.repository.EventRepository;
import com.eventaccess.repository.ZoneRepository;
import com.eventaccess.service.EventService;
import com.eventaccess.util.PageMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final ZoneRepository zoneRepository;
    private final EventMapper eventMapper;

    public EventServiceImpl(EventRepository eventRepository, ZoneRepository zoneRepository, EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.zoneRepository = zoneRepository;
        this.eventMapper = eventMapper;
    }

    @Override
    @Transactional
    public EventResponse create(EventCreateRequest request) {
        validateDateRange(request.startDatetime(), request.endDatetime());
        Event event = eventMapper.toEntity(request);
        return eventMapper.toResponse(eventRepository.save(event));
    }

    @Override
    @Transactional
    public EventResponse update(Long id, EventUpdateRequest request) {
        Event event = getEvent(id);
        if (request.name() != null) {
            event.setName(request.name());
        }
        if (request.venue() != null) {
            event.setVenue(request.venue());
        }
        if (request.description() != null) {
            event.setDescription(request.description());
        }
        if (request.startDatetime() != null) {
            event.setStartDatetime(request.startDatetime());
        }
        if (request.endDatetime() != null) {
            event.setEndDatetime(request.endDatetime());
        }
        validateDateRange(event.getStartDatetime(), event.getEndDatetime());
        return eventMapper.toResponse(event);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new ResourceNotFoundException("Event %d was not found".formatted(id));
        }
        if (zoneRepository.existsByEventId(id)) {
            throw new DuplicateResourceException("Event %d cannot be deleted while zones exist".formatted(id));
        }
        eventRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        return eventMapper.toResponse(getEvent(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EventSummaryResponse> findAll(Pageable pageable) {
        return PageMapper.toResponse(eventRepository.findAll(pageable), eventMapper::toSummaryResponse);
    }

    private Event getEvent(Long id) {
        return eventRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Event %d was not found".formatted(id)));
    }

    private void validateDateRange(java.time.LocalDateTime startDatetime, java.time.LocalDateTime endDatetime) {
        if (startDatetime != null && endDatetime != null && !endDatetime.isAfter(startDatetime)) {
            throw new InvalidRequestException("Event endDatetime must be after startDatetime");
        }
    }
}
