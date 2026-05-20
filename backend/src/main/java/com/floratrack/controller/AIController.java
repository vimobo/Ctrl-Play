package com.floratrack.controller;

import com.floratrack.dto.AIRequestDTO;
import com.floratrack.dto.AIResponseDTO;
import com.floratrack.service.AIPlantAssistantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller para asistente de IA
 * Recibe preguntas → OpenAI o fallback local → Retorna respuesta
 * POST /api/ai/ask + {"question": "..."} → {"answer": "..."}
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:4200")
public class AIController {

    private final AIPlantAssistantService aiService;

    public AIController(AIPlantAssistantService aiService) {
        this.aiService = aiService;
    }

    // POST /api/ai/ask - Hacer pregunta al AI
    // @Valid valida que question no sea null/vacío → error 400 si falla
    // Service retorna respuesta (OpenAI si configurado, fallback local si no)
    @PostMapping("/ask")
    public ResponseEntity<AIResponseDTO> ask(@Valid @RequestBody AIRequestDTO request) {
        String answer = aiService.askQuestion(request.getQuestion());
        return ResponseEntity.ok(new AIResponseDTO(answer));
    }

}
