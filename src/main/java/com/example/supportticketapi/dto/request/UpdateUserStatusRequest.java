package com.example.supportticketapi.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "O status de ativação é obrigatório")
        Boolean active
) {
}
