package com.facevault.events.repository;

import com.facevault.events.entity.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PhotoRepo extends JpaRepository<Photo, UUID> {
    List<Photo> findByEvent_IdOrderByCreatedAtDesc(UUID eventId);
    boolean existsByUploadedBy_Uuid(UUID userId);
}
