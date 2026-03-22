package com.example.supportticketapi.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.supportticketapi.dto.request.CreateTicketRequest;
import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.enums.TicketCategory;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.repository.AppUserRepository;
import com.example.supportticketapi.repository.TicketRepository;
import com.example.supportticketapi.security.AuthenticatedUser;
import com.example.supportticketapi.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
        "spring.datasource.url=${MYSQL_TEST_URL}",
        "spring.datasource.username=${MYSQL_TEST_USERNAME}",
        "spring.datasource.password=${MYSQL_TEST_PASSWORD}",
        "app.demo.seed-enabled=false"
})
@ActiveProfiles("mysql")
@EnabledIfEnvironmentVariable(named = "MYSQL_IT_ENABLED", matches = "true")
class MySqlIntegrationTest {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @BeforeEach
    void cleanUp() {
        ticketRepository.deleteAll();
        appUserRepository.deleteAll();
    }

    @Test
    void shouldPersistTicketAgainstRealMysql() {
        AppUser requester = appUserRepository.save(AppUser.builder()
                .fullName("Mysql User")
                .email("mysql.user@empresa.com")
                .passwordHash("{noop}senha")
                .role(UserRole.USER)
                .active(true)
                .build());

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
                requester.getId(),
                requester.getEmail(),
                requester.getFullName(),
                requester.getPasswordHash(),
                requester.getRole(),
                true
        );

        ticketService.createTicket(new CreateTicketRequest(
                "Teste real MySQL",
                "Validando fluxo real com MySQL",
                requester.getFullName(),
                requester.getEmail(),
                TicketCategory.SOFTWARE,
                null
        ), authenticatedUser);

        Ticket ticket = ticketRepository.findAll().getFirst();
        assertThat(ticket.getReferenceCode()).startsWith("TCK-");
        assertThat(ticket.getRequester().getEmail()).isEqualTo("mysql.user@empresa.com");
    }
}
