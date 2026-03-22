package com.example.supportticketapi.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.supportticketapi.dto.request.AuthLoginRequest;
import com.example.supportticketapi.dto.request.RegisterUserRequest;
import com.example.supportticketapi.dto.response.AuthResponse;
import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.exception.ResourceConflictException;
import com.example.supportticketapi.mapper.TicketMapper;
import com.example.supportticketapi.repository.AppUserRepository;
import com.example.supportticketapi.security.AuthenticatedUser;
import com.example.supportticketapi.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private TicketMapper ticketMapper;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(appUserRepository, passwordEncoder, authenticationManager, jwtService, ticketMapper);
    }

    @Test
    void shouldRejectDuplicateEmailOnRegister() {
        RegisterUserRequest request = new RegisterUserRequest("Maria", "maria@empresa.com", "Senha@123", UserRole.USER);
        when(appUserRepository.existsByEmailIgnoreCase("maria@empresa.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request, UserRole.USER))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessageContaining("Já existe um usuário");
    }

    @Test
    void shouldEncodePasswordWhenRegistering() {
        RegisterUserRequest request = new RegisterUserRequest("Maria", "maria@empresa.com", "Senha@123", UserRole.USER);
        when(appUserRepository.existsByEmailIgnoreCase("maria@empresa.com")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("{bcrypt}hash");
        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any())).thenReturn("token");

        authService.register(request, UserRole.USER);

        verify(passwordEncoder).encode("Senha@123");
        verify(appUserRepository).save(any(AppUser.class));
    }

    @Test
    void shouldForceCommonUserRoleDuringRegister() {
        RegisterUserRequest request = new RegisterUserRequest("Maria", "maria.role@empresa.com", "Senha@123", UserRole.TECHNICIAN);
        when(appUserRepository.existsByEmailIgnoreCase("maria.role@empresa.com")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("{bcrypt}hash");
        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });
        when(jwtService.generateToken(any())).thenReturn("token");

        authService.register(request, UserRole.USER);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(captor.capture());
        org.assertj.core.api.Assertions.assertThat(captor.getValue().getRole()).isEqualTo(UserRole.USER);
    }

    @Test
    void shouldAuthenticateAndReturnTokenOnLogin() {
        AuthenticatedUser principal = new AuthenticatedUser(
                1L,
                "tech@empresa.com",
                "Tecnico",
                "{bcrypt}hash",
                UserRole.TECHNICIAN,
                true
        );
        var authentication = new UsernamePasswordAuthenticationToken(principal, principal.getPassword(), principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtService.generateToken(principal)).thenReturn("jwt-token");

        AuthResponse response = authService.login(new AuthLoginRequest("tech@empresa.com", "Senha@123"));

        org.assertj.core.api.Assertions.assertThat(response.token()).isEqualTo("jwt-token");
        org.assertj.core.api.Assertions.assertThat(response.user().email()).isEqualTo("tech@empresa.com");
        org.assertj.core.api.Assertions.assertThat(response.user().role()).isEqualTo(UserRole.TECHNICIAN);
    }
}
