package com.floratrack.mapper;

import com.floratrack.dto.PlantDTO;
import com.floratrack.entity.Plant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper Plant Entity ↔ PlantDTO - convierte BD a API y viceversa
 * @Component: Spring lo registra como bean singleton, inyectable
 * Beneficios: encapsulación (BD no expuesta), flexibilidad (cambios en BD no rompen API)
 */
@Component
public class PlantMapper {

    @Autowired
    private CategoryMapper categoryMapper;

    // Convierte Plant Entity → PlantDTO para JSON response
    // Copia campos simples y convierte lista de CareTips
    public PlantDTO toDTO(Plant plant) {
        if (plant == null) {
            return null;
        }

        PlantDTO dto = new PlantDTO();
        dto.setId(plant.getId());
        dto.setName(plant.getName());
        dto.setScientificName(plant.getScientificName());
        dto.setCategory(categoryMapper.toDTO(plant.getCategory()));
        dto.setLightRequirement(plant.getLightRequirement());
        dto.setWateringFrequency(plant.getWateringFrequency());
        dto.setHumidityRequirement(plant.getHumidityRequirement());
        dto.setDescription(plant.getDescription());
        dto.setToxicityLevel(plant.getToxicityLevel());
        dto.setImageUrl(plant.getImageUrl());

        // Convertir lista de CareTips: Stream API map() → List
        if (plant.getCareTips() != null) {
            dto.setCareTips(plant.getCareTips().stream()
                    .map(CareTipMapper::toDTO)  // method reference
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    // Convierte PlantDTO → Plant Entity para guardar en BD
    // NO convierte careTips porque se crean por endpoint separado
    public Plant toEntity(PlantDTO dto) {
        if (dto == null) {
            return null;
        }

        Plant plant = new Plant();
        plant.setId(dto.getId());
        plant.setName(dto.getName());
        plant.setScientificName(dto.getScientificName());
        plant.setCategory(categoryMapper.toEntity(dto.getCategory()));
        plant.setLightRequirement(dto.getLightRequirement());
        plant.setWateringFrequency(dto.getWateringFrequency());
        plant.setHumidityRequirement(dto.getHumidityRequirement());
        plant.setDescription(dto.getDescription());
        plant.setToxicityLevel(dto.getToxicityLevel());
        plant.setImageUrl(dto.getImageUrl());

        return plant;
    }

}
