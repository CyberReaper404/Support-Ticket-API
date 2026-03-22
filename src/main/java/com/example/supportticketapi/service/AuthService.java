package com.example.supportticketapi.service;

import com.example.supportticketapi.dto.request.AuthLoginRequest;
import com.example.supportticketapi.dto.request.RegisterUserRequest;
import com.example.supportticketapi.dto.response.AuthResponse;
import com.example.supportticketapi.dto.response.UserSummaryResponse;
import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.exception.ResourceConflictException;
import com.example.supportticketapi.mapper.TicketMapper;
import com.example.supportticketapi.repository.AppUserRepository;
import com.example.supportticketapi.security.AuthenticatedUser;
import com.example.supportticketapi.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TicketMapper ticketMapper;

    @Transactional
    public AuthResponse register(RegisterUserRequest request, UserRole enforcedRole) {
        if (appUserRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResourceConflictException("Já existe um usuário cadastrado com este e-mail.");
        }

        AppUser user = appUserRepository.save(AppUser.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(enforcedRole)
                .active(true)
                .build());

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPasswordHash(),
                user.getRole(),
                user.isActive()
        );

        return new AuthResponse(
                jwtService.generateToken(authenticatedUser),
                "Bearer",
                ticketMapper.toUserSummary(user)
        );
    }

    public AuthResponse login(AuthLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );

        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        appUserRepository.findById(user.getId()).ifPresent(appUser -> {
            appUser.setLastLoginAt(java.time.LocalDateTime.now());
            appUserRepository.save(appUser);
        });
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                new UserSummaryResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole())
        );
    }
}
