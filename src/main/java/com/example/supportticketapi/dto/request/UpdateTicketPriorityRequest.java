package com.example.supportticketapi.dto.request;

import com.example.supportticketapi.enums.TicketPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para atualização de prioridade do chamado")
public record UpdateTicketPriorityRequest(
        @NotNull(message = "A prioridade é obrigatória")
        TicketPriority priority,

        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String note
) {
}
