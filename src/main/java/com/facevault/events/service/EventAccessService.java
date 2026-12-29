package com.facevault.events.service;

import com.facevault.events.entity.Event;

import java.util.UUID;

public interface EventAccessService {
    boolean isOrganiser(Event event, UUID userId);
    boolean isInEvent(Event event, UUID userId);
    void checkCanViewPhotos(Event event, UUID userId);
    void checkCanUploadPhotos(Event event, UUID userId);
}
