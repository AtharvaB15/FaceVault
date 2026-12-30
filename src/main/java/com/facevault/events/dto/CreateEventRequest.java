package com.facevault.events.dto;

import com.facevault.events.entity.UploadPermission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateEventRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
    @Size(max = 255)
    private String description;
    private UploadPermission uploadPermission;
}
