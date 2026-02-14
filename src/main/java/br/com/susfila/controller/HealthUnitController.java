package br.com.susfila.controller;

import br.com.susfila.domain.entity.HealthUnitEntity;
import br.com.susfila.dto.HealthUnitRequestDTO;
import br.com.susfila.dto.HealthUnitResponseDTO;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.HealthUnitRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/units")
@Tag(name = "Health Units", description = "Endpoints for managing health units")
public class HealthUnitController {

    private final HealthUnitRepository healthUnitRepository;

    @Autowired
    public HealthUnitController(HealthUnitRepository healthUnitRepository) {
        this.healthUnitRepository = healthUnitRepository;
    }

    @PostMapping
    @Operation(summary = "Create a new health unit", 
               description = "Creates a new health unit in the system")
    @ApiResponse(responseCode = "201", description = "Health unit created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    public ResponseEntity<HealthUnitResponseDTO> createHealthUnit(@Valid @RequestBody HealthUnitRequestDTO requestDTO) {
        // Map DTO to entity
        HealthUnitEntity healthUnit = HealthUnitEntity.builder()
                .name(requestDTO.getName())
                .city(requestDTO.getCity())
                .state(requestDTO.getState())
                .build();

        // Save entity
        HealthUnitEntity savedHealthUnit = healthUnitRepository.save(healthUnit);

        // Map entity to response DTO
        HealthUnitResponseDTO responseDTO = mapToResponseDTO(savedHealthUnit);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping
    @Operation(summary = "Get all health units", 
               description = "Retrieves all health units in the system")
    @ApiResponse(responseCode = "200", description = "Health units found")
    public ResponseEntity<List<HealthUnitResponseDTO>> getAllHealthUnits() {
        List<HealthUnitEntity> healthUnits = healthUnitRepository.findAll();
        
        List<HealthUnitResponseDTO> responseDTOs = healthUnits.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a health unit by ID", 
               description = "Retrieves a health unit by its ID")
    @ApiResponse(responseCode = "200", description = "Health unit found")
    @ApiResponse(responseCode = "404", description = "Health unit not found")
    public ResponseEntity<HealthUnitResponseDTO> getHealthUnitById(@PathVariable Long id) {
        HealthUnitEntity healthUnit = healthUnitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Health Unit", id));

        HealthUnitResponseDTO responseDTO = mapToResponseDTO(healthUnit);
        return ResponseEntity.ok(responseDTO);
    }

    private HealthUnitResponseDTO mapToResponseDTO(HealthUnitEntity healthUnit) {
        return HealthUnitResponseDTO.builder()
                .id(healthUnit.getId())
                .name(healthUnit.getName())
                .city(healthUnit.getCity())
                .state(healthUnit.getState())
                .build();
    }
}