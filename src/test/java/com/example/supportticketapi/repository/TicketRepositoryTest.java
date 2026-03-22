package com.example.supportticketapi.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.entity.TicketAttachment;
import com.example.supportticketapi.entity.TicketHistory;
import com.example.supportticketapi.enums.HistoryVisibility;
import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketHistoryType;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import com.example.supportticketapi.enums.UserRole;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("h2")
class TicketRepositoryTest {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private TicketHistoryRepository ticketHistoryRepository;

    @Autowired
    private TicketAttachmentRepository ticketAttachmentRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void shouldPersistTicketWithRequesterAndHistory() {
        AppUser requester = appUserRepository.save(AppUser.builder()
                .fullName("Maria")
                .email("maria.repo@empresa.com")
                .passwordHash("{noop}senha")
                .role(UserRole.USER)
                .active(true)
                .build());

        Ticket ticket = ticketRepository.save(Ticket.builder()
                .title("Teste repository")
                .description("Validando mapeamento JPA")
                .requester(requester)
                .status(TicketStatus.OPEN)
                .priority(TicketPriority.MEDIUM)
                .category(TicketCategory.SOFTWARE)
                .slaDueAt(LocalDateTime.now().plusHours(24))
                .build());

        ticketHistoryRepository.save(TicketHistory.builder()
                .ticket(ticket)
                .action("TICKET_CREATED")
                .type(TicketHistoryType.SYSTEM)
                .visibility(HistoryVisibility.PUBLIC)
                .message("Chamado criado.")
                .authorName("Maria")
                .authorRole(UserRole.USER)
                .build());

        testEntityManager.flush();
        testEntityManager.clear();

        Ticket detailed = ticketRepository.findDetailedById(ticket.getId()).orElseThrow();
        assertThat(detailed.getRequester().getEmail()).isEqualTo("maria.repo@empresa.com");
        assertThat(detailed.getHistories()).hasSize(1);
        assertThat(detailed.getHistories().get(0).getMessage()).isEqualTo("Chamado criado.");
    }

    @Test
    void shouldGenerateReferenceCodeAndTimestampsOnPersist() {
        AppUser requester = appUserRepository.save(AppUser.builder()
                .fullName("Carlos")
                .email("carlos.repo@empresa.com")
                .passwordHash("{noop}senha")
                .role(UserRole.USER)
                .active(true)
                .build());

        Ticket ticket = ticketRepository.save(Ticket.builder()
                .title("Teste timestamps")
                .description("Validando campos de auditoria")
                .requester(requester)
                .category(TicketCategory.ACCESS)
                .slaDueAt(LocalDateTime.now().plusHours(24))
                .build());

        assertThat(ticket.getReferenceCode()).startsWith("TCK-");
        assertThat(ticket.getCreatedAt()).isNotNull();
        assertThat(ticket.getUpdatedAt()).isNotNull();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.OPEN);
        assertThat(ticket.getPriority()).isEqualTo(TicketPriority.MEDIUM);
    }

    @Test
    void shouldCascadeDeleteHistoriesAndAttachmentsWhenTicketIsRemoved() {
        AppUser requester = appUserRepository.save(AppUser.builder()
                .fullName("Joana")
                .email("joana.repo@empresa.com")
                .passwordHash("{noop}senha")
                .role(UserRole.USER)
                .active(true)
                .build());

        Ticket ticket = Ticket.builder()
                .title("Teste cascade")
                .description("Validando exclusao em cascata")
                .requester(requester)
                .status(TicketStatus.OPEN)
                .priority(TicketPriority.MEDIUM)
                .category(TicketCategory.SOFTWARE)
                .slaDueAt(LocalDateTime.now().plusHours(24))
                .build();

        ticket.addHistory(TicketHistory.builder()
                .action("TICKET_CREATED")
                .type(TicketHistoryType.SYSTEM)
                .visibility(HistoryVisibility.PUBLIC)
                .message("Criado")
                .authorName("Joana")
                .authorRole(UserRole.USER)
                .build());

        ticket.addAttachment(TicketAttachment.builder()
                .originalFileName("arquivo.txt")
                .storedFileName("arquivo-interno.txt")
                .contentType("text/plain")
                .sizeBytes(12L)
                .visibility(HistoryVisibility.PUBLIC)
                .uploadedByName("Joana")
                .uploadedByRole(UserRole.USER)
                .storagePath("storage/arquivo-interno.txt")
                .build());

        Ticket saved = ticketRepository.save(ticket);
        testEntityManager.flush();

        ticketRepository.delete(saved);
        testEntityManager.flush();

        assertThat(ticketHistoryRepository.count()).isZero();
        assertThat(ticketAttachmentRepository.count()).isZero();
    }
}
