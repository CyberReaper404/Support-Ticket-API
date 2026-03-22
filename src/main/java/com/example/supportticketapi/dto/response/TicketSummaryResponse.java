package com.example.supportticketapi.dto.response;

import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import java.time.LocalDateTime;

public record TicketSummaryResponse(
        Long id,
        String referenceCode,
        String title,
        TicketStatus status,
        TicketPriority priority,
        TicketCategory category,
        UserSummaryResponse requester,
        UserSummaryResponse assignee,
        LocalDateTime slaDueAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean overdue
) {
}
