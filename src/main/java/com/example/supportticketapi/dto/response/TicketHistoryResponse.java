package com.example.supportticketapi.dto.response;

import com.example.supportticketapi.enums.HistoryVisibility;
import com.example.supportticketapi.enums.TicketHistoryType;
import com.example.supportticketapi.enums.UserRole;
import java.time.LocalDateTime;

public record TicketHistoryResponse(
        Long id,
        String action,
        TicketHistoryType type,
        HistoryVisibility visibility,
        String message,
        String authorName,
        UserRole authorRole,
        LocalDateTime createdAt
) {
}
