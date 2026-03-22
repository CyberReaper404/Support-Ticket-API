package com.example.supportticketapi.integration;

import com.example.supportticketapi.dto.request.AuthLoginRequest;
import com.example.supportticketapi.repository.AppUserRepository;
import com.example.supportticketapi.repository.TicketAttachmentRepository;
import com.example.supportticketapi.repository.TicketHistoryRepository;
import com.example.supportticketapi.repository.TicketRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
public abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected TicketRepository ticketRepository;

    @Autowired
    protected TicketHistoryRepository ticketHistoryRepository;

    @Autowired
    protected TicketAttachmentRepository ticketAttachmentRepository;

    @Autowired
    protected AppUserRepository appUserRepository;

    @BeforeEach
    void clearDomainData() {
        ticketAttachmentRepository.deleteAll();
        ticketHistoryRepository.deleteAll();
        ticketRepository.deleteAll();
    }

    protected String loginAsUser() throws Exception {
        return login("user@support.local", "User@123");
    }

    protected String loginAsTechnician() throws Exception {
        return login("tech@support.local", "Tech@123");
    }

    protected String loginAsAdmin() throws Exception {
        return login("admin@support.local", "Admin@123");
    }

    protected String bearer(String token) {
        return HttpHeaders.AUTHORIZATION + ": Bearer " + token;
    }

    protected String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthLoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        return jsonNode.get("token").asText();
    }
}
