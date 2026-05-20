package com.floratrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonBackReference;

/**
 * ENTIDAD JPA - CARE_TIP (CONSEJO DE CUIDADO)
 *
 * Esta clase representa UN CONSEJO DE CUIDADO para una PLANTA.
 *
 * RELACIÓN:
 * - Muchos CareTips (N) pertenecen a una Plant (1)
 * - Plant 1:N CareTip
 * - 1 Monstera tiene 3 CareTips (Riego, Luz, Limpieza)
 * - 1 Pothos tiene 3 CareTips (Riego, Luz, Propagación)
 * - Etc. (6 plantas × 3 consejos = 18 CareTips totales)
 *
 * Modelo en BD:
 * CARE_TIPS
 * ├─ id (1, 2, 3, ...)
 * ├─ title ("Riego regular", "Luz indirecta", ...)
 * ├─ description ("Riega una vez por semana...", ...)
 * ├─ season ("Primavera", "Verano", ...)
 * └─ plant_id (FOREIGN KEY → plantas.id) ← La llave que une ambas tablas
 *
 * @Entity y @Table(name = "care_tips"):
 * - Mapea a tabla "care_tips" en BD
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "care_tips")
public class CareTip {

    /**
     * ID - Clave Primaria
     *
     * @Id: PRIMARY KEY
     * @GeneratedValue(strategy = GenerationType.IDENTITY): Auto-increment
     *
     * Valores: 1, 2, 3, ..., 18
     * - 1-3: CareTips de Monstera
     * - 4-6: CareTips de Pothos
     * - ...
     * - 16-18: CareTips de Aloe Vera
     *
     * SQL:
     * CREATE TABLE care_tips (
     *   id BIGINT PRIMARY KEY AUTO_INCREMENT,
     *   ...
     * )
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * TÍTULO - Campo obligatorio
     *
     * @NotBlank: Obligatorio
     *
     * Ejemplos:
     * - "Riego regular"
     * - "Luz indirecta"
     * - "Limpieza de hojas"
     * - "Propagación"
     * - "Temperatura"
     *
     * Describe brevemente el consejo (título)
     * La descripción detallada va en el campo description
     */
    @NotBlank(message = "El título es obligatorio")
    private String title;

    /**
     * DESCRIPCIÓN - Campo obligatorio
     *
     * @NotBlank: Obligatorio
     *
     * Explicación detallada del consejo
     * Ejemplo:
     * "Riega la Monstera una vez por semana durante primavera y verano.
     *  En invierno reduce la frecuencia a cada 10-14 días.
     *  Deja que el suelo se seque entre riegos."
     *
     * Nota: Sin límite de longitud especificado
     * En producción: @Lob o columnDefinition="TEXT" para textos muy largos
     */
    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    /**
     * ESTACIÓN - Campo OPCIONAL
     *
     * Sin @NotBlank: puede ser null
     *
     * Indica en qué estación aplicar el consejo
     * Valores: "Primavera", "Verano", "Otoño", "Invierno", "Todo el año"
     *
     * Ejemplo:
     * - Consejo "Riego regular" → "Primavera"
     *   (en primavera riegar así)
     * - Consejo "Hibernación" → "Invierno"
     *   (en invierno, la planta entra en dormancia)
     *
     * Permite dar consejos estacionales específicos
     */
    private String season;

    /**
     * RELACIÓN N:1 - CARE_TIP ↔ PLANT
     *
     * Muchos CareTips pertenecen a UNA Plant
     *
     * @ManyToOne:
     * - Este CareTip pertenece a una Plant
     * - Lado propietario de la relación
     * - En esta tabla (care_tips) está la FOREIGN KEY
     *
     * @JoinColumn(name = "plant_id", nullable = false):
     * - Especifica la columna de FK
     * - plant_id en tabla care_tips
     * - nullable = false: Un CareTip SIEMPRE debe tener una Plant
     * - Sin planta asignada → error de BD
     *
     * SQL resultante:
     * CREATE TABLE care_tips (
     *   ...
     *   plant_id BIGINT NOT NULL,
     *   FOREIGN KEY (plant_id) REFERENCES plants(id)
     * )
     *
     * Constrains:
     * - plant_id debe existir en plants.id
     * - No se puede insertar plant_id = 999 si no existe planta con id=999
     * - Si se elimina Plant → CASCADE elimina CareTips
     *
     * (fetch = FetchType.LAZY):
     * - Plant NO se carga automáticamente con CareTip
     * - Se carga solo cuando se accede: careTip.getPlant()
     * - Ejemplo:
     *   CareTip careTip = careTipRepository.findById(1);
     *   // Aquí aún no cargó Plant
     *
     *   Plant plant = careTip.getPlant();
     *   // Ahora JPA ejecuta: SELECT * FROM plants WHERE id = ?
     *   // Y carga la Plant
     *
     * @JsonBackReference:
     * - Evita referencia circular en JSON
     * - Sin esto: Al serializar CareTip → incluye Plant
     *   → Plant incluye lista CareTips
     *   → CareTips incluyen Plant nuevamente
     *   → INFINITO (circular reference)
     *
     * Con @JsonBackReference:
     * - CareTip se serializa sin su Plant
     * - Rompe la circularidad
     * - JSON de CareTip:
     *   {
     *     "id": 1,
     *     "title": "Riego regular",
     *     "description": "...",
     *     "season": "Primavera"
     *     // plant NO aparece aquí
     *   }
     *
     * @JsonManagedReference iría en Plant.careTips para lo inverso
     *
     * En la práctica:
     * - Cuando se retorna PlantDTO (contiene lista CareTipDTO)
     * - CareTipDTO NO incluye Plant (evita circular)
     * - Cliente obtiene estructura clara:
     *   {
     *     "id": 1,
     *     "name": "Monstera",
     *     "careTips": [
     *       { "id": 1, "title": "Riego", "description": "..." },
     *       { "id": 2, "title": "Luz", "description": "..." }
     *     ]
     *   }
     *
     * Si invirtiera:
     *   {
     *     "id": 1,
     *     "title": "Riego",
     *     "description": "...",
     *     "plant": {
     *       "id": 1,
     *       "name": "Monstera",
     *       "careTips": [ ... INFINITO ... ]
     *     }
     *   }
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plant_id", nullable = false)
    @JsonBackReference
    private Plant plant;

}
