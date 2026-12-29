package com.facevault.events.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhotoResponse {
    private UUID id;
    private UUID eventId;
    private UUID uploadedBy;
    private String caption;
    private String contentType;
    private long size;
    private String url;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
