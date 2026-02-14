package br.com.susfila.controller;

import br.com.susfila.domain.entity.SpecialtyEntity;
import br.com.susfila.dto.SpecialtyRequestDTO;
import br.com.susfila.dto.SpecialtyResponseDTO;
import br.com.susfila.exception.BusinessException;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.SpecialtyRepository;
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
@RequestMapping("/specialties")
@Tag(name = "Specialties", description = "Endpoints for managing medical specialties")
public class SpecialtyController {

    private final SpecialtyRepository specialtyRepository;

    @Autowired
    public SpecialtyController(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    @PostMapping
    @Operation(summary = "Create a new specialty", 
               description = "Creates a new medical specialty in the system")
    @ApiResponse(responseCode = "201", description = "Specialty created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "422", description = "Business rule violation (e.g., specialty already exists)")
    public ResponseEntity<SpecialtyResponseDTO> createSpecialty(@Valid @RequestBody SpecialtyRequestDTO requestDTO) {
        // Check if specialty already exists
        if (specialtyRepository.existsByName(requestDTO.getName())) {
            throw new BusinessException("Specialty with name '" + requestDTO.getName() + "' already exists");
        }

        // Map DTO to entity
        SpecialtyEntity specialty = SpecialtyEntity.builder()
                .name(requestDTO.getName())
                .build();

        // Save entity
        SpecialtyEntity savedSpecialty = specialtyRepository.save(specialty);

        // Map entity to response DTO
        SpecialtyResponseDTO responseDTO = mapToResponseDTO(savedSpecialty);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping
    @Operation(summary = "Get all specialties", 
               description = "Retrieves all medical specialties in the system")
    @ApiResponse(responseCode = "200", description = "Specialties found")
    public ResponseEntity<List<SpecialtyResponseDTO>> getAllSpecialties() {
        List<SpecialtyEntity> specialties = specialtyRepository.findAll();
        
        List<SpecialtyResponseDTO> responseDTOs = specialties.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specialty by ID", 
               description = "Retrieves a medical specialty by its ID")
    @ApiResponse(responseCode = "200", description = "Specialty found")
    @ApiResponse(responseCode = "404", description = "Specialty not found")
    public ResponseEntity<SpecialtyResponseDTO> getSpecialtyById(@PathVariable Long id) {
        SpecialtyEntity specialty = specialtyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Specialty", id));

        SpecialtyResponseDTO responseDTO = mapToResponseDTO(specialty);
        return ResponseEntity.ok(responseDTO);
    }

    private SpecialtyResponseDTO mapToResponseDTO(SpecialtyEntity specialty) {
        return SpecialtyResponseDTO.builder()
                .id(specialty.getId())
                .name(specialty.getName())
                .build();
    }
}