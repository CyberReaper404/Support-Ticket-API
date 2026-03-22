package com.example.supportticketapi.storage;

import com.example.supportticketapi.enums.AttachmentStorageProvider;

public record StoredAttachment(
        String originalFileName,
        String storedFileName,
        String contentType,
        long sizeBytes,
        String storagePath,
        AttachmentStorageProvider provider,
        String bucket
) {
}
