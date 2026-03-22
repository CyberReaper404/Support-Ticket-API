package com.example.supportticketapi.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.supportticketapi.dto.request.RegisterUserRequest;
import com.example.supportticketapi.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class AuthIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldLoginWithSeededUserAndReturnJwt() throws Exception {
        String token = loginAsUser();
        assertThat(token).isNotBlank();
    }

    @Test
    void shouldRegisterUserAndAccessMeEndpoint() throws Exception {
        var request = new RegisterUserRequest(
                "Maria Teste",
                "maria.teste@empresa.com",
                "Senha@123",
                UserRole.USER
        );

        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("maria.teste@empresa.com"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = objectMapper.readTree(response).get("token").asText();
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("maria.teste@empresa.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void shouldRejectInvalidCredentialsWithStandardizedError() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "user@support.local",
                                  "password": "senha-errada"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Credenciais inválidas."));
    }

    @Test
    void shouldRejectDuplicateRegistrationWithConflict() throws Exception {
        var request = new RegisterUserRequest(
                "Maria Duplicada",
                "maria.duplicada@empresa.com",
                "Senha@123",
                UserRole.USER
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Já existe um usuário cadastrado com este e-mail."));
    }

    @Test
    void shouldRequireAuthenticationForMeEndpoint() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Autenticação obrigatória para acessar este recurso."));
    }

    @Test
    void shouldAllowAdminToRegisterAnotherTechnician() throws Exception {
        String adminToken = loginAsAdmin();

        var request = new RegisterUserRequest(
                "Tecnico Novo",
                "tecnico.novo@empresa.com",
                "Senha@123",
                UserRole.USER
        );

        mockMvc.perform(post("/api/auth/register-technician")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("tecnico.novo@empresa.com"))
                .andExpect(jsonPath("$.user.role").value("TECHNICIAN"));
    }

    @Test
    void shouldPreventRegularUserFromRegisteringTechnician() throws Exception {
        String userToken = loginAsUser();

        var request = new RegisterUserRequest(
                "Tecnico Bloqueado",
                "tecnico.bloqueado@empresa.com",
                "Senha@123",
                UserRole.TECHNICIAN
        );

        mockMvc.perform(post("/api/auth/register-technician")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Acesso negado para este recurso."));
    }

    @Test
    void shouldPreventTechnicianFromRegisteringAnotherTechnicianDirectly() throws Exception {
        String technicianToken = loginAsTechnician();

        var request = new RegisterUserRequest(
                "Tecnico Sem Permissao",
                "tecnico.sem.permissao@empresa.com",
                "Senha@123",
                UserRole.TECHNICIAN
        );

        mockMvc.perform(post("/api/auth/register-technician")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + technicianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Acesso negado para este recurso."));
    }
}
