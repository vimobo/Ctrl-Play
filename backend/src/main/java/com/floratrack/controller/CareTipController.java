package com.floratrack.controller;

import com.floratrack.dto.CareTipDTO;
import com.floratrack.service.CareTipService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller para consejos de cuidado
 * Rutas: GET/POST/PUT/DELETE /api/caretips
 * CORS habilitado para Angular en puerto 4200
 */
@RestController
@RequestMapping("/api/caretips")
@CrossOrigin(origins = "http://localhost:4200")
public class CareTipController {

    private final CareTipService careTipService;

    public CareTipController(CareTipService careTipService) {
        this.careTipService = careTipService;
    }

    // GET /api/caretips - Obtener todos los consejos
    @GetMapping
    public ResponseEntity<List<CareTipDTO>> getAllCareTips() {
        return ResponseEntity.ok(careTipService.getAllCareTips());
    }

    // GET /api/caretips/{id} - Obtener un consejo por ID
    @GetMapping("/{id}")
    public ResponseEntity<CareTipDTO> getCareTipById(@PathVariable Long id) {
        return ResponseEntity.ok(careTipService.getCareTipById(id));
    }

    // POST /api/caretips - Crear nuevo consejo
    // @Valid valida @NotBlank en DTO → error 400 si falla
    @PostMapping
    public ResponseEntity<CareTipDTO> createCareTip(@Valid @RequestBody CareTipDTO careTipDTO) {
        CareTipDTO createdCareTip = careTipService.createCareTip(careTipDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCareTip);
    }

    // PUT /api/caretips/{id} - Actualizar consejo existente
    @PutMapping("/{id}")
    public ResponseEntity<CareTipDTO> updateCareTip(@PathVariable Long id, @Valid @RequestBody CareTipDTO careTipDTO) {
        return ResponseEntity.ok(careTipService.updateCareTip(id, careTipDTO));
    }

    // DELETE /api/caretips/{id} - Eliminar consejo
    // Retorna 204 No Content (sin body)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCareTip(@PathVariable Long id) {
        careTipService.deleteCareTip(id);
        return ResponseEntity.noContent().build();
    }

}
