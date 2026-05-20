package com.floratrack.repository;

import com.floratrack.entity.CareTip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para acceso a datos (tabla care_tips)
 * Extiende JpaRepository → Spring genera automáticamente métodos CRUD
 */
@Repository
public interface CareTipRepository extends JpaRepository<CareTip, Long> {

    // Query derivada: Spring genera SQL automáticamente
    // SELECT * FROM care_tips WHERE plant_id = ?
    // Obtiene todos los consejos de una planta específica
    List<CareTip> findByPlantId(Long plantId);

}
