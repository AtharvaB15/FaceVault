package com.facevault.events.service;


import com.facevault.events.entity.FaceStatus;
import com.facevault.events.entity.Photo;
import com.facevault.events.repository.PhotoRepo;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Component
@RequiredArgsConstructor
public class FaceWorker {
    private final PhotoRepo photoRepo;
    private final PhotoStorage photoStorage;
    private final FaceClient faceClient;

    @Scheduled(fixedDelay = 2000)
    public void processPendingPhotos(){
        for (Photo photo : photoRepo.findTop10ByFaceStatusOrderByCreatedAtAsc(FaceStatus.PENDING)){
            try {
                Resource image = photoStorage.load(photo.getStoredName());
                if(!image.exists()){
                    photoRepo.updateFaceResult(photo.getId(), FaceStatus.FAILED, null);
                    continue;
                }
                int count = faceClient.detectedFaces(image).size();
                photoRepo.updateFaceResult(photo.getId(), FaceStatus.DONE, count);
            } catch (ResponseStatusException e){
                if (e.getStatusCode() == HttpStatus.BAD_GATEWAY){
                    log.warn("Face service is down, will try again");
                    return;
                }
                photoRepo.updateFaceResult(photo.getId(), FaceStatus.FAILED, null);
            }
        }
    }
}
