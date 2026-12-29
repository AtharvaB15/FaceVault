package com.facevault.events.mapper;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateEventResponse;
import com.facevault.events.dto.EventResponse;
import com.facevault.events.entity.Event;

public class EventMapper {
    public static Event mapToEvent(CreateEventRequest request){
        return new Event(
                request.getName(),
                request.getDescription()
        );
    }

    public static CreateEventResponse mapToCreateEventRespone(Event event){
        return new CreateEventResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getJoinCode(),
                event.getOrganiser().getUuid(),
                event.getUploadPermission(),
                event.getCreatedAt()
        );
    }

    public static EventResponse mapToEventResponse(Event event, boolean showJoinCode){
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                showJoinCode ? event.getJoinCode() : null,
                event.getOrganiser().getUuid(),
                event.getUploadPermission(),
                event.getCreatedAt()
        );
    }
}
