package com.facevault.events.service;

import org.springframework.core.io.Resource;

public interface PhotoStorage {
    void save(String storedName, byte[] bytes);
    Resource load(String storedName);
    void delete(String storedName);
}
