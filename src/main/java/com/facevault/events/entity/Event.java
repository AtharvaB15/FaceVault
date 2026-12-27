package com.facevault.events.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor

public class Event {
    @Id
    @GeneratedValue
    private UUID id;
    private String name;

    public Event(String name, String description) {
        this.name = name;
        this.description = description;
    }

    private String description;
    private String joinCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
