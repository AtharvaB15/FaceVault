package com.facevault.events.service.impl;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateEventResponse;
import com.facevault.events.dto.EventResponse;
import com.facevault.events.dto.UpdateEventRequest;
import com.facevault.events.entity.Event;
import com.facevault.events.entity.EventMember;
import com.facevault.events.entity.User;
import com.facevault.events.mapper.EventMapper;
import com.facevault.events.repository.EventMemberRepo;
import com.facevault.events.repository.EventRepo;
import com.facevault.events.repository.UserRepo;
import com.facevault.events.service.EventAccessService;
import com.facevault.events.service.EventService;
import com.facevault.events.service.PhotoService;
import com.facevault.events.util.JoinCodeGenerator;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepo eventRepo;
    private final UserRepo userRepo;
    private final EventMemberRepo eventMemberRepo;
    private final PhotoService photoService;
    private final EventAccessService eventAccessService;

    @Override
    public CreateEventResponse createEvent(CreateEventRequest request, UUID userId) {
        User organiser = userRepo.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User no longer exists"));
        Event event = EventMapper.mapToEvent(request);
        event.setOrganiser(organiser);
        if (request.getUploadPermission() != null) {
            event.setUploadPermission(request.getUploadPermission());
        }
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
    public EventResponse getEventById(UUID id, UUID userId) {
        Event event = eventRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        return EventMapper.mapToEventResponse(event, eventAccessService.isInEvent(event, userId));
    }

    @Override
    public List<EventResponse> getAllEvents(UUID userId) {
        List<Event> events = eventRepo.findAll();
        Set<UUID> joinedEventIds = eventMemberRepo.findEventIdsByUserId(userId);
        return events.stream()
                .map(event -> EventMapper.mapToEventResponse(event,
                        eventAccessService.isOrganiser(event, userId) || joinedEventIds.contains(event.getId())))
                .toList();
    }

    @Override
    public EventResponse joinEvent(String joinCode, UUID userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User no longer exists"));
        Event event = eventRepo.findByJoinCode(joinCode.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid join code"));
        // Joining twice is harmless
        if (!eventAccessService.isInEvent(event, userId)) {
            eventMemberRepo.save(new EventMember(event, user, LocalDateTime.now()));
        }
        return EventMapper.mapToEventResponse(event, true);
    }

    @Override
    @Transactional
    public void deleteEvent(UUID id, UUID userId) {
        Event event = eventRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        checkOrganiser(event, userId);
        photoService.deletePhotosOfEvent(id);
        eventMemberRepo.deleteByEvent_Id(id);
        eventRepo.delete(event);
    }

    @Override
    public EventResponse updateEvent(UUID id, UpdateEventRequest updatedEvent, UUID userId) {
        Event event = eventRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        checkOrganiser(event, userId);
        event.setName(updatedEvent.getName());
        event.setDescription(updatedEvent.getDescription());
        // Left out of the request means keep the current setting
        if (updatedEvent.getUploadPermission() != null) {
            event.setUploadPermission(updatedEvent.getUploadPermission());
        }
        LocalDateTime now = LocalDateTime.now();
        event.setUpdatedAt(now);

        Event saveEvent = eventRepo.save(event);
        return EventMapper.mapToEventResponse(saveEvent, true);
    }

    private void checkOrganiser(Event event, UUID userId) {
        if (!eventAccessService.isOrganiser(event, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the organiser can change this event");
        }
    }
}
