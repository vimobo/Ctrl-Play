package com.floratrack.mapper;

import com.floratrack.dto.CareTipDTO;
import com.floratrack.entity.CareTip;
import org.springframework.stereotype.Component;

/**
 * Mapper CareTip Entity ↔ CareTipDTO
 * Métodos static porque se usan via method reference en PlantMapper (sin instancia)
 * .map(CareTipMapper::toDTO) → CareTipMapper.toDTO(careTip)
 */
@Component
public class CareTipMapper {

    // Convierte CareTip Entity → CareTipDTO
    // Extrae plantId de la relación Plant (no copia objeto completo)
    public static CareTipDTO toDTO(CareTip careTip) {
        if (careTip == null) {
            return null;
        }

        CareTipDTO dto = new CareTipDTO();
        dto.setId(careTip.getId());
        dto.setTitle(careTip.getTitle());
        dto.setDescription(careTip.getDescription());
        dto.setSeason(careTip.getSeason());

        // Extrae FK: careTip.plant → dto.plantId
        if (careTip.getPlant() != null) {
            dto.setPlantId(careTip.getPlant().getId());
        }

        return dto;
    }

    // Convierte CareTipDTO → CareTip Entity
    // NO establece Plant aquí (Service carga planta y asigna relación)
    public static CareTip toEntity(CareTipDTO dto) {
        if (dto == null) {
            return null;
        }

        CareTip careTip = new CareTip();
        careTip.setId(dto.getId());
        careTip.setTitle(dto.getTitle());
        careTip.setDescription(dto.getDescription());
        careTip.setSeason(dto.getSeason());

        // Service es responsable de: plantRepository.findById() + careTip.setPlant()

        return careTip;
    }

}
