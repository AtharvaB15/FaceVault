package com.facevault.events.dto;

import jakarta.validation.constraints.Email;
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
public class CreateUserResponse {
    private UUID uuid;
    private String name;
    @Email
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
