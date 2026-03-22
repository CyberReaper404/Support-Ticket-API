package com.example.supportticketapi.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AttachmentStorageHealthIndicator implements HealthIndicator {

    private final AttachmentStorageService attachmentStorageService;

    @Override
    public Health health() {
        return attachmentStorageService.health();
    }
}
