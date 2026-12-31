package com.facevault.events.mapper;

import com.facevault.events.dto.PhotoResponse;
import com.facevault.events.entity.Photo;

public class PhotoMapper {
    public static PhotoResponse mapToPhotoResponse(Photo photo){
        return new PhotoResponse(
                photo.getId(),
                photo.getEvent().getId(),
                photo.getUploadedBy().getUuid(),
                photo.getCaption(),
                photo.getContentType(),
                photo.getSize(),
                "/photos/" + photo.getId() + "/file",
                photo.getFaceStatus(),
                photo.getFaceCount(),
                photo.getCreatedAt(),
                photo.getUpdatedAt()
        );
    }
}
