package com.facevault.events.repository;

import com.facevault.events.entity.FaceStatus;
import com.facevault.events.entity.Photo;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PhotoRepo extends JpaRepository<Photo, UUID> {
    List<Photo> findByEvent_IdOrderByCreatedAtDesc(UUID eventId);
    boolean existsByUploadedBy_Uuid(UUID userId);
    List<Photo> findTop10ByFaceStatusOrderByCreatedAtAsc(FaceStatus faceStatus);

    @Transactional
    @Modifying
    @Query("update Photo p set p.faceStatus = :status, p.faceCount = :count where p.id = :id")
    void updateFaceResult(@Param("id") UUID id, @Param("status") FaceStatus status, @Param("count") Integer count);
}
