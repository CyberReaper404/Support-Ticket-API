package com.example.supportticketapi.dto.response;

import com.example.supportticketapi.enums.Permission;
import com.example.supportticketapi.enums.UserRole;
import java.time.LocalDateTime;
import java.util.List;

public record UserManagementResponse(
        Long id,
        String fullName,
        String email,
        UserRole role,
        boolean active,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<Permission> permissions
) {
}
