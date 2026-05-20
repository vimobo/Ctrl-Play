package com.floratrack.service;

import com.floratrack.dto.PlantDTO;
import com.floratrack.entity.Plant;
import com.floratrack.entity.Category;
import com.floratrack.mapper.PlantMapper;
import com.floratrack.mapper.CategoryMapper;
import com.floratrack.repository.PlantRepository;
import com.floratrack.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * SERVICIO DE LÓGICA DE NEGOCIO PARA PLANTAS
 *
 * Esta clase contiene toda la lógica de negocio relacionada con plantas.
 * Es la CAPA DE SERVICIOS que:
 * - Realiza operaciones CRUD (Create, Read, Update, Delete)
 * - Valida datos
 * - Coordina entre Controller → Mapper → Repository → BD
 * - Maneja transacciones
 *
 * @Service: Spring detecta esto como componente de servicio
 *   - Crea un singleton (una sola instancia para toda la aplicación)
 *   - Lo registra en el contexto de Spring
 *   - Está disponible para inyección de dependencias
 *
 * @Transactional: Cada método es una TRANSACCIÓN ACID
 *   - Todos los cambios en la BD se ejecutan en una transacción
 *   - Si todo OK → COMMIT (guardar cambios)
 *   - Si hay excepción → ROLLBACK (deshacer cambios)
 *   - Garante integridad de datos
 */
@Service
@Transactional
public class PlantService {

    /**
     * INYECCIONES DE DEPENDENCIAS
     *
     * PlantRepository: Acceso a datos (tabla plants)
     * PlantMapper: Conversión Plant Entity ↔ PlantDTO
     * CategoryRepository: Acceso a datos (tabla categories)
     * CategoryMapper: Conversión Category Entity ↔ CategoryDTO
     */
    private final PlantRepository plantRepository;
    private final PlantMapper plantMapper;
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Constructor con inyección de dependencias
     */
    public PlantService(PlantRepository plantRepository, PlantMapper plantMapper,
                       CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.plantRepository = plantRepository;
        this.plantMapper = plantMapper;
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    /**
     * getAllPlants() - Obtiene TODAS las plantas
     *
     * Operación READ (sin modificación de datos)
     *
     * Flujo:
     * 1. plantRepository.findAll()
     *    - Ejecuta SQL: SELECT * FROM plants
     *    - Retorna List<Plant> con 6 registros (ENTITIES)
     *
     * 2. .stream()
     *    - Convierte List a Stream (pipeline funcional)
     *    - Permite operaciones funcionales: map(), filter(), collect()
     *
     * 3. .map(plantMapper::toDTO)
     *    - Para cada Plant (entity), llama plantMapper.toDTO(plant)
     *    - Transforma: Plant entity → PlantDTO
     *    - Resultado: Stream<PlantDTO>
     *
     * 4. .collect(Collectors.toList())
     *    - Termina el stream
     *    - Recolecta todos los elementos en una List
     *    - Resultado: List<PlantDTO> (no entities)
     *
     * @return List<PlantDTO> con 6 plantas (DATA TRANSFER OBJECTS, no entities)
     *
     * Por qué usar Stream API:
     * - Funcional y declarativo (qué queremos, no cómo hacerlo)
     * - Limpio y legible
     * - Puede ser paralelizable
     */
    public List<PlantDTO> getAllPlants() {
        return plantRepository.findAll().stream()
                .map(plantMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * getPlantById() - Obtiene UNA planta por ID
     *
     * Operación READ (sin modificación de datos)
     *
     * @param id: ID de la planta (ej: 1, 5, 10)
     *
     * Flujo:
     * 1. plantRepository.findById(id)
     *    - SQL: SELECT * FROM plants WHERE id = ?
     *    - Retorna Optional<Plant> (puede ser vacío si no existe)
     *    - Optional: Manejo seguro de null
     *
     * 2. .orElseThrow(() -> new RuntimeException(...))
     *    - Si Optional está vacío (planta no existe)
     *      → Lanza RuntimeException con mensaje descriptivo
     *      → GlobalExceptionHandler lo captura
     *      → Responde con 404 Not Found
     *    - Si Optional tiene valor (existe)
     *      → Retorna la Plant
     *
     * 3. plantMapper.toDTO(plant)
     *    - Transforma Entity → DTO
     *    - Incluye lista de CareTips (lazy loading)
     *
     * @return PlantDTO completo con CareTips asociados
     *
     * Beneficios de Optional:
     * - Evita NullPointerException
     * - API explícita (puede ser null)
     * - Fuerza a manejar el caso null
     */
    public PlantDTO getPlantById(Long id) {
        // findById retorna Optional<Plant>
        Plant plant = plantRepository.findById(id)
                // Si no existe → lanza excepción
                // La excepción es capturada por GlobalExceptionHandler
                .orElseThrow(() -> new RuntimeException("Planta no encontrada con id: " + id));
        return plantMapper.toDTO(plant);
    }

    /**
     * createPlant() - Crea una NUEVA planta
     *
     * Operación CREATE (modifica BD)
     * @Transactional asegura atomicidad
     *
     * @param plantDTO: Datos de la nueva planta (validados por @Valid en controller)
     *
     * Flujo:
     * 1. plantMapper.toEntity(plantDTO)
     *    - Transforma DTO → Entity
     *    - Entity es el modelo que JPA entiende
     *    - Para guardar en BD, necesita ser Entity (no DTO)
     *    - En este punto: id = null (aún no guardado)
     *
     * 2. plantRepository.save(plant)
     *    - Detecta que id = null → INSERT (no UPDATE)
     *    - SQL: INSERT INTO plants VALUES (NULL, name, scientificName, ...)
     *    - H2 auto-genera id usando IDENTITY
     *    - Retorna Plant con id asignado por BD
     *    - Ej: plant.id = 7 (si hay 6 plantas, nueva tiene id 7)
     *    - Transacción se mantiene abierta hasta fin del método
     *
     * 3. plantMapper.toDTO(savedPlant)
     *    - Transforma Entity guardado → DTO
     *    - DTO incluye el id asignado por BD
     *
     * @return PlantDTO con id asignado por BD
     *
     * Transacción:
     * - Si todo OK → COMMIT (guardar cambios)
     * - Si excepción en cualquier punto → ROLLBACK (deshacer INSERT)
     */
    public PlantDTO createPlant(PlantDTO plantDTO) {
        // 1. DTO → Entity (prepara para guardar)
        Plant plant = plantMapper.toEntity(plantDTO);

        // 2. Guardar en BD (INSERT)
        // save() retorna la entity con id asignado
        Plant savedPlant = plantRepository.save(plant);

        // 3. Entity → DTO (retornar al cliente)
        return plantMapper.toDTO(savedPlant);
    }

    /**
     * updatePlant() - Actualiza una planta existente
     *
     * Operación UPDATE (modifica BD)
     * @Transactional asegura atomicidad
     *
     * @param id: ID de planta a actualizar
     * @param plantDTO: Nuevos datos
     *
     * Flujo:
     * 1. Validar que existe
     *    - SELECT * FROM plants WHERE id = ?
     *    - Si no existe → RuntimeException → 404
     *    - Si existe → obtener Entity
     *
     * 2. Actualizar campos
     *    - plant.setName(plantDTO.getName())
     *    - plant.setScientificName(...)
     *    - etc. (9 campos)
     *    - En memoria, entity cambia
     *    - Pero aún no está guardado en BD
     *
     * 3. save() nuevamente
     *    - Detecta que id != null → UPDATE (no INSERT)
     *    - SQL: UPDATE plants SET name=?, scientificName=?, ... WHERE id = ?
     *    - Actualiza registro en BD
     *    - Retorna Entity actualizado
     *
     * 4. Entity → DTO
     *    - Retornar al cliente con datos actualizados
     *
     * @return PlantDTO actualizado
     *
     * Nota: Si algún campo del DTO es null, lo actualiza a null
     *       En producción: usar método específico para campos opcionales
     */
    public PlantDTO updatePlant(Long id, PlantDTO plantDTO) {
        // 1. Obtener planta existente
        Plant plant = plantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planta no encontrada con id: " + id));

        // 2. Actualizar campos en la Entity en memoria
        plant.setName(plantDTO.getName());
        plant.setScientificName(plantDTO.getScientificName());
        plant.setCategory(categoryMapper.toEntity(plantDTO.getCategory()));
        plant.setLightRequirement(plantDTO.getLightRequirement());
        plant.setWateringFrequency(plantDTO.getWateringFrequency());
        plant.setHumidityRequirement(plantDTO.getHumidityRequirement());
        plant.setDescription(plantDTO.getDescription());
        plant.setToxicityLevel(plantDTO.getToxicityLevel());
        plant.setImageUrl(plantDTO.getImageUrl());

        // 3. Guardar en BD (UPDATE porque id != null)
        Plant updatedPlant = plantRepository.save(plant);

        // 4. Retornar Entity actualizado como DTO
        return plantMapper.toDTO(updatedPlant);
    }

    /**
     * deletePlant() - Elimina una planta
     *
     * Operación DELETE (modifica BD)
     * @Transactional asegura atomicidad
     *
     * @param id: ID de planta a eliminar
     *
     * Flujo:
     * 1. Validar existencia
     *    - plantRepository.existsById(id)
     *    - SQL: SELECT 1 FROM plants WHERE id = ? (query optimizada)
     *    - Si no existe → RuntimeException → 404
     *    - Si existe → proceder
     *
     * 2. Eliminar
     *    - plantRepository.deleteById(id)
     *    - SQL: DELETE FROM plants WHERE id = ?
     *    - Por CASCADING (definido en Entity):
     *      También ejecuta: DELETE FROM care_tips WHERE plant_id = ?
     *    - H2 elimina ambos registros
     *
     * @return void (no retorna datos)
     *
     * Cascade Delete:
     * En Plant Entity:
     *   @OneToMany(mappedBy="plant", cascade=CascadeType.ALL, orphanRemoval=true)
     *   private List<CareTip> careTips;
     *
     * Esto significa:
     * - Si se elimina una Plant → se eliminan sus CareTips automáticamente
     * - Sin Cascade: obtendríamos error FOREIGN KEY (CareTips refieren a Plant)
     */
    public void deletePlant(Long id) {
        // 1. Validar que existe (evitar 404)
        if (!plantRepository.existsById(id)) {
            throw new RuntimeException("Planta no encontrada con id: " + id);
        }

        // 2. Eliminar (y sus CareTips por cascading)
        plantRepository.deleteById(id);
        // Transacción: Si todo OK → COMMIT
        //              Si error → ROLLBACK (no elimina nada)
    }

    /**
     * searchPlants() - Busca plantas por nombre
     *
     * Operación READ (sin modificación)
     *
     * @param name: Texto a buscar en nombre (ej: "monstera", "pothos")
     *
     * Flujo:
     * 1. plantRepository.findByNameContainingIgnoreCase(name)
     *    - Custom query en Repository
     *    - SQL: SELECT * FROM plants WHERE LOWER(name) LIKE LOWER('%' || ? || '%')
     *    - Case insensitive (monstera = MONSTERA = Monstera)
     *    - CONTAINS busca el texto en cualquier parte del nombre
     *    - Retorna List<Plant> con coincidencias
     *    - Si no hay → retorna lista vacía (no error)
     *
     * 2. .stream().map(...).collect(...)
     *    - Stream API (igual que en getAllPlants)
     *    - Transforma cada Plant → PlantDTO
     *
     * @return List<PlantDTO> con plantas que coinciden (pueden ser 0, 1, ó varios)
     *
     * Ejemplo:
     * - searchPlants("monstera")
     *   SQL: SELECT * FROM plants WHERE LOWER(name) LIKE LOWER('%monstera%')
     *   Coincide: "Monstera Deliciosa"
     *   Retorna: List con 1 planta
     *
     * - searchPlants("xyz")
     *   Coincide: Nada
     *   Retorna: Lista vacía (no error, no null)
     */
    public List<PlantDTO> searchPlants(String name) {
        return plantRepository.findByNameContainingIgnoreCase(name).stream()
                .map(plantMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * filterPlantsByNameAndCategory() - Filtrar plantas por nombre y/o categoría
     *
     * Búsqueda avanzada con dos criterios:
     * - name: busca en nombre (case-insensitive, LIKE '%value%')
     * - category: busca en categoría (case-insensitive, LIKE '%value%')
     *
     * Parámetros opcionales:
     * - Si name es null: no filtra por nombre
     * - Si category es null: no filtra por categoría
     * - Si ambos null: retorna todas las plantas
     *
     * Relación 1:N:
     * - Cada planta retornada incluye sus CareTips (lazy loading)
     * - PlantDTO.careTips contiene lista de 3 consejos
     *
     * @param name: Texto a buscar en nombre (o null para no filtrar)
     * @param category: Texto a buscar en categoría (o null para no filtrar)
     * @return List<PlantDTO> con plantas que coinciden ambos criterios
     */
    public List<PlantDTO> filterPlantsByNameAndCategory(String name, String category) {
        return plantRepository.findByNameAndCategoryFilters(name, category).stream()
                .map(plantMapper::toDTO)
                .collect(Collectors.toList());
    }

}
