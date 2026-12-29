package com.facevault.events.repository;

import com.facevault.events.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EventRepo extends JpaRepository<Event, UUID> {
    boolean existsByJoinCode (String joinCode);
    Optional<Event> findByJoinCode(String joinCode);
    boolean existsByOrganiser_Uuid(UUID organiserId);
}
