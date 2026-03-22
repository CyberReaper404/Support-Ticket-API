package com.example.supportticketapi.dto.request;

import com.example.supportticketapi.enums.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para atualização de status do chamado")
public record UpdateTicketStatusRequest(
        @NotNull(message = "O status é obrigatório")
        TicketStatus status,

        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String note
) {
}
