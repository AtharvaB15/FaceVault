package com.facevault.events.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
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
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    // Lets the column be added to a table that already has events
    @ColumnDefault("'MEMBERS'")
    private UploadPermission uploadPermission = UploadPermission.MEMBERS;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organiser_id", nullable = false)
    private User organiser;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
