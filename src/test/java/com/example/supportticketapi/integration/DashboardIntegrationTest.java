package com.example.supportticketapi.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.supportticketapi.enums.TicketCategory;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class DashboardIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldReturnDashboardMetricsForTechnician() throws Exception {
        String userToken = loginAsUser();
        String techToken = loginAsTechnician();

        String payload = """
                {
                  "title": "VPN fora do ar",
                  "description": "Sem conexão remota.",
                  "requesterName": "Usuário Demo",
                  "requesterEmail": "user@support.local",
                  "category": "%s",
                  "assignee": null
                }
                """.formatted(TicketCategory.NETWORK.name());

        String response = mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long ticketId = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(patch("/api/tickets/{id}/status", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "IN_PROGRESS",
                                  "note": "Analise iniciada"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/tickets/{id}/status", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "RESOLVED",
                                  "note": "Falha corrigida"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/dashboard/metrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + techToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTickets").value(1))
                .andExpect(jsonPath("$.resolvedTickets").value(1))
                .andExpect(jsonPath("$.generatedAt").isNotEmpty());
    }

    @Test
    void shouldDenyDashboardForRegularUser() throws Exception {
        String userToken = loginAsUser();

        mockMvc.perform(get("/api/dashboard/metrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Acesso negado para este recurso."));
    }

    @Test
    void shouldRequireAuthenticationForDashboard() throws Exception {
        mockMvc.perform(get("/api/dashboard/metrics"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Autenticação obrigatória para acessar este recurso."));
    }

    @Test
    void shouldAllowDashboardForAdmin() throws Exception {
        String adminToken = loginAsAdmin();

        mockMvc.perform(get("/api/dashboard/metrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generatedAt").isNotEmpty());
    }
}
