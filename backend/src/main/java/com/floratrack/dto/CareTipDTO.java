package com.floratrack.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para consejos de cuidado - representa un consejo en la API
 * Incluye plantId (Long) en lugar de objeto Plant completo para evitar datos redundantes
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CareTipDTO {

    // ID del consejo, null al crear, asignado al guardar
    private Long id;

    // Título obligatorio del consejo (ej: "Riego", "Luz", "Limpieza")
    @NotBlank(message = "El título es obligatorio")
    private String title;

    // Descripción obligatoria del consejo
    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    // Estación opcional (ej: "Primavera", "Invierno", "Todo el año")
    private String season;

    // FK a planta - refiere a qué planta pertenece este consejo
    private Long plantId;

}
