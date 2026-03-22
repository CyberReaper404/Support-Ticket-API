package com.example.supportticketapi.dto.response;

import com.example.supportticketapi.enums.AttachmentStorageProvider;
import com.example.supportticketapi.enums.HistoryVisibility;
import com.example.supportticketapi.enums.UserRole;
import java.time.LocalDateTime;

public record TicketAttachmentResponse(
        Long id,
        String originalFileName,
        String contentType,
        Long sizeBytes,
        HistoryVisibility visibility,
        String uploadedByName,
        UserRole uploadedByRole,
        AttachmentStorageProvider storageProvider,
        LocalDateTime createdAt,
        String downloadUrl
) {
}
