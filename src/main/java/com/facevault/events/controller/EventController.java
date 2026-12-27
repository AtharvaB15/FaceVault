package com.facevault.events.controller;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateEventResponse;
import com.facevault.events.dto.EventResponse;
import com.facevault.events.dto.UpdateEventRequest;
import com.facevault.events.entity.Event;
import com.facevault.events.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping("/events")
    public ResponseEntity<CreateEventResponse> createEvent (@RequestBody CreateEventRequest request){
        CreateEventResponse createdEvent = eventService.createEvent(request);

        return new ResponseEntity<>(createdEvent, HttpStatus.CREATED);
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable("id")UUID id){
        EventResponse event = eventService.getEventById(id);

        return ResponseEntity.ok(event);
    }
    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getAllEvents(){
        List<EventResponse> events = eventService.getAllEvents();
        return ResponseEntity.ok(events);
    }
    @DeleteMapping("/events/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable ("id") UUID id){
        eventService.deleteEvent(id);

        return ResponseEntity.ok("Event Deleted Successfully");
    }
    @PostMapping("/events/{id}")
    public ResponseEntity<EventResponse> updateEvent(@PathVariable ("id") UUID id, @RequestBody UpdateEventRequest updatedEvent){
        EventResponse eventResponse = eventService.updateEvent(id, updatedEvent);
        return ResponseEntity.ok(eventResponse);
    }
}

