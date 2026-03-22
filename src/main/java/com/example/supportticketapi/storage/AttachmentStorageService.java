package com.example.supportticketapi.storage;

import com.example.supportticketapi.enums.AttachmentStorageProvider;
import org.springframework.boot.actuate.health.Health;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface AttachmentStorageService {

    StoredAttachment store(String ticketReferenceCode, MultipartFile file);

    Resource loadAsResource(String storagePath, String storageBucket);

    AttachmentStorageProvider provider();

    Health health();
}
