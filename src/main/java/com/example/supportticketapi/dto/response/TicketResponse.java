package com.example.supportticketapi.dto.response;

import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import java.time.LocalDateTime;
import java.util.List;

public record TicketResponse(
        Long id,
        String referenceCode,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        TicketCategory category,
        UserSummaryResponse requester,
        UserSummaryResponse assignee,
        LocalDateTime slaDueAt,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean overdue,
        List<TicketStatus> allowedNextStatuses,
        List<TicketHistoryResponse> histories,
        List<TicketAttachmentResponse> attachments
) {
}
