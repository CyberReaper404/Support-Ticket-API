package com.example.supportticketapi.service;

import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.seed-enabled:true}")
    private boolean seedEnabled;

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }

        createIfMissing("user@support.local", "Usuário Demo", "User@123", UserRole.USER);
        createIfMissing("tech@support.local", "Técnico Demo", "Tech@123", UserRole.TECHNICIAN);
        createIfMissing("admin@support.local", "Administrador Demo", "Admin@123", UserRole.ADMIN);
    }

    private void createIfMissing(String email, String fullName, String password, UserRole role) {
        if (appUserRepository.existsByEmailIgnoreCase(email)) {
            return;
        }

        appUserRepository.save(AppUser.builder()
                .email(email)
                .fullName(fullName)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .active(true)
                .build());
    }
}
