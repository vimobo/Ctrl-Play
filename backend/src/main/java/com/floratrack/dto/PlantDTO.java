package com.floratrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para plantas - separación entre Entity (BD) y API response
 * @Data: genera getters, setters, equals(), hashCode(), toString()
 * @Valid en Controller activa validaciones (@NotBlank, @Size)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlantDTO {

    // ID generado por BD (IDENTITY), null al crear, asignado al guardar
    private Long id;

    // @NotBlank: no null/vacío, @Size(min=3): mínimo 3 caracteres
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres")
    private String name;

    // Nombre científico obligatorio
    @NotBlank(message = "El nombre científico es obligatorio")
    private String scientificName;

    // Campos opcionales (null permitido)
    private CategoryDTO category;
    private String lightRequirement;
    private String wateringFrequency;
    private String humidityRequirement;

    // Descripción obligatoria
    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    // Campos opcionales adicionales
    private String toxicityLevel;
    private String imageUrl;

    // Relación 1:N - Lista de consejos de esta planta (3 por defecto)
    private List<CareTipDTO> careTips;

}
