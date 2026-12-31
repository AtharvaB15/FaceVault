package com.facevault.events.controller;

import com.facevault.events.dto.FaceBoxResponse;
import com.facevault.events.dto.PhotoFile;
import com.facevault.events.dto.PhotoResponse;
import com.facevault.events.dto.UpdatePhotoRequest;
import com.facevault.events.service.FaceClient;
import com.facevault.events.service.PhotoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PhotoController {
    private final PhotoService photoService;

    @PostMapping(value = "/events/{eventId}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PhotoResponse> uploadPhoto(@PathVariable("eventId") UUID eventId,
                                                     @RequestParam("file") MultipartFile file,
                                                     @RequestParam(value = "caption", required = false) @Size(max = 500) String caption,
                                                     @AuthenticationPrincipal Jwt jwt){
        PhotoResponse photo = photoService.uploadPhoto(eventId, UUID.fromString(jwt.getSubject()), file, caption);
        return new ResponseEntity<>(photo, HttpStatus.CREATED);
    }

    @GetMapping("/events/{eventId}/photos")
    public ResponseEntity<List<PhotoResponse>> getPhotosByEvent(@PathVariable("eventId") UUID eventId, @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(photoService.getPhotosByEvent(eventId, UUID.fromString(jwt.getSubject())));
    }

    @GetMapping("/photos/{id}")
    public ResponseEntity<PhotoResponse> getPhotoById(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(photoService.getPhotoById(id, UUID.fromString(jwt.getSubject())));
    }

    @GetMapping("/photos/{id}/file")
    public ResponseEntity<Resource> getPhotoFile(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt){
        PhotoFile file = photoService.getPhotoFile(id, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .body(file.resource());
    }

    @PostMapping("/photos/{id}")
    public ResponseEntity<PhotoResponse> updatePhoto(@PathVariable("id") UUID id,
                                                     @Valid @RequestBody UpdatePhotoRequest request,
                                                     @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(photoService.updatePhoto(id, UUID.fromString(jwt.getSubject()), request));
    }

    @DeleteMapping("/photos/{id}")
    public ResponseEntity<String> deletePhoto(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt){
        photoService.deletePhoto(id, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok("Photo Deleted Successfully");
    }


    private final FaceClient faceClient;

    @GetMapping("/photos/{id}/faces")
    public ResponseEntity<List<FaceBoxResponse>> getFaces(@PathVariable ("id") UUID id, @AuthenticationPrincipal Jwt jwt){
        PhotoFile file = photoService.getPhotoFile(id, UUID.fromString(jwt.getSubject()));
        List<FaceBoxResponse> faces = faceClient.detectedFaces(file.resource()).stream()
                .map(face -> new FaceBoxResponse(face.box(), face.score()))
                .toList();
        return ResponseEntity.ok(faces);
    }
}
