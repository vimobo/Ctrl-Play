package com.floratrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * ENTIDAD JPA - PLANT (PLANTA)
 *
 * Esta clase es el MODELO DE LA BASE DE DATOS.
 * Cada instancia de Plant representa UN REGISTRO en tabla PLANTS.
 *
 * JPA (Java Persistence API):
 * - ORM (Object-Relational Mapping)
 * - Mapea objetos Java ↔ Registros de BD
 * - Hibernate es la implementación por defecto en Spring Boot
 *
 * @Data (Lombok):
 * - Genera automáticamente: getters, setters, equals(), hashCode(), toString()
 * - Reduce boilerplate (código innecesario)
 * - Sin @Data: 50+ líneas solo de getters/setters
 *
 * @NoArgsConstructor:
 * - Genera constructor sin parámetros: new Plant()
 * - JPA y reflexión lo necesitan
 *
 * @AllArgsConstructor:
 * - Genera constructor con todos los parámetros
 * - Útil para testing: new Plant(1L, "Monstera", ...)
 *
 * @Entity:
 * - Marca esta clase como entidad JPA
 * - Hibernate sabrá que mapear a tabla
 *
 * @Table(name = "plants"):
 * - Especifica nombre de tabla en BD
 * - Si no se especifica, usa el nombre de clase (Plant → plant)
 * - Aquí es explícito: nombre de tabla es "plants" (plural)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "plants")
public class Plant {

    /**
     * ID - Clave Primaria
     *
     * @Id: Marca este campo como PRIMARY KEY
     * - Cada Plant debe tener id único
     * - No puede haber dos plantas con id=1
     *
     * @GeneratedValue(strategy = GenerationType.IDENTITY):
     * - Cómo generar el id automáticamente
     * - IDENTITY: Delega al BD (H2 usa AUTO_INCREMENT)
     * - BD genera: 1, 2, 3, 4, 5, 6 (para las 6 plantas)
     * - Cuando creas nueva Plant: id=null → BD asigna 7
     *
     * Long (no int):
     * - int: -2.1B a +2.1B (suficiente para mayoría)
     * - Long: -9.2E18 a +9.2E18 (para escalabilidad futura)
     *
     * SQL resultante:
     * CREATE TABLE plants (
     *   id BIGINT PRIMARY KEY AUTO_INCREMENT,
     *   ...
     * )
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * NOMBRE DE LA PLANTA - Campo obligatorio
     *
     * @NotBlank(message = "El nombre es obligatorio"):
     * - Validación: campo NO puede estar vacío o solo espacios
     * - Si falla: lanza ConstraintViolationException
     * - Controller: GlobalExceptionHandler lo captura
     * - Respuesta: 400 Bad Request + mensaje
     *
     * @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres"):
     * - Validación: mínimo 3 caracteres
     * - "Xy" → FALLA (solo 2)
     * - "xyz" → OK
     * - "Monstera Deliciosa" → OK
     *
     * String (sin longitud especificada):
     * - Por defecto JPA: 255 caracteres
     * - VARCHAR(255) en BD
     * - Suficiente para nombres de plantas
     *
     * Validaciones se aplican:
     * 1. DTOs (PlantDTO) cuando se inyecta @Valid
     * 2. Entidades (Plant) cuando JPA valida
     * 3. BD: NOT NULL constraint en tabla
     */
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres")
    private String name;

    /**
     * NOMBRE CIENTÍFICO - Campo obligatorio
     *
     * @NotBlank: Obligatorio
     * Ejemplo: "Epipremnum pinnatum" para Monstera
     *
     * Sin @Size: puede ser cualquier longitud (razonable)
     * Algunos nombres científicos son largos:
     * "Rhaphidophora tetrasperma" (Mini Monstera)
     */
    @NotBlank(message = "El nombre científico es obligatorio")
    private String scientificName;

    /**
     * CATEGORÍA - Relación M:1 con Category
     *
     * Muchas plantas pueden pertenecer a una categoría
     * Una categoría tiene muchas plantas
     *
     * @ManyToOne: Muchos Plants → Una Category
     * @JoinColumn: Especifica la columna FK en tabla plants
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * REQUERIMIENTO DE LUZ - Campo OPCIONAL
     *
     * Sin validación: null permitido
     * Ejemplos: "Luz indirecta", "Sombra parcial", "Luz directa"
     *
     * Nota: En datos iniciales (data.sql) se especifica
     * Para plantas creadas por usuario: puede ser null
     */
    private String lightRequirement;

    /**
     * FRECUENCIA DE RIEGO - Campo OPCIONAL
     *
     * Sin validación: null permitido
     * Ejemplos: "Una vez por semana", "Cada 10 días", "Cuando esté seco"
     *
     * Decisión de diseño:
     * - Solo nombre es obligatorio (lo mínimo)
     * - Otros detalles: opcionales (usuario complete después)
     */
    private String wateringFrequency;

    /**
     * REQUERIMIENTO DE HUMEDAD - Campo OPCIONAL
     */
    private String humidityRequirement;

    /**
     * DESCRIPCIÓN - Campo obligatorio
     *
     * @NotBlank: Obligatorio
     * Ejemplo: "Planta trepadora con hojas grandes y agujeros característicos..."
     *
     * Sin anotación de longitud máxima:
     * - Por defecto: VARCHAR(255)
     * - Si necesitaba más: @Column(columnDefinition="TEXT")
     */
    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    /**
     * NIVEL DE TOXICIDAD - Campo OPCIONAL
     *
     * Sin validación: null permitido
     * Ejemplos: "No tóxica", "Levemente tóxica", "Tóxica para mascotas"
     *
     * Importante para dueños de mascotas:
     * - Algunas plantas son venenosas para gatos/perros
     * - Este campo lo indica
     */
    private String toxicityLevel;

    /**
     * URL DE IMAGEN - Campo OPCIONAL
     *
     * Sin validación: null permitido
     * Ejemplo: "https://via.placeholder.com/300x300?text=Monstera"
     *
     * Angular lo usa para mostrar imagen de planta:
     * <img [src]="plant.imageUrl" [alt]="plant.name">
     *
     * Sin validación de URL:
     * - Usuario podría poner texto inválido
     * - En producción: validar URL format (@URL)
     * - Aquí es simplificado
     */
    private String imageUrl;

    /**
     * RELACIÓN 1:N - PLANT ↔ CARE_TIP
     *
     * Una PLANT tiene muchos CARE_TIPS (consejos de cuidado)
     * Un CARE_TIP pertenece a una PLANT
     *
     * @OneToMany(
     *   mappedBy = "plant",           // El lado inverso de la relación
     *   cascade = CascadeType.ALL,    // Acciones en cascada
     *   orphanRemoval = true,          // Eliminar huérfanos
     *   fetch = FetchType.LAZY         // Carga perezosa
     * )
     *
     * MAPPEDBY = "plant":
     * - En CareTip existe @ManyToOne private Plant plant
     * - plant es el "propietario" de la relación
     * - Este campo es el "lado inverso" (solo lectura en términos de mapeo)
     * - JPA sabe que la FK está en tabla care_tips (plant_id)
     *
     * CASCADE = CascadeType.ALL:
     * - Si se actualiza Plant → se actualiza relación
     * - Si se elimina Plant → se eliminan sus CareTips
     * - Si se guarda Plant con CareTips nuevos → se guardan
     *
     * Ejemplo de cascada al eliminar:
     * plantService.deletePlant(1)
     * → DELETE FROM care_tips WHERE plant_id = 1
     * → DELETE FROM plants WHERE id = 1
     * Sin cascade: error FOREIGN KEY (no puede eliminar si hay referencias)
     *
     * ORPHANREMOVAL = true:
     * - Si un CareTip se quita de la lista → se elimina de BD
     *
     * Ejemplo:
     * Plant monstera = plantRepository.findById(1);
     * monstera.getCareTips().remove(0);  // Quitar primer consejo
     * plantRepository.save(monstera);    // Guardar
     * → Elimina ese CareTip de la BD automáticamente
     *
     * FETCH = FetchType.LAZY:
     * - CareTips NO se cargan automáticamente con Plant
     * - Se cargan solo cuando se accede: plant.getCareTips()
     * - Mejora performance (no carga datos innecesarios)
     *
     * Si fuera EAGER:
     * - CareTips se cargarían automáticamente con Plant
     * - Cada SELECT plants genera JOIN con care_tips
     * - Lenta si hay muchos consejos
     *
     * Inicialización = new ArrayList<>():
     * - Lista nunca es null
     * - Si Plant sin CareTips → lista vacía (no null)
     * - Evita NullPointerException
     *
     * SQL resultante:
     * CREATE TABLE care_tips (
     *   id BIGINT PRIMARY KEY,
     *   plant_id BIGINT NOT NULL,
     *   FOREIGN KEY (plant_id) REFERENCES plants(id)
     * )
     *
     * Querys:
     * SELECT * FROM plants WHERE id = 1  (Plant)
     * SELECT * FROM care_tips WHERE plant_id = 1  (CareTips - lazy loading)
     */
    @OneToMany(mappedBy = "plant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CareTip> careTips = new ArrayList<>();

}
