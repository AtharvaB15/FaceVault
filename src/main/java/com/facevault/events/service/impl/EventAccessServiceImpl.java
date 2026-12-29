package com.facevault.events.service.impl;

import com.facevault.events.entity.Event;
import com.facevault.events.entity.UploadPermission;
import com.facevault.events.repository.EventMemberRepo;
import com.facevault.events.service.EventAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventAccessServiceImpl implements EventAccessService {

    private final EventMemberRepo eventMemberRepo;

    @Override
    public boolean isOrganiser(Event event, UUID userId) {
        return event.getOrganiser().getUuid().equals(userId);
    }

    @Override
    public boolean isInEvent(Event event, UUID userId) {
        return isOrganiser(event, userId)
                || eventMemberRepo.existsByEvent_IdAndUser_Uuid(event.getId(), userId);
    }

    @Override
    public void checkCanViewPhotos(Event event, UUID userId) {
        if (!isInEvent(event, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this event to see its photos");
        }
    }

    @Override
    public void checkCanUploadPhotos(Event event, UUID userId) {
        if (isOrganiser(event, userId)) {
            return;
        }
        if (event.getUploadPermission() == UploadPermission.ORGANISER_ONLY) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the organiser can upload photos to this event");
        }
        if (!isInEvent(event, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this event to upload photos");
        }
    }
}
