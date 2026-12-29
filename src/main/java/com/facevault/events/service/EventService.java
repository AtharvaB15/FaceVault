package com.facevault.events.service;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateEventResponse;
import com.facevault.events.dto.EventResponse;
import com.facevault.events.dto.UpdateEventRequest;
import com.facevault.events.entity.Event;

import java.util.List;
import java.util.UUID;

public interface EventService {
    CreateEventResponse createEvent(CreateEventRequest request, UUID userId);
    EventResponse getEventById(UUID id, UUID userId);
    List<EventResponse> getAllEvents(UUID userId);
    EventResponse joinEvent(String joinCode, UUID userId);
    void deleteEvent(UUID id, UUID userId);
    EventResponse updateEvent(UUID id, UpdateEventRequest updatedEvent, UUID userId);
}
