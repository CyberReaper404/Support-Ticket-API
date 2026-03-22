package com.example.supportticketapi.service;

import com.example.supportticketapi.dto.request.AddTicketHistoryRequest;
import com.example.supportticketapi.dto.request.AssignResponsibleRequest;
import com.example.supportticketapi.dto.request.CreateTicketRequest;
import com.example.supportticketapi.dto.request.UpdateTicketPriorityRequest;
import com.example.supportticketapi.dto.request.UpdateTicketStatusRequest;
import com.example.supportticketapi.dto.response.PagedResponse;
import com.example.supportticketapi.dto.response.TicketResponse;
import com.example.supportticketapi.dto.response.TicketSummaryResponse;
import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.entity.TicketAttachment;
import com.example.supportticketapi.entity.TicketHistory;
import com.example.supportticketapi.enums.HistoryVisibility;
import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketHistoryType;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import com.example.supportticketapi.exception.BusinessException;
import com.example.supportticketapi.exception.ResourceNotFoundException;
import com.example.supportticketapi.mapper.TicketMapper;
import com.example.supportticketapi.observability.TicketMetricsService;
import com.example.supportticketapi.repository.TicketAttachmentRepository;
import com.example.supportticketapi.repository.TicketRepository;
import com.example.supportticketapi.security.AuthenticatedUser;
import com.example.supportticketapi.specification.TicketSpecifications;
import com.example.supportticketapi.storage.AttachmentStorageService;
import com.example.supportticketapi.storage.StoredAttachment;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketAttachmentRepository ticketAttachmentRepository;
    private final TicketHistoryService ticketHistoryService;
    private final TicketMapper ticketMapper;
    private final TicketAuthorizationService ticketAuthorizationService;
    private final TicketSlaService ticketSlaService;
    private final AttachmentStorageService attachmentStorageService;
    private final TicketWorkflowService ticketWorkflowService;
    private final TicketMetricsService ticketMetricsService;
    private final TicketParticipantService ticketParticipantService;

    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request, AuthenticatedUser currentUser) {
        long started = System.nanoTime();
        var requester = ticketParticipantService.resolveRequester(request.requesterEmail(), request.requesterName(), currentUser);
        var assignee = ticketParticipantService.resolveAssignee(request.assignee());
        LocalDateTime now = LocalDateTime.now();

        Ticket ticket = Ticket.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .requester(requester)
                .assignee(assignee)
                .category(request.category())
                .status(TicketStatus.OPEN)
                .priority(TicketPriority.MEDIUM)
                .slaDueAt(ticketSlaService.calculateDueAt(TicketPriority.MEDIUM, now))
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);
        createSystemHistory(
                savedTicket,
                "TICKET_CREATED",
                HistoryVisibility.PUBLIC,
                "Chamado criado com status OPEN e prioridade MEDIUM.",
                currentUser
        );

        if (assignee != null) {
            createSystemHistory(
                    savedTicket,
                    "ASSIGNEE_UPDATED",
                    HistoryVisibility.INTERNAL,
                    "Responsável inicial definido para " + assignee.getFullName() + ".",
                    currentUser
            );
        }

        ticketMetricsService.recordTicketCreated(savedTicket.getCategory());
        ticketMetricsService.recordOperationDuration("ticket.create", System.nanoTime() - started);
        return getTicketById(savedTicket.getId(), currentUser);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TicketSummaryResponse> listTickets(
            AuthenticatedUser currentUser,
            TicketStatus status,
            TicketPriority priority,
            TicketCategory category,
            String assigneeEmail,
            LocalDate createdFrom,
            LocalDate createdTo,
            Boolean overdue,
            String search,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        long started = System.nanoTime();
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.fromOptionalString(direction).orElse(Sort.Direction.DESC), safeSort(sortBy))
        );

        Specification<Ticket> specification = Specification.where(TicketSpecifications.statusEquals(status))
                .and(TicketSpecifications.priorityEquals(priority))
                .and(TicketSpecifications.categoryEquals(category))
                .and(TicketSpecifications.assigneeEmailEquals(assigneeEmail))
                .and(TicketSpecifications.createdAtBetween(createdFrom, createdTo))
                .and(TicketSpecifications.overdue(overdue))
                .and(TicketSpecifications.search(search));

        if (!currentUser.isTechnician()) {
            specification = specification.and(TicketSpecifications.requesterIdEquals(currentUser.getId()));
        }

        PagedResponse<TicketSummaryResponse> response = ticketMapper.toPagedResponse(
                ticketRepository.findAll(specification, pageable)
        );
        ticketMetricsService.recordTicketListAccess(currentUser.isTechnician() ? "queue" : "own");
        ticketMetricsService.recordOperationDuration("ticket.list", System.nanoTime() - started);
        return response;
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long id, AuthenticatedUser currentUser) {
        long started = System.nanoTime();
        Ticket ticket = findDetailedTicketOrThrow(id);
        ticketAuthorizationService.assertCanAccess(currentUser, ticket);

        TicketResponse response = ticketMapper.toResponse(
                ticket,
                ticketWorkflowService.allowedTransitionsFrom(ticket.getStatus()),
                visibleHistories(ticket, currentUser),
                visibleAttachments(ticket, currentUser)
        );

        ticketMetricsService.recordOperationDuration("ticket.detail", System.nanoTime() - started);
        return response;
    }

    @Transactional
    public TicketResponse updateStatus(Long id, UpdateTicketStatusRequest request, AuthenticatedUser currentUser) {
        long started = System.nanoTime();
        ticketAuthorizationService.assertTechnician(currentUser);
        Ticket ticket = findTicketOrThrow(id);

        if (ticket.getStatus() == request.status()) {
            throw new BusinessException("O chamado já está com o status informado.");
        }

        ticketWorkflowService.assertTransitionAllowed(ticket.getStatus(), request.status());

        TicketStatus previousStatus = ticket.getStatus();
        ticket.setStatus(request.status());
        updateResolvedAt(ticket, previousStatus, request.status());

        Ticket updatedTicket = ticketRepository.save(ticket);
        createSystemHistory(
                updatedTicket,
                "STATUS_UPDATED",
                HistoryVisibility.PUBLIC,
                buildChangeMessage("Status alterado de " + previousStatus + " para " + request.status() + ".", request.note()),
                currentUser
        );

        ticketMetricsService.recordStatusTransition(previousStatus, request.status());
        ticketMetricsService.recordOperationDuration("ticket.status.update", System.nanoTime() - started);
        return getTicketById(updatedTicket.getId(), currentUser);
    }

    @Transactional
    public TicketResponse updatePriority(Long id, UpdateTicketPriorityRequest request, AuthenticatedUser currentUser) {
        long started = System.nanoTime();
        ticketAuthorizationService.assertTechnician(currentUser);
        Ticket ticket = findTicketOrThrow(id);

        if (ticket.getPriority() == request.priority()) {
            throw new BusinessException("O chamado já está com a prioridade informada.");
        }

        TicketPriority previousPriority = ticket.getPriority();
        ticket.setPriority(request.priority());
        if (ticket.getResolvedAt() == null) {
            ticket.setSlaDueAt(ticketSlaService.calculateDueAt(request.priority(), LocalDateTime.now()));
        }

        Ticket updatedTicket = ticketRepository.save(ticket);
        createSystemHistory(
                updatedTicket,
                "PRIORITY_UPDATED",
                HistoryVisibility.INTERNAL,
                buildChangeMessage("Prioridade alterada de " + previousPriority + " para " + request.priority() + ".", request.note()),
                currentUser
        );

        ticketMetricsService.recordPriorityUpdated(previousPriority, request.priority());
        ticketMetricsService.recordOperationDuration("ticket.priority.update", System.nanoTime() - started);
        return getTicketById(updatedTicket.getId(), currentUser);
    }

    @Transactional
    public TicketResponse assignResponsible(Long id, AssignResponsibleRequest request, AuthenticatedUser currentUser) {
        long started = System.nanoTime();
        ticketAuthorizationService.assertTechnician(currentUser);
        Ticket ticket = findTicketOrThrow(id);
        var newAssignee = ticketParticipantService.findUserByEmailOrThrow(request.assignee());

        if (ticket.getAssignee() != null && ticket.getAssignee().getId().equals(newAssignee.getId())) {
            throw new BusinessException("O chamado já está atribuído ao responsável informado.");
        }

        String previousAssignee = ticket.getAssignee() != null
                ? ticket.getAssignee().getFullName()
                : "não atribuído";

        ticket.setAssignee(newAssignee);
        Ticket updatedTicket = ticketRepository.save(ticket);
        createSystemHistory(
                updatedTicket,
                "ASSIGNEE_UPDATED",
                HistoryVisibility.INTERNAL,
                buildChangeMessage(
                        "Responsável alterado de " + previousAssignee + " para " + newAssignee.getFullName() + ".",
                        request.note()
                ),
                currentUser
        );

        ticketMetricsService.recordAssigneeUpdated();
        ticketMetricsService.recordOperationDuration("ticket.assignee.update", System.nanoTime() - started);
        return getTicketById(updatedTicket.getId(), currentUser);
    }

    @Transactional
    public TicketResponse addHistory(Long id, AddTicketHistoryRequest request, AuthenticatedUser currentUser) {
        long started = System.nanoTime();
        Ticket ticket = findTicketOrThrow(id);
        ticketAuthorizationService.assertCanAccess(currentUser, ticket);

        if (request.visibility() == HistoryVisibility.INTERNAL) {
            ticketAuthorizationService.assertTechnician(currentUser);
        }

        ticketHistoryService.createAndSave(
                ticket,
                "COMMENT_ADDED",
                TicketHistoryType.COMMENT,
                request.visibility(),
                request.message().trim(),
                currentUser.getFullName(),
                currentUser.getRole()
        );
        touchAndSave(ticket);

        ticketMetricsService.recordCommentAdded(request.visibility());
        ticketMetricsService.recordOperationDuration("ticket.history.add", System.nanoTime() - started);
        return getTicketById(ticket.getId(), currentUser);
    }

    @Transactional
    public TicketResponse addAttachment(
            Long id,
            MultipartFile file,
            HistoryVisibility visibility,
            AuthenticatedUser currentUser
    ) {
        long started = System.nanoTime();
        Ticket ticket = findTicketOrThrow(id);
        ticketAuthorizationService.assertCanAccess(currentUser, ticket);

        if (visibility == HistoryVisibility.INTERNAL) {
            ticketAuthorizationService.assertTechnician(currentUser);
        }

        StoredAttachment storedAttachment = attachmentStorageService.store(ticket.getReferenceCode(), file);
        TicketAttachment attachment = TicketAttachment.builder()
                .ticket(ticket)
                .originalFileName(storedAttachment.originalFileName())
                .storedFileName(storedAttachment.storedFileName())
                .contentType(storedAttachment.contentType())
                .sizeBytes(storedAttachment.sizeBytes())
                .visibility(visibility)
                .uploadedByName(currentUser.getFullName())
                .uploadedByRole(currentUser.getRole())
                .storagePath(storedAttachment.storagePath())
                .storageProvider(storedAttachment.provider())
                .storageBucket(storedAttachment.bucket())
                .build();

        ticket.addAttachment(attachment);
        ticketAttachmentRepository.save(attachment);
        createSystemHistory(
                ticket,
                "ATTACHMENT_ADDED",
                visibility,
                "Anexo enviado: " + storedAttachment.originalFileName() + ".",
                currentUser
        );
        touchAndSave(ticket);

        ticketMetricsService.recordAttachmentUploaded(visibility, storedAttachment.provider());
        ticketMetricsService.recordOperationDuration("ticket.attachment.add", System.nanoTime() - started);
        return getTicketById(ticket.getId(), currentUser);
    }

    @Transactional(readOnly = true)
    public Resource downloadAttachment(Long ticketId, Long attachmentId, AuthenticatedUser currentUser) {
        Ticket ticket = findDetailedTicketOrThrow(ticketId);
        ticketAuthorizationService.assertCanAccess(currentUser, ticket);

        TicketAttachment attachment = findAttachmentOrThrow(ticketId, attachmentId);
        if (attachment.getVisibility() == HistoryVisibility.INTERNAL && !currentUser.isTechnician()) {
            throw new BusinessException("Você não possui acesso a este anexo interno.");
        }

        return attachmentStorageService.loadAsResource(attachment.getStoragePath(), attachment.getStorageBucket());
    }

    @Transactional(readOnly = true)
    public TicketAttachment findAttachmentOrThrow(Long ticketId, Long attachmentId) {
        return ticketAttachmentRepository.findByIdAndTicketId(attachmentId, ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Anexo não encontrado."));
    }

    private Ticket findTicketOrThrow(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chamado com ID " + id + " não encontrado."));
    }

    private Ticket findDetailedTicketOrThrow(Long id) {
        return ticketRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chamado com ID " + id + " não encontrado."));
    }

    private List<TicketHistory> visibleHistories(Ticket ticket, AuthenticatedUser currentUser) {
        return ticket.getHistories().stream()
                .filter(history -> currentUser.isTechnician() || history.getVisibility() == HistoryVisibility.PUBLIC)
                .toList();
    }

    private List<TicketAttachment> visibleAttachments(Ticket ticket, AuthenticatedUser currentUser) {
        return ticket.getAttachments().stream()
                .filter(attachment -> currentUser.isTechnician() || attachment.getVisibility() == HistoryVisibility.PUBLIC)
                .toList();
    }

    private void createSystemHistory(
            Ticket ticket,
            String action,
            HistoryVisibility visibility,
            String message,
            AuthenticatedUser currentUser
    ) {
        ticketHistoryService.createAndSave(
                ticket,
                action,
                TicketHistoryType.SYSTEM,
                visibility,
                message,
                currentUser.getFullName(),
                currentUser.getRole()
        );
    }

    private void updateResolvedAt(Ticket ticket, TicketStatus previousStatus, TicketStatus newStatus) {
        if (newStatus == TicketStatus.RESOLVED || newStatus == TicketStatus.CLOSED) {
            ticket.setResolvedAt(LocalDateTime.now());
        } else if (previousStatus == TicketStatus.RESOLVED || previousStatus == TicketStatus.CLOSED) {
            ticket.setResolvedAt(null);
        }
    }

    private void touchAndSave(Ticket ticket) {
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);
    }

    private String safeSort(String sortBy) {
        String resolvedSort = sortBy == null ? "createdAt" : sortBy;
        return switch (resolvedSort) {
            case "priority", "status", "updatedAt", "slaDueAt", "title", "createdAt" -> resolvedSort;
            default -> "createdAt";
        };
    }

    private String buildChangeMessage(String defaultMessage, String note) {
        return StringUtils.hasText(note) ? defaultMessage + " Observação: " + note.trim() : defaultMessage;
    }
}
