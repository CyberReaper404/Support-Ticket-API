package com.example.supportticketapi.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.TicketPriority;
import com.example.supportticketapi.enums.TicketStatus;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.exception.ForbiddenOperationException;
import com.example.supportticketapi.security.AuthenticatedUser;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TicketAuthorizationServiceTest {

    private final TicketAuthorizationService service = new TicketAuthorizationService();

    @Test
    void shouldAllowTechnicianToAccessAnyTicket() {
        Ticket ticket = buildTicket(1L);
        AuthenticatedUser technician = authenticatedUser(99L, UserRole.TECHNICIAN);

        assertThatCode(() -> service.assertCanAccess(technician, ticket)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectRegularUserAccessingAnotherUsersTicket() {
        Ticket ticket = buildTicket(1L);
        AuthenticatedUser user = authenticatedUser(2L, UserRole.USER);

        assertThatThrownBy(() -> service.assertCanAccess(user, ticket))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Você não possui acesso a este chamado.");
    }

    @Test
    void shouldRejectTechnicianOnlyOperationForRegularUser() {
        AuthenticatedUser user = authenticatedUser(2L, UserRole.USER);

        assertThatThrownBy(() -> service.assertTechnician(user))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Esta operação exige perfil TECHNICIAN.");
    }

    private Ticket buildTicket(Long requesterId) {
        return Ticket.builder()
                .title("Teste")
                .description("Descrição")
                .requester(AppUser.builder()
                        .id(requesterId)
                        .fullName("Requester")
                        .email("requester@empresa.com")
                        .passwordHash("{noop}senha")
                        .role(UserRole.USER)
                        .active(true)
                        .build())
                .status(TicketStatus.OPEN)
                .priority(TicketPriority.MEDIUM)
                .category(TicketCategory.SOFTWARE)
                .slaDueAt(LocalDateTime.now().plusHours(24))
                .build();
    }

    private AuthenticatedUser authenticatedUser(Long id, UserRole role) {
        return new AuthenticatedUser(id, "user@empresa.com", "Usuário", "{noop}senha", role, true);
    }
}
