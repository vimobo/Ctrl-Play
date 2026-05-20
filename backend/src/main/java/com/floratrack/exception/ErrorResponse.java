package com.floratrack.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO para respuestas de error - estructura consistente de errores en API
 * Contiene: timestamp, HTTP status, mensaje, path, detalles de validación
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    // Cuándo ocurrió el error
    private LocalDateTime timestamp;

    // HTTP status code (400, 404, 500, etc.)
    private int status;

    // Mensaje descriptivo del error
    private String message;

    // Path del request que falló (/api/plants, /api/caretips, etc.)
    private String path;

    // Detalles de validación: campo → mensaje de error
    // Ej: {"name": "El nombre es obligatorio", "description": "La descripción..."}
    private Map<String, String> errors;

}
