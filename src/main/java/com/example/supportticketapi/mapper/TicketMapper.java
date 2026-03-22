package com.example.supportticketapi.mapper;

import com.example.supportticketapi.dto.response.PagedResponse;
import com.example.supportticketapi.dto.response.TicketAttachmentResponse;
import com.example.supportticketapi.dto.response.TicketHistoryResponse;
import com.example.supportticketapi.dto.response.TicketResponse;
import com.example.supportticketapi.dto.response.TicketSummaryResponse;
import com.example.supportticketapi.dto.response.UserSummaryResponse;
import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.entity.TicketAttachment;
import com.example.supportticketapi.entity.TicketHistory;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponse toResponse(
            Ticket ticket,
            List<com.example.supportticketapi.enums.TicketStatus> allowedNextStatuses,
            List<TicketHistory> visibleHistories,
            List<TicketAttachment> visibleAttachments
    ) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getReferenceCode(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getCategory(),
                toUserSummary(ticket.getRequester()),
                toUserSummary(ticket.getAssignee()),
                ticket.getSlaDueAt(),
                ticket.getResolvedAt(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                isOverdue(ticket),
                allowedNextStatuses,
                visibleHistories.stream()
                        .sorted(Comparator.comparing(TicketHistory::getCreatedAt))
                        .map(this::toHistoryResponse)
                        .toList(),
                visibleAttachments.stream()
                        .sorted(Comparator.comparing(TicketAttachment::getCreatedAt))
                        .map(this::toAttachmentResponse)
                        .toList()
        );
    }

    public TicketSummaryResponse toSummary(Ticket ticket) {
        return new TicketSummaryResponse(
                ticket.getId(),
                ticket.getReferenceCode(),
                ticket.getTitle(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getCategory(),
                toUserSummary(ticket.getRequester()),
                toUserSummary(ticket.getAssignee()),
                ticket.getSlaDueAt(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                isOverdue(ticket)
        );
    }

    public PagedResponse<TicketSummaryResponse> toPagedResponse(Page<Ticket> page) {
        String sort = page.getSort().isSorted() ? page.getSort().toString() : "unsorted";
        return new PagedResponse<>(
                page.getContent().stream().map(this::toSummary).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                sort
        );
    }

    public TicketHistoryResponse toHistoryResponse(TicketHistory history) {
        return new TicketHistoryResponse(
                history.getId(),
                history.getAction(),
                history.getType(),
                history.getVisibility(),
                history.getMessage(),
                history.getAuthorName(),
                history.getAuthorRole(),
                history.getCreatedAt()
        );
    }

    public TicketAttachmentResponse toAttachmentResponse(TicketAttachment attachment) {
        return new TicketAttachmentResponse(
                attachment.getId(),
                attachment.getOriginalFileName(),
                attachment.getContentType(),
                attachment.getSizeBytes(),
                attachment.getVisibility(),
                attachment.getUploadedByName(),
                attachment.getUploadedByRole(),
                attachment.getStorageProvider(),
                attachment.getCreatedAt(),
                "/api/tickets/" + attachment.getTicket().getId() + "/attachments/" + attachment.getId()
        );
    }

    public UserSummaryResponse toUserSummary(AppUser user) {
        if (user == null) {
            return null;
        }
        return new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }

    private boolean isOverdue(Ticket ticket) {
        return ticket.getResolvedAt() == null && ticket.getSlaDueAt().isBefore(LocalDateTime.now());
    }
}
