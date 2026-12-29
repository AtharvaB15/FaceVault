package com.facevault.events.dto;

import org.springframework.core.io.Resource;

public record PhotoFile(Resource resource, String contentType) {
}
