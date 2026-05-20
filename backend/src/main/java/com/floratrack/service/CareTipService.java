package com.floratrack.service;

import com.floratrack.dto.CareTipDTO;
import com.floratrack.entity.CareTip;
import com.floratrack.entity.Plant;
import com.floratrack.mapper.CareTipMapper;
import com.floratrack.repository.CareTipRepository;
import com.floratrack.repository.PlantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de lógica de negocio para consejos de cuidado
 * @Service @Transactional: todas las operaciones son atómicas (ACID)
 * Maneja CRUD: Create, Read, Update, Delete de CareTips
 */
@Service
@Transactional
public class CareTipService {

    private final CareTipRepository careTipRepository;
    private final PlantRepository plantRepository;  // Necesaria para validar FK

    public CareTipService(CareTipRepository careTipRepository, PlantRepository plantRepository) {
        this.careTipRepository = careTipRepository;
        this.plantRepository = plantRepository;
    }

    // GET /api/caretips - Obtener todos los consejos
    public List<CareTipDTO> getAllCareTips() {
        return careTipRepository.findAll().stream()
                .map(CareTipMapper::toDTO)
                .collect(Collectors.toList());
    }

    // GET /api/plants/{plantId}/caretips - Obtener consejos de una planta
    public List<CareTipDTO> getCareTipsByPlantId(Long plantId) {
        // Validar que planta existe antes de buscar consejos
        if (!plantRepository.existsById(plantId)) {
            throw new RuntimeException("Planta no encontrada con id: " + plantId);
        }
        return careTipRepository.findByPlantId(plantId).stream()
                .map(CareTipMapper::toDTO)
                .collect(Collectors.toList());
    }

    // GET /api/caretips/{id} - Obtener un consejo por ID
    public CareTipDTO getCareTipById(Long id) {
        CareTip careTip = careTipRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consejo de cuidado no encontrado con id: " + id));
        return CareTipMapper.toDTO(careTip);
    }

    // POST /api/caretips - Crear nuevo consejo
    // Requiere: title, description, season, plantId válido
    public CareTipDTO createCareTip(CareTipDTO careTipDTO) {
        // Validar que planta referenciada existe
        Plant plant = plantRepository.findById(careTipDTO.getPlantId())
                .orElseThrow(() -> new RuntimeException("Planta no encontrada con id: " + careTipDTO.getPlantId()));

        // Mapper: DTO → Entity (sin relación planta)
        CareTip careTip = CareTipMapper.toEntity(careTipDTO);
        careTip.setPlant(plant);  // Establecer la FK

        // Guardar (INSERT porque id es null)
        CareTip savedCareTip = careTipRepository.save(careTip);
        return CareTipMapper.toDTO(savedCareTip);
    }

    // PUT /api/caretips/{id} - Actualizar consejo
    public CareTipDTO updateCareTip(Long id, CareTipDTO careTipDTO) {
        CareTip careTip = careTipRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consejo de cuidado no encontrado con id: " + id));

        // Actualizar campos (no actualizar la planta)
        careTip.setTitle(careTipDTO.getTitle());
        careTip.setDescription(careTipDTO.getDescription());
        careTip.setSeason(careTipDTO.getSeason());

        // Guardar (UPDATE porque id != null)
        CareTip updatedCareTip = careTipRepository.save(careTip);
        return CareTipMapper.toDTO(updatedCareTip);
    }

    // DELETE /api/caretips/{id} - Eliminar consejo
    public void deleteCareTip(Long id) {
        if (!careTipRepository.existsById(id)) {
            throw new RuntimeException("Consejo de cuidado no encontrado con id: " + id);
        }
        careTipRepository.deleteById(id);
    }

}
