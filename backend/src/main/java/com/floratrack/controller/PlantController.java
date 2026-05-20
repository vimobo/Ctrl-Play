package com.floratrack.controller;

import com.floratrack.dto.PlantDTO;
import com.floratrack.service.PlantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER REST PARA GESTIÓN DE PLANTAS
 *
 * Este controlador maneja TODAS las peticiones HTTP relacionadas con plantas.
 * Es la CAPA DE PRESENTACIÓN que expone la API REST.
 *
 * @RestController: Combina @Controller + @ResponseBody
 *   - Todas las respuestas se serializan automáticamente a JSON
 *   - Spring convierte objeto Java → JSON automáticamente
 *
 * @RequestMapping("/api/plants"): Define la ruta base para todos los endpoints
 *   - GET /api/plants → getAllPlants()
 *   - POST /api/plants → createPlant()
 *   - GET /api/plants/1 → getPlantById()
 *   - etc.
 *
 * @CrossOrigin(origins = "http://localhost:4200"): CORS
 *   - Permite que Angular en puerto 4200 llame a Spring Boot en 8080
 *   - Sin esto: Error CORS en navegador
 *   - El navegador hace preflight OPTIONS antes de POST/PUT/DELETE
 */
@RestController
@RequestMapping("/api/plants")
@CrossOrigin(origins = "http://localhost:4200")
public class PlantController {

    /**
     * INYECCIÓN DE DEPENDENCIAS - Constructor Injection
     *
     * private final: Inmutable, no puede cambiar después de constructor
     *
     * Spring automáticamente:
     * 1. Busca una clase anotada con @Service que implemente PlantService
     * 2. Crea una instancia (singleton por defecto)
     * 3. La inyecta aquí cuando crea PlantController
     *
     * Ventajas vs Field Injection (@Autowired sobre campo):
     * - Clearer dependencies
     * - Testeable (podemos pasar mock en tests)
     * - Immutability (final)
     */
    private final PlantService plantService;

    /**
     * Constructor con inyección de dependencias
     *
     * Spring lo detecta automáticamente y lo usa para inyectar PlantService
     */
    public PlantController(PlantService plantService) {
        this.plantService = plantService;
    }

    /**
     * GET /api/plants
     *
     * Obtiene TODAS las plantas de la base de datos
     *
     * Flujo:
     * 1. Cliente Angular: GET http://localhost:8080/api/plants
     * 2. Spring detecta @GetMapping (sin path = raíz del @RequestMapping)
     * 3. Ejecuta este método
     * 4. Llama a plantService.getAllPlants()
     * 5. Service ejecuta SQL: SELECT * FROM plants
     * 6. Retorna List<Plant> con 6 plantas
     * 7. Mapper convierte Entity → DTO
     * 8. ResponseEntity.ok() serializa a JSON con status 200
     * 9. Cliente recibe: [{ id: 1, name: "Monstera", ... }, ...]
     *
     * ResponseEntity<List<PlantDTO>>:
     * - Genérico: List de PlantDTO
     * - ResponseEntity: Permite controlar HTTP status y headers
     * - .ok(): Status 200 OK
     */
    @GetMapping
    public ResponseEntity<List<PlantDTO>> getAllPlants() {
        // Delegar lógica a service (separación de responsabilidades)
        return ResponseEntity.ok(plantService.getAllPlants());
    }

    // IMPORTANTE: endpoints específicos ANTES que genéricos
    // /search y /filter deben venir ANTES de /{id}

    /**
     * GET /api/plants/filter - Filtrar plantas por nombre y/o categoría
     *
     * Parámetros opcionales (query parameters):
     * - name: busca en nombre (case-insensitive)
     * - category: busca en categoría (case-insensitive)
     *
     * Relación 1:N:
     * Cada planta retornada incluye sus CareTips (3 consejos)
     *
     * Ejemplos:
     * - GET /api/plants/filter?name=monstera
     * - GET /api/plants/filter?category=trepadora
     * - GET /api/plants/filter?name=monstera&category=trepadora
     */
    @GetMapping("/filter")
    public ResponseEntity<List<PlantDTO>> filterPlants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(plantService.filterPlantsByNameAndCategory(name, category));
    }

    /**
     * GET /api/plants/search?name=monstera
     *
     * Busca plantas por nombre (búsqueda LIKE case-insensitive)
     *
     * @RequestParam String name: Parámetro query string
     * - /api/plants/search?name=monstera → name = "monstera"
     * - /api/plants/search?name=pothos → name = "pothos"
     *
     * Flujo:
     * 1. GET /api/plants/search?name=monstera
     * 2. Spring extrae parámetro: name = "monstera"
     * 3. plantService.searchPlants("monstera")
     * 4. Repository custom query: findByNameContainingIgnoreCase(name)
     * 5. SQL: SELECT * FROM plants WHERE LOWER(name) LIKE LOWER('%monstera%')
     * 6. Retorna lista de plantas que contienen "monstera" en el nombre
     * 7. Mapper Entity → DTO
     * 8. Responde con 200 OK + lista
     *
     * Nota: Si no hay resultados, retorna lista vacía (no error)
     */
    @GetMapping("/search")
    public ResponseEntity<List<PlantDTO>> searchPlants(@RequestParam String name) {
        return ResponseEntity.ok(plantService.searchPlants(name));
    }

    /**
     * GET /api/plants/{id}
     *
     * Obtiene UNA planta específica por su ID
     * Incluye sus CareTips (consejos de cuidado) asociados
     *
     * @PathVariable Long id:
     * - Extrae el valor de {id} de la URL
     * - /api/plants/1 → id = 1L
     * - /api/plants/5 → id = 5L
     *
     * Flujo:
     * 1. GET /api/plants/1
     * 2. id = 1 (extraído de URL)
     * 3. plantService.getPlantById(1)
     * 4. Service busca en BD: SELECT * FROM plants WHERE id = 1
     * 5. Lazy loading: SELECT * FROM care_tips WHERE plant_id = 1
     * 6. Mapper Entity → DTO con lista de CareTips
     * 7. Responde con PlantDTO completo
     *
     * Si no existe → GlobalExceptionHandler captura RuntimeException
     *              → Responde 404 Not Found
     */
    @GetMapping("/{id:\\d+}")  // Regex: solo acepta dígitos, no "filter" ni "search"
    public ResponseEntity<PlantDTO> getPlantById(@PathVariable Long id) {
        return ResponseEntity.ok(plantService.getPlantById(id));
    }

    /**
     * POST /api/plants
     *
     * Crea una NUEVA planta en la base de datos
     *
     * @Valid: Valida el DTO automáticamente
     * - Verifica @NotBlank, @Size, etc.
     * - Si falla → GlobalExceptionHandler → 400 Bad Request
     * - Si OK → Procede
     *
     * @RequestBody: Deserializa el JSON del request al DTO
     * Ejemplo request Angular:
     * {
     *   "name": "Nueva Planta",
     *   "scientificName": "Botanica species",
     *   "description": "Una planta bonita",
     *   ...
     * }
     *
     * Flujo:
     * 1. POST /api/plants + JSON body
     * 2. Spring deserializa JSON → PlantDTO
     * 3. @Valid verifica validaciones
     * 4. plantService.createPlant(plantDTO)
     * 5. Service: Mapper DTO → Entity
     * 6. plantRepository.save(plant)
     * 7. SQL: INSERT INTO plants VALUES (...)
     * 8. H2 genera id automático (Auto-increment)
     * 9. Mapper Entity → DTO
     * 10. ResponseEntity.status(201).body(createdPlant)
     * 11. Cliente recibe: { id: 7, name: "Nueva Planta", ... } + status 201
     *
     * HttpStatus.CREATED (201):
     * - Indicar al cliente que el recurso fue creado exitosamente
     * - Location header a veces incluye URL del nuevo recurso
     */
    @PostMapping
    public ResponseEntity<PlantDTO> createPlant(@Valid @RequestBody PlantDTO plantDTO) {
        PlantDTO createdPlant = plantService.createPlant(plantDTO);
        // Status 201 Created (no 200 OK) porque creamos algo nuevo
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPlant);
    }

    /**
     * PUT /api/plants/{id}
     *
     * Actualiza una planta existente
     *
     * @PathVariable Long id: ID de planta a actualizar
     * @Valid @RequestBody PlantDTO: Nuevos datos
     *
     * Flujo:
     * 1. PUT /api/plants/1 + JSON con nuevos datos
     * 2. id = 1, plantDTO = nuevos datos
     * 3. plantService.updatePlant(1, plantDTO)
     * 4. Service busca planta: SELECT * FROM plants WHERE id = 1
     * 5. Si no existe → RuntimeException → 404
     * 6. Si existe → Actualiza campos: plant.setName(...), etc.
     * 7. plantRepository.save(plant)
     * 8. SQL: UPDATE plants SET ... WHERE id = 1
     * 9. H2 actualiza registr en memoria
     * 10. Mapper Entity → DTO
     * 11. Responde con 200 OK + PlantDTO actualizado
     *
     * Diferencia PUT vs PATCH:
     * - PUT: Reemplaza todo el recurso (IDEMPOTENTE)
     * - PATCH: Actualiza parcialmente
     * Aquí usamos PUT (cliente envía datos completos)
     */
    @PutMapping("/{id:\\d+}")  // Regex: solo acepta dígitos
    public ResponseEntity<PlantDTO> updatePlant(@PathVariable Long id, @Valid @RequestBody PlantDTO plantDTO) {
        return ResponseEntity.ok(plantService.updatePlant(id, plantDTO));
    }

    /**
     * DELETE /api/plants/{id}
     *
     * Elimina una planta y TODOS sus CareTips asociados (Cascade Delete)
     *
     * @PathVariable Long id: ID de planta a eliminar
     *
     * Flujo:
     * 1. DELETE /api/plants/1
     * 2. id = 1
     * 3. plantService.deletePlant(1)
     * 4. Service verifica existencia: SELECT * FROM plants WHERE id = 1
     * 5. Si no existe → RuntimeException → 404
     * 6. plantRepository.deleteById(1)
     * 7. Cascade delete (definido en Entity):
     *    - DELETE FROM care_tips WHERE plant_id = 1
     *    - DELETE FROM plants WHERE id = 1
     * 8. ResponseEntity.noContent().build()
     * 9. Responde con 204 No Content (sin body)
     *
     * 204 No Content:
     * - Request fue exitoso pero no hay contenido para retornar
     * - Apropiado para DELETE/eliminaciones
     */
    @DeleteMapping("/{id:\\d+}")  // Regex: solo acepta dígitos
    public ResponseEntity<Void> deletePlant(@PathVariable Long id) {
        plantService.deletePlant(id);
        // 204 No Content (eliminar no retorna datos)
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/plants/{id}/caretips
     *
     * Obtiene los CareTips (consejos de cuidado) de una planta específica
     *
     * @PathVariable Long id: ID de la planta
     *
     * Flujo:
     * 1. GET /api/plants/1/caretips
     * 2. id = 1
     * 3. plantService.getPlantById(1)
     * 4. Service: SELECT * FROM plants WHERE id = 1
     * 5. Lazy loading: SELECT * FROM care_tips WHERE plant_id = 1
     * 6. Mapper incluye lista de CareTips en PlantDTO
     * 7. Retorna plant.getCareTips()
     * 8. Responde con lista de 3 CareTips
     *
     * Nota: ResponseEntity<?> porque retorna List, no PlantDTO
     *       Más específico sería ResponseEntity<List<CareTipDTO>>
     */
    @GetMapping("/{id:\\d+}/caretips")  // Regex: solo acepta dígitos para id
    public ResponseEntity<?> getPlantCareTips(@PathVariable Long id) {
        // Obtener planta (incluye lazy loading de CareTips)
        PlantDTO plant = plantService.getPlantById(id);
        // Retornar solo la lista de consejos
        return ResponseEntity.ok(plant.getCareTips());
    }

}
