package com.example.supportticketapi.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.supportticketapi.enums.TicketCategory;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

class TicketFlowIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldCreateTicketWithDefaultStatusPriorityAndSla() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Falha de acesso ao ERP",
                                  "description": "Usuário não consegue entrar no módulo financeiro.",
                                  "requesterName": "Usuário Demo",
                                  "requesterEmail": "user@support.local",
                                  "category": "%s",
                                  "assignee": null
                                }
                                """.formatted(TicketCategory.ACCESS.name())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.category").value("ACCESS"))
                .andExpect(jsonPath("$.slaDueAt").isNotEmpty())
                .andExpect(jsonPath("$.histories[0].action").value("TICKET_CREATED"));
    }

    @Test
    void shouldRejectTechnicianCreatingTicketForUnknownRequester() throws Exception {
        String technicianToken = loginAsTechnician();

        mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Abertura em nome de terceiro",
                                  "description": "Tentativa de criar chamado para solicitante inexistente.",
                                  "requesterName": "Pessoa Inexistente",
                                  "requesterEmail": "inexistente@empresa.com",
                                  "category": "ACCESS",
                                  "assignee": null
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Solicitante com e-mail inexistente@empresa.com não encontrado."));
    }

    @Test
    void shouldAllowTechnicianToUpdateTicketAndSeeInternalHistory() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        mockMvc.perform(patch("/api/tickets/{id}/status", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "IN_PROGRESS",
                                  "note": "Analise iniciada"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/tickets/{id}/priority", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "priority": "HIGH",
                                  "note": "Impacto alto"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("HIGH"));

        mockMvc.perform(patch("/api/tickets/{id}/assignee", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assignee": "tech@support.local",
                                  "note": "Assumido pelo tecnico"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignee.email").value("tech@support.local"));

        mockMvc.perform(post("/api/tickets/{id}/history", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Comentário interno de análise",
                                  "visibility": "INTERNAL"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.histories[?(@.visibility=='INTERNAL')]").isNotEmpty());
    }

    @Test
    void shouldRestrictUserFromTechnicianOperationsAndHideInternalHistory() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        mockMvc.perform(post("/api/tickets/{id}/history", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Nota interna",
                                  "visibility": "INTERNAL"
                                }
                                """))
                .andExpect(status().isOk());

        String userToken = loginAsUser();
        mockMvc.perform(patch("/api/tickets/{id}/status", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "RESOLVED",
                                  "note": "Não permitido"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/tickets/{id}", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.histories[?(@.visibility=='INTERNAL')]").isEmpty());
    }

    @Test
    void shouldSupportPaginationFilteringAndOrdering() throws Exception {
        String userToken = loginAsUser();
        createTicket(userToken, "Notebook sem rede", TicketCategory.NETWORK);
        createTicket(userToken, "Outlook travando", TicketCategory.EMAIL);

        String technicianToken = loginAsTechnician();
        mockMvc.perform(get("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .param("category", "EMAIL")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "title")
                        .param("direction", "ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].category").value("EMAIL"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void shouldUploadAndDownloadAttachment() throws Exception {
        Long ticketId = createTicketAsUser();
        String token = loginAsUser();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "evidencia.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "arquivo de teste".getBytes(StandardCharsets.UTF_8)
        );

        String response = mockMvc.perform(multipart("/api/tickets/{id}/attachments", ticketId)
                        .file(file)
                        .param("visibility", "PUBLIC")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attachments.length()").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        JsonNode jsonNode = objectMapper.readTree(response);
        long attachmentId = jsonNode.get("attachments").get(0).get("id").asLong();

        mockMvc.perform(get("/api/tickets/{ticketId}/attachments/{attachmentId}", ticketId, attachmentId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("arquivo de teste"));
    }

    @Test
    void shouldReturnNotFoundWhenTicketDoesNotExist() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(get("/api/tickets/{id}", 999999L)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Chamado com ID 999999 não encontrado."));
    }

    @Test
    void shouldReturnValidationErrorWhenCreatingInvalidTicket() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "",
                                  "requesterName": "",
                                  "requesterEmail": "email-invalido",
                                  "category": null,
                                  "assignee": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Erro de validação nos dados enviados."))
                .andExpect(jsonPath("$.details[*]", hasItem(containsString("título"))))
                .andExpect(jsonPath("$.details[*]", hasItem(containsString("descrição"))))
                .andExpect(jsonPath("$.details[*]", hasItem(containsString("solicitante"))))
                .andExpect(jsonPath("$.details[*]", hasItem(containsString("e-mail"))));
    }

    @Test
    void shouldRejectInvalidStatusPayload() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        mockMvc.perform(patch("/api/tickets/{id}/status", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "INVALIDO",
                                  "note": "Teste"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Requisição inválida. Verifique o corpo enviado."));
    }

    @Test
    void shouldRejectUpdatingStatusToSameValue() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        mockMvc.perform(patch("/api/tickets/{id}/status", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "OPEN",
                                  "note": "Sem mudanca"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O chamado já está com o status informado."));
    }

    @Test
    void shouldRejectUpdatingPriorityToSameValue() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        mockMvc.perform(patch("/api/tickets/{id}/priority", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "priority": "MEDIUM",
                                  "note": "Sem mudanca"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O chamado já está com a prioridade informada."));
    }

    @Test
    void shouldRejectAssigningSameResponsible() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        mockMvc.perform(patch("/api/tickets/{id}/assignee", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assignee": "tech@support.local",
                                  "note": "Primeira atribuição"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/tickets/{id}/assignee", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assignee": "tech@support.local",
                                  "note": "Repeticao"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O chamado já está atribuído ao responsável informado."));
    }

    @Test
    void shouldRestrictRegularUserToOwnTicketsInListing() throws Exception {
        String tokenUsuarioBase = loginAsUser();
        createTicket(tokenUsuarioBase, "Chamado do usuário base", TicketCategory.SOFTWARE);

        String outroUsuarioToken = registerUserAndReturnToken("Outro Usuário", "outro.usuario@empresa.com");
        createTicket(outroUsuarioToken, "Chamado do outro usuário", TicketCategory.HARDWARE);

        mockMvc.perform(get("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenUsuarioBase))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].requester.email").value("user@support.local"));
    }

    @Test
    void shouldRejectInternalCommentFromRegularUser() throws Exception {
        Long ticketId = createTicketAsUser();
        String token = loginAsUser();

        mockMvc.perform(post("/api/tickets/{id}/history", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Comentário interno não permitido",
                                  "visibility": "INTERNAL"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Esta operação exige perfil TECHNICIAN."));
    }

    @Test
    void shouldRejectInternalAttachmentFromRegularUser() throws Exception {
        Long ticketId = createTicketAsUser();
        String token = loginAsUser();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "restrito.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "conteudo interno".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/tickets/{id}/attachments", ticketId)
                        .file(file)
                        .param("visibility", "INTERNAL")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Esta operação exige perfil TECHNICIAN."));
    }

    @Test
    void shouldPreventRegularUserFromDownloadingInternalAttachment() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();
        String userToken = loginAsUser();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "interno.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "arquivo interno".getBytes(StandardCharsets.UTF_8)
        );

        String response = mockMvc.perform(multipart("/api/tickets/{id}/attachments", ticketId)
                        .file(file)
                        .param("visibility", "INTERNAL")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        long attachmentId = objectMapper.readTree(response).get("attachments").get(0).get("id").asLong();

        mockMvc.perform(get("/api/tickets/{ticketId}/attachments/{attachmentId}", ticketId, attachmentId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Você não possui acesso a este anexo interno."));
    }

    @Test
    void shouldUpdateUpdatedAtWhenAddingPublicComment() throws Exception {
        Long ticketId = createTicketAsUser();
        String token = loginAsUser();
        LocalDateTime before = ticketRepository.findById(ticketId).orElseThrow().getUpdatedAt();

        Thread.sleep(20);

        mockMvc.perform(post("/api/tickets/{id}/history", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Atualização pública",
                                  "visibility": "PUBLIC"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.histories[?(@.message=='Atualização pública')]").isNotEmpty());

        LocalDateTime after = ticketRepository.findById(ticketId).orElseThrow().getUpdatedAt();
        assertThat(after).isAfter(before);
    }

    @Test
    void shouldFilterOnlyOverdueTicketsForTechnician() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        var ticket = ticketRepository.findById(ticketId).orElseThrow();
        ticket.setSlaDueAt(LocalDateTime.now().minusHours(2));
        ticketRepository.save(ticket);

        mockMvc.perform(get("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .param("overdue", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].overdue").value(true));
    }

    @Test
    void shouldRejectInvalidStatusTransition() throws Exception {
        Long ticketId = createTicketAsUser();
        String technicianToken = loginAsTechnician();

        mockMvc.perform(patch("/api/tickets/{id}/status", ticketId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "CLOSED",
                                  "note": "Fechando direto"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A transição de status de OPEN para CLOSED não é permitida."));
    }

    @Test
    void shouldExposeWorkflowTransitions() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(get("/api/tickets/workflow/transitions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.OPEN").isArray())
                .andExpect(jsonPath("$.OPEN[0]").isNotEmpty());
    }

    private Long createTicketAsUser() throws Exception {
        String token = loginAsUser();
        return createTicket(token, "Falha no portal interno", TicketCategory.SOFTWARE);
    }

    private Long createTicket(String token, String title, TicketCategory category) throws Exception {
        String response = mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "description": "Descrição detalhada para o chamado.",
                                  "requesterName": "Usuário Demo",
                                  "requesterEmail": "user@support.local",
                                  "category": "%s",
                                  "assignee": null
                                }
                                """.formatted(title, category.name())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        return objectMapper.readTree(response).get("id").asLong();
    }

    private String registerUserAndReturnToken(String fullName, String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "%s",
                                  "email": "%s",
                                  "password": "Senha@123",
                                  "role": "USER"
                                }
                                """.formatted(fullName, email)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        return objectMapper.readTree(response).get("token").asText();
    }
}
