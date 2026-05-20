package com.floratrack.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para respuesta del AI - retorna respuesta del asistente
 * Origen: OpenAI (si configurado) o fallback local (keywords)
 * Garantía: NUNCA null, siempre retorna una respuesta
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIResponseDTO {

    // Respuesta del asistente de IA (OpenAI o fallback local)
    private String answer;

}
