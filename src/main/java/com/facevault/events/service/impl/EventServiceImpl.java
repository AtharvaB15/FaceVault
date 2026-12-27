package com.facevault.events.service.impl;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateEventResponse;
import com.facevault.events.dto.EventResponse;
import com.facevault.events.dto.UpdateEventRequest;
import com.facevault.events.entity.Event;
import com.facevault.events.mapper.EventMapper;
import com.facevault.events.repository.EventRepo;
import com.facevault.events.service.EventService;
import com.facevault.events.util.JoinCodeGenerator;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepo eventRepo;
    @Override
    public CreateEventResponse createEvent(CreateEventRequest request) {
        Event event = EventMapper.mapToEvent(request);
        String joinCode = JoinCodeGenerator.generateJoinCode();
        while (eventRepo.existsByJoinCode(joinCode)){
             joinCode = JoinCodeGenerator.generateJoinCode();
        }
        event.setJoinCode(joinCode);
        LocalDateTime now = LocalDateTime.now();
        event.setCreatedAt(now);
        event.setUpdatedAt(now);
        Event savedEvent = eventRepo.save(event);
        return EventMapper.mapToCreateEventRespone(savedEvent);
    }

    @Override
    public EventResponse getEventById(UUID id) {
        Event event = eventRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Event not found" + id));

        return EventMapper.mapToEventResponse(event);
    }

    @Override
    public List<EventResponse> getAllEvents() {
        List<Event> events = eventRepo.findAll();
        return events.stream()
                .map(EventMapper::mapToEventResponse)
                .toList();
    }

    @Override
    public void deleteEvent(UUID id) {
        Event event = eventRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Event not found" + id));
        eventRepo.delete(event);
    }

    @Override
    public EventResponse updateEvent(UUID id, UpdateEventRequest updatedEvent) {
        Event event = eventRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Event not found" + id));
        event.setName(updatedEvent.getName());
        event.setDescription(updatedEvent.getDescription());
        LocalDateTime now = LocalDateTime.now();
        event.setUpdatedAt(now);

        Event saveEvent = eventRepo.save(event);
        return EventMapper.mapToEventResponse(saveEvent);
    }

}
