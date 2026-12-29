package com.facevault.events.service.impl;

import com.facevault.events.service.PhotoStorage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Service
public class LocalPhotoStorage implements PhotoStorage {

    private final Path folder;

    public LocalPhotoStorage(@Value("${app.upload-dir}") String uploadDir) {
        this.folder = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public void save(String storedName, byte[] bytes) {
        try {
            Files.createDirectories(folder);
            Files.write(folder.resolve(storedName), bytes);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save photo", e);
        }
    }

    @Override
    public Resource load(String storedName) {
        return new FileSystemResource(folder.resolve(storedName));
    }

    @Override
    public void delete(String storedName) {
        try {
            Files.deleteIfExists(folder.resolve(storedName));
        } catch (IOException e) {
            // The photo is already gone from the database, so a leftover file is harmless
            log.warn("Could not delete photo file {}", storedName, e);
        }
    }
}
