package com.facevault.events.service;

import com.facevault.events.dto.PhotoFile;
import com.facevault.events.dto.PhotoResponse;
import com.facevault.events.dto.UpdatePhotoRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface PhotoService {
    PhotoResponse uploadPhoto(UUID eventId, UUID userId, MultipartFile file, String caption);
    List<PhotoResponse> getPhotosByEvent(UUID eventId, UUID userId);
    PhotoResponse getPhotoById(UUID id, UUID userId);
    PhotoFile getPhotoFile(UUID id, UUID userId);
    PhotoResponse updatePhoto(UUID id, UUID userId, UpdatePhotoRequest request);
    void deletePhoto(UUID id, UUID userId);
    void deletePhotosOfEvent(UUID eventId);
}
