package com.facevault.events.dto;

import com.facevault.events.entity.UploadPermission;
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
public class CreateEventResponse {
    private UUID id;
    private String name;
    private String description;
    private String joinCode;
    private UUID organiserId;
    private UploadPermission uploadPermission;
    private LocalDateTime createdAt;
}
