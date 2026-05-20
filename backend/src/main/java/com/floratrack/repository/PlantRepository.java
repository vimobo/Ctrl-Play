package com.floratrack.repository;

import com.floratrack.entity.Plant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para acceso a datos (tabla plants)
 * Extiende JpaRepository → Spring genera automáticamente: save, findById, findAll, delete, etc.
 * @Repository: Spring crea proxy dinámico en runtime, inyectable en Services
 */
@Repository
public interface PlantRepository extends JpaRepository<Plant, Long> {

    // Query derivada: Spring genera SQL automáticamente
    // SELECT * FROM plants WHERE LOWER(name) LIKE LOWER('%name%')
    // Case-insensitive, busca en cualquier parte del nombre
    List<Plant> findByNameContainingIgnoreCase(String name);

    // @Query personalizado: filtrar por nombre y/o nombre de categoría
    // Busca plantas por nombre y/o por el nombre de la categoría asociada
    // Ambos parámetros son opcionales: si alguno es null, se ignora en WHERE
    @Query("SELECT p FROM Plant p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:category IS NULL OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :category, '%')))")
    List<Plant> findByNameAndCategoryFilters(@Param("name") String name, @Param("category") String category);

}
