package com.facevault.events.controller;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateEventResponse;
import com.facevault.events.dto.EventResponse;
import com.facevault.events.dto.JoinEventRequest;
import com.facevault.events.dto.UpdateEventRequest;
import com.facevault.events.entity.Event;
import com.facevault.events.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping("/events")
    public ResponseEntity<CreateEventResponse> createEvent (@Valid @RequestBody CreateEventRequest request, @AuthenticationPrincipal Jwt jwt){
        CreateEventResponse createdEvent = eventService.createEvent(request, UUID.fromString(jwt.getSubject()));

        return new ResponseEntity<>(createdEvent, HttpStatus.CREATED);
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable("id")UUID id, @AuthenticationPrincipal Jwt jwt){
        EventResponse event = eventService.getEventById(id, UUID.fromString(jwt.getSubject()));

        return ResponseEntity.ok(event);
    }
    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getAllEvents(@AuthenticationPrincipal Jwt jwt){
        List<EventResponse> events = eventService.getAllEvents(UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok(events);
    }
    @PostMapping("/events/join")
    public ResponseEntity<EventResponse> joinEvent(@Valid @RequestBody JoinEventRequest request, @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(eventService.joinEvent(request.getJoinCode(), UUID.fromString(jwt.getSubject())));
    }
    @DeleteMapping("/events/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable ("id") UUID id, @AuthenticationPrincipal Jwt jwt){
        eventService.deleteEvent(id, UUID.fromString(jwt.getSubject()));

        return ResponseEntity.ok("Event Deleted Successfully");
    }
    @PostMapping("/events/{id}")
    public ResponseEntity<EventResponse> updateEvent(@PathVariable ("id") UUID id, @Valid @RequestBody UpdateEventRequest updatedEvent, @AuthenticationPrincipal Jwt jwt){
        EventResponse eventResponse = eventService.updateEvent(id, updatedEvent, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok(eventResponse);
    }
}

