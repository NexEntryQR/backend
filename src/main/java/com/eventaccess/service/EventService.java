package com.eventaccess.service;

import com.eventaccess.dto.common.PageResponse;
import com.eventaccess.dto.event.EventCreateRequest;
import com.eventaccess.dto.event.EventResponse;
import com.eventaccess.dto.event.EventSummaryResponse;
import com.eventaccess.dto.event.EventUpdateRequest;
import org.springframework.data.domain.Pageable;

public interface EventService {

    EventResponse create(EventCreateRequest request);

    EventResponse update(Long id, EventUpdateRequest request);

    void delete(Long id);

    EventResponse findById(Long id);

    PageResponse<EventSummaryResponse> findAll(Pageable pageable);
}
