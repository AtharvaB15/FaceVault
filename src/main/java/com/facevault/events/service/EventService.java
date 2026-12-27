package com.facevault.events.service;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateEventResponse;
import com.facevault.events.dto.EventResponse;
import com.facevault.events.dto.UpdateEventRequest;
import com.facevault.events.entity.Event;

import java.util.List;
import java.util.UUID;

public interface EventService {
    CreateEventResponse createEvent(CreateEventRequest request);
    EventResponse getEventById(UUID id);
    List<EventResponse> getAllEvents();
    void deleteEvent(UUID id);
    EventResponse updateEvent(UUID id, UpdateEventRequest updatedEvent);
}
