package com.example.supportticketapi.dto.request;

import com.example.supportticketapi.enums.HistoryVisibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para adicionar um comentário ao chamado")
public record AddTicketHistoryRequest(
        @NotBlank(message = "A mensagem do histórico é obrigatória")
        @Size(max = 2000, message = "A mensagem do histórico deve ter no máximo 2000 caracteres")
        String message,

        @NotNull(message = "A visibilidade do comentário é obrigatória")
        HistoryVisibility visibility
) {
}
