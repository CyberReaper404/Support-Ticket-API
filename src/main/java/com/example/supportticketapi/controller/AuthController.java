package com.example.supportticketapi.controller;

import com.example.supportticketapi.dto.request.AuthLoginRequest;
import com.example.supportticketapi.dto.request.RegisterUserRequest;
import com.example.supportticketapi.dto.response.AuthResponse;
import com.example.supportticketapi.dto.response.UserSummaryResponse;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.security.AuthenticatedUser;
import com.example.supportticketapi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Autenticação e cadastro de usuários")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário")
    public AuthResponse login(@Valid @RequestBody AuthLoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar usuário comum")
    public AuthResponse registerUser(@Valid @RequestBody RegisterUserRequest request) {
        return authService.register(request, UserRole.USER);
    }

    @PostMapping("/register-technician")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('user:manage')")
    @Operation(summary = "Cadastrar técnico")
    public AuthResponse registerTechnician(@Valid @RequestBody RegisterUserRequest request) {
        return authService.register(request, UserRole.TECHNICIAN);
    }

    @GetMapping("/me")
    @Operation(summary = "Obter usuário autenticado")
    public UserSummaryResponse me(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return new UserSummaryResponse(
                currentUser.getId(),
                currentUser.getFullName(),
                currentUser.getEmail(),
                currentUser.getRole()
        );
    }
}
