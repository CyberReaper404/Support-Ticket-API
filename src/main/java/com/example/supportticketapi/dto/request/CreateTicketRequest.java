package com.example.supportticketapi.dto.request;

import com.example.supportticketapi.enums.TicketCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para abertura de um novo chamado")
public record CreateTicketRequest(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        String title,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String description,

        @NotBlank(message = "O nome do solicitante é obrigatório")
        @Size(max = 120, message = "O nome do solicitante deve ter no máximo 120 caracteres")
        String requesterName,

        @NotBlank(message = "O e-mail do solicitante é obrigatório")
        @Email(message = "O e-mail do solicitante deve ser válido")
        @Size(max = 160, message = "O e-mail do solicitante deve ter no máximo 160 caracteres")
        String requesterEmail,

        @NotNull(message = "A categoria é obrigatória")
        TicketCategory category,

        @Size(max = 120, message = "O responsável deve ter no máximo 120 caracteres")
        String assignee
) {
}
