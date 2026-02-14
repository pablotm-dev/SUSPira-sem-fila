package br.com.susfila.controller;

import br.com.susfila.domain.entity.PatientEntity;
import br.com.susfila.dto.PatientRequestDTO;
import br.com.susfila.dto.PatientResponseDTO;
import br.com.susfila.exception.BusinessException;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.PatientRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Optional;

@RestController
@RequestMapping("/patients")
@Tag(name = "Patients", description = "Endpoints for managing patients")
public class PatientController {

    private final PatientRepository patientRepository;

    @Autowired
    public PatientController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @PostMapping
    @Operation(summary = "Create a new patient", 
               description = "Creates a new patient in the system")
    @ApiResponse(responseCode = "201", description = "Patient created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "422", description = "Business rule violation (e.g., CPF already exists)")
    public ResponseEntity<PatientResponseDTO> createPatient(@Valid @RequestBody PatientRequestDTO requestDTO) {
        // Check if CPF already exists
        if (patientRepository.existsByCpf(requestDTO.getCpf())) {
            throw new BusinessException("Patient with CPF " + requestDTO.getCpf() + " already exists");
        }

        // Map DTO to entity
        PatientEntity patient = PatientEntity.builder()
                .name(requestDTO.getName())
                .cpf(requestDTO.getCpf())
                .birthDate(requestDTO.getBirthDate())
                .phone(requestDTO.getPhone())
                .pregnant(requestDTO.isPregnant())
                .comorbidity(requestDTO.isComorbidity())
                .createdAt(Instant.now())
                .build();

        // Save entity
        PatientEntity savedPatient = patientRepository.save(patient);

        // Map entity to response DTO
        PatientResponseDTO responseDTO = mapToResponseDTO(savedPatient);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a patient by ID", 
               description = "Retrieves a patient by their ID")
    @ApiResponse(responseCode = "200", description = "Patient found")
    @ApiResponse(responseCode = "404", description = "Patient not found")
    public ResponseEntity<PatientResponseDTO> getPatientById(@PathVariable Long id) {
        PatientEntity patient = patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient", id));

        PatientResponseDTO responseDTO = mapToResponseDTO(patient);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    @Operation(summary = "Get a patient by CPF", 
               description = "Retrieves a patient by their CPF")
    @ApiResponse(responseCode = "200", description = "Patient found")
    @ApiResponse(responseCode = "404", description = "Patient not found")
    public ResponseEntity<PatientResponseDTO> getPatientByCpf(@RequestParam String cpf) {
        PatientEntity patient = patientRepository.findByCpf(cpf)
                .orElseThrow(() -> new NotFoundException("Patient", "CPF", cpf));

        PatientResponseDTO responseDTO = mapToResponseDTO(patient);
        return ResponseEntity.ok(responseDTO);
    }

    private PatientResponseDTO mapToResponseDTO(PatientEntity patient) {
        return PatientResponseDTO.builder()
                .id(patient.getId())
                .name(patient.getName())
                .cpf(patient.getCpf())
                .birthDate(patient.getBirthDate())
                .age(patient.getAge())
                .phone(patient.getPhone())
                .pregnant(patient.isPregnant())
                .comorbidity(patient.isComorbidity())
                .createdAt(patient.getCreatedAt())
                .build();
    }
}