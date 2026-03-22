package com.example.supportticketapi.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.supportticketapi.config.JwtProperties;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.security.AuthenticatedUser;
import com.example.supportticketapi.security.JwtService;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(new JwtProperties(
            "support-ticket-api-chave-super-segura-com-tamanho-adequado-para-testes",
            60
    ));

    @Test
    void shouldGenerateTokenAndExtractUsername() {
        AuthenticatedUser user = new AuthenticatedUser(
                1L,
                "jwt.user@empresa.com",
                "Jwt User",
                "{noop}senha",
                UserRole.USER,
                true
        );

        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("jwt.user@empresa.com");
    }

    @Test
    void shouldValidateTokenForSameUser() {
        AuthenticatedUser user = new AuthenticatedUser(
                1L,
                "jwt.tech@empresa.com",
                "Jwt Tech",
                "{noop}senha",
                UserRole.TECHNICIAN,
                true
        );

        String token = jwtService.generateToken(user);

        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }
}
