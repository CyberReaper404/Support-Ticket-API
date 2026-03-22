package com.example.supportticketapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para atribuição de responsável ao chamado")
public record AssignResponsibleRequest(
        @NotBlank(message = "O responsável é obrigatório")
        @Size(max = 120, message = "O responsável deve ter no máximo 120 caracteres")
        String assignee,

        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String note
) {
}
