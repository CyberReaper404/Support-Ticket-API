package com.example.supportticketapi.controller;

import com.example.supportticketapi.dto.request.AddTicketHistoryRequest;
import com.example.supportticketapi.dto.request.AssignResponsibleRequest;
import com.example.supportticketapi.dto.request.CreateTicketRequest;
import com.example.supportticketapi.dto.request.UpdateTicketPriorityRequest;
import com.example.supportticketapi.dto.request.UpdateTicketStatusRequest;
import com.example.supportticketapi.dto.response.PagedResponse;
import com.example.supportticketapi.dto.response.TicketResponse;
import com.example.supportticketapi.dto.response.TicketSummaryResponse;
import com.example.supportticketapi.entity.TicketAttachment;
import com.example.supportticketapi.enums.HistoryVisibility;
import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import com.example.supportticketapi.security.AuthenticatedUser;
import com.example.supportticketapi.service.TicketService;
import com.example.supportticketapi.service.TicketWorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Chamados", description = "Operações para gestão de chamados técnicos internos")
public class TicketController {

    private final TicketService ticketService;
    private final TicketWorkflowService ticketWorkflowService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar chamado")
    public TicketResponse createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ticketService.createTicket(request, currentUser);
    }

    @GetMapping
    @Operation(summary = "Listar chamados com paginação, filtros e ordenação")
    public PagedResponse<TicketSummaryResponse> listTickets(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) TicketCategory category,
            @RequestParam(required = false) String assigneeEmail,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo,
            @RequestParam(required = false) Boolean overdue,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        return ticketService.listTickets(
                currentUser,
                status,
                priority,
                category,
                assigneeEmail,
                createdFrom,
                createdTo,
                overdue,
                search,
                page,
                size,
                sortBy,
                direction
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar chamado por ID")
    public TicketResponse getTicketById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ticketService.getTicketById(id, currentUser);
    }

    @GetMapping("/workflow/transitions")
    @Operation(summary = "Consultar transições permitidas de status")
    public Map<TicketStatus, List<TicketStatus>> getWorkflowTransitions() {
        return ticketWorkflowService.describeWorkflow();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ticket:status:update')")
    @Operation(summary = "Atualizar status do chamado")
    public TicketResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ticketService.updateStatus(id, request, currentUser);
    }

    @PatchMapping("/{id}/priority")
    @PreAuthorize("hasAuthority('ticket:priority:update')")
    @Operation(summary = "Atualizar prioridade do chamado")
    public TicketResponse updatePriority(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketPriorityRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ticketService.updatePriority(id, request, currentUser);
    }

    @PatchMapping("/{id}/assignee")
    @PreAuthorize("hasAuthority('ticket:assign')")
    @Operation(summary = "Atribuir responsável ao chamado")
    public TicketResponse assignResponsible(
            @PathVariable Long id,
            @Valid @RequestBody AssignResponsibleRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ticketService.assignResponsible(id, request, currentUser);
    }

    @PostMapping("/{id}/history")
    @Operation(summary = "Adicionar comentário ao chamado")
    public TicketResponse addHistory(
            @PathVariable Long id,
            @Valid @RequestBody AddTicketHistoryRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ticketService.addHistory(id, request, currentUser);
    }

    @PostMapping(path = "/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Enviar anexo para o chamado")
    public TicketResponse addAttachment(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file,
            @Parameter(description = "PUBLIC ou INTERNAL")
            @RequestParam(defaultValue = "PUBLIC") HistoryVisibility visibility,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ticketService.addAttachment(id, file, visibility, currentUser);
    }

    @GetMapping("/{ticketId}/attachments/{attachmentId}")
    @Operation(summary = "Baixar anexo do chamado")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long ticketId,
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        Resource resource = ticketService.downloadAttachment(ticketId, attachmentId, currentUser);
        TicketAttachment attachment = ticketService.findAttachmentOrThrow(ticketId, attachmentId);

        return ResponseEntity.ok()
                .contentType(resolveMediaType(attachment.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(attachment.getOriginalFileName())
                        .build()
                        .toString())
                .body(resource);
    }

    private MediaType resolveMediaType(String contentType) {
        try {
            return contentType != null ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_OCTET_STREAM;
        } catch (Exception exception) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
