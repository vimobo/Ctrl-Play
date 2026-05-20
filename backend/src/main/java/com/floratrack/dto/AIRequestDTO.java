package com.floratrack.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para solicitud al AI - recibe pregunta del cliente
 * @Valid valida @NotBlank en Controller → error 400 si vacío
 * Flujo: POST /api/ai/ask {question: "..."} → AIController → AIPlantAssistantService
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIRequestDTO {

    // Pregunta obligatoria - no puede ser null o vacío
    @NotBlank(message = "La pregunta es obligatoria")
    private String question;

}
