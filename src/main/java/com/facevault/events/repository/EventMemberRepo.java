package com.facevault.events.repository;

import com.facevault.events.entity.EventMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;
import java.util.UUID;

public interface EventMemberRepo extends JpaRepository<EventMember, UUID> {
    boolean existsByEvent_IdAndUser_Uuid(UUID eventId, UUID userId);
    void deleteByEvent_Id(UUID eventId);
    void deleteByUser_Uuid(UUID userId);

    @Query("select m.event.id from EventMember m where m.user.uuid = :userId")
    Set<UUID> findEventIdsByUserId(@Param("userId") UUID userId);
}
