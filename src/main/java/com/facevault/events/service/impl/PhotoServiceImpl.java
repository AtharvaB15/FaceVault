package com.facevault.events.service.impl;

import com.facevault.events.dto.PhotoFile;
import com.facevault.events.dto.PhotoResponse;
import com.facevault.events.dto.UpdatePhotoRequest;
import com.facevault.events.entity.Event;
import com.facevault.events.entity.Photo;
import com.facevault.events.entity.User;
import com.facevault.events.mapper.PhotoMapper;
import com.facevault.events.repository.EventRepo;
import com.facevault.events.repository.PhotoRepo;
import com.facevault.events.repository.UserRepo;
import com.facevault.events.service.EventAccessService;
import com.facevault.events.service.PhotoService;
import com.facevault.events.service.PhotoStorage;
import com.facevault.events.util.ImageTypeDetector;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PhotoServiceImpl implements PhotoService {

    private final PhotoRepo photoRepo;
    private final EventRepo eventRepo;
    private final UserRepo userRepo;
    private final PhotoStorage photoStorage;
    private final EventAccessService eventAccessService;

    @Override
    public PhotoResponse uploadPhoto(UUID eventId, UUID userId, MultipartFile file, String caption) {
        Event event = eventRepo.findById(eventId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        User user = userRepo.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User no longer exists"));
        eventAccessService.checkCanUploadPhotos(event, userId);
        byte[] bytes = readBytes(file);
        String contentType = ImageTypeDetector.detect(bytes);
        if (contentType == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only JPEG, PNG and WebP images are allowed");
        }

        Photo photo = new Photo();
        photo.setEvent(event);
        photo.setUploadedBy(user);
        photo.setStoredName(UUID.randomUUID() + "." + contentType.substring("image/".length()));
        photo.setContentType(contentType);
        photo.setSize(bytes.length);
        photo.setCaption(caption);
        LocalDateTime now = LocalDateTime.now();
        photo.setCreatedAt(now);
        photo.setUpdatedAt(now);

        photoStorage.save(photo.getStoredName(), bytes);
        try {
            return PhotoMapper.mapToPhotoResponse(photoRepo.save(photo));
        } catch (RuntimeException e) {
            photoStorage.delete(photo.getStoredName());
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PhotoResponse> getPhotosByEvent(UUID eventId, UUID userId) {
        Event event = eventRepo.findById(eventId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        eventAccessService.checkCanViewPhotos(event, userId);
        return photoRepo.findByEvent_IdOrderByCreatedAtDesc(eventId).stream()
                .map(PhotoMapper::mapToPhotoResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PhotoResponse getPhotoById(UUID id, UUID userId) {
        Photo photo = findPhoto(id);
        eventAccessService.checkCanViewPhotos(photo.getEvent(), userId);
        return PhotoMapper.mapToPhotoResponse(photo);
    }

    @Override
    @Transactional(readOnly = true)
    public PhotoFile getPhotoFile(UUID id, UUID userId) {
        Photo photo = findPhoto(id);
        eventAccessService.checkCanViewPhotos(photo.getEvent(), userId);
        Resource resource = photoStorage.load(photo.getStoredName());
        if (!resource.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo file not found");
        }
        return new PhotoFile(resource, photo.getContentType());
    }

    @Override
    @Transactional
    public PhotoResponse updatePhoto(UUID id, UUID userId, UpdatePhotoRequest request) {
        Photo photo = findPhoto(id);
        if (!photo.getUploadedBy().getUuid().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the uploader can edit this photo");
        }
        photo.setCaption(request.getCaption());
        photo.setUpdatedAt(LocalDateTime.now());
        return PhotoMapper.mapToPhotoResponse(photoRepo.save(photo));
    }

    @Override
    @Transactional
    public void deletePhoto(UUID id, UUID userId) {
        Photo photo = findPhoto(id);
        boolean isUploader = photo.getUploadedBy().getUuid().equals(userId);
        boolean isOrganiser = eventAccessService.isOrganiser(photo.getEvent(), userId);
        if (!isUploader && !isOrganiser) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the uploader or the event organiser can delete this photo");
        }
        photoRepo.delete(photo);
        deleteFilesAfterCommit(List.of(photo));
    }

    @Override
    @Transactional
    public void deletePhotosOfEvent(UUID eventId) {
        List<Photo> photos = photoRepo.findByEvent_IdOrderByCreatedAtDesc(eventId);
        photoRepo.deleteAll(photos);
        deleteFilesAfterCommit(photos);
    }

    private Photo findPhoto(UUID id) {
        return photoRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found"));
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read uploaded file", e);
        }
    }

    // Files can't be rolled back, so only delete them once the database change has succeeded
    private void deleteFilesAfterCommit(List<Photo> photos) {
        List<String> names = photos.stream().map(Photo::getStoredName).toList();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                names.forEach(photoStorage::delete);
            }
        });
    }
}
