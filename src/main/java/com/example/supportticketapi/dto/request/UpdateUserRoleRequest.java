package com.example.supportticketapi.dto.request;

import com.example.supportticketapi.enums.UserRole;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "O papel do usuário é obrigatório")
        UserRole role
) {
}
