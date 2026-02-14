package br.com.susfila.controller;

import br.com.susfila.domain.entity.AppointmentSlotEntity;
import br.com.susfila.domain.entity.HealthUnitEntity;
import br.com.susfila.domain.entity.SpecialtyEntity;
import br.com.susfila.domain.enums.EventType;
import br.com.susfila.domain.enums.SlotStatus;
import br.com.susfila.dto.AppointmentSlotRequestDTO;
import br.com.susfila.dto.AppointmentSlotResponseDTO;
import br.com.susfila.exception.BusinessException;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.AppointmentRepository;
import br.com.susfila.repository.AppointmentSlotRepository;
import br.com.susfila.repository.HealthUnitRepository;
import br.com.susfila.repository.SpecialtyRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/slots")
@Tag(name = "Appointment Slots", description = "Endpoints for managing appointment slots")
public class AppointmentSlotController {

    private final AppointmentSlotRepository slotRepository;
    private final HealthUnitRepository healthUnitRepository;
    private final SpecialtyRepository specialtyRepository;
    private final AppointmentRepository appointmentRepository;

    @Autowired
    public AppointmentSlotController(
            AppointmentSlotRepository slotRepository,
            HealthUnitRepository healthUnitRepository,
            SpecialtyRepository specialtyRepository,
            AppointmentRepository appointmentRepository) {
        this.slotRepository = slotRepository;
        this.healthUnitRepository = healthUnitRepository;
        this.specialtyRepository = specialtyRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @PostMapping
    @Operation(summary = "Create a new appointment slot", 
               description = "Creates a new appointment slot in the system")
    @ApiResponse(responseCode = "201", description = "Appointment slot created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "404", description = "Health unit or specialty not found")
    @ApiResponse(responseCode = "422", description = "Business rule violation (e.g., end time before start time)")
    public ResponseEntity<AppointmentSlotResponseDTO> createSlot(@Valid @RequestBody AppointmentSlotRequestDTO requestDTO) {
        // Validate time range
        if (requestDTO.getEndTime().isBefore(requestDTO.getStartTime())) {
            throw new BusinessException("End time must be after start time");
        }

        // Get health unit
        HealthUnitEntity healthUnit = healthUnitRepository.findById(requestDTO.getUnitId())
                .orElseThrow(() -> new NotFoundException("Health Unit", requestDTO.getUnitId()));

        // Get specialty
        SpecialtyEntity specialty = specialtyRepository.findById(requestDTO.getSpecialtyId())
                .orElseThrow(() -> new NotFoundException("Specialty", requestDTO.getSpecialtyId()));

        // Map DTO to entity
        AppointmentSlotEntity slot = AppointmentSlotEntity.builder()
                .unit(healthUnit)
                .specialty(specialty)
                .date(requestDTO.getDate())
                .startTime(requestDTO.getStartTime())
                .endTime(requestDTO.getEndTime())
                .shift(requestDTO.getShift()) // Will be derived in prePersist if null
                .status(SlotStatus.AVAILABLE)
                .build();

        // Save entity
        AppointmentSlotEntity savedSlot = slotRepository.save(slot);

        // TODO: Log event (SLOT_CREATED)

        // Map entity to response DTO
        AppointmentSlotResponseDTO responseDTO = mapToResponseDTO(savedSlot);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping
    @Operation(summary = "Get appointment slots", 
               description = "Retrieves appointment slots by unit, specialty, date, and status")
    @ApiResponse(responseCode = "200", description = "Slots found")
    public ResponseEntity<List<AppointmentSlotResponseDTO>> getSlots(
            @RequestParam Long unitId,
            @RequestParam Long specialtyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) SlotStatus status) {
        
        // Get health unit
        HealthUnitEntity healthUnit = healthUnitRepository.findById(unitId)
                .orElseThrow(() -> new NotFoundException("Health Unit", unitId));

        // Get specialty
        SpecialtyEntity specialty = specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new NotFoundException("Specialty", specialtyId));

        // Get slots
        List<AppointmentSlotEntity> slots;
        if (status != null) {
            slots = slotRepository.findByUnitAndSpecialtyAndDateAndStatus(healthUnit, specialty, date, status);
        } else {
            slots = slotRepository.findByUnitAndSpecialtyAndDateAndStatus(healthUnit, specialty, date, SlotStatus.AVAILABLE);
        }

        // Map entities to response DTOs
        List<AppointmentSlotResponseDTO> responseDTOs = slots.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an appointment slot", 
               description = "Cancels an appointment slot and any associated appointment")
    @ApiResponse(responseCode = "200", description = "Slot canceled successfully")
    @ApiResponse(responseCode = "404", description = "Slot not found")
    @ApiResponse(responseCode = "422", description = "Business rule violation (e.g., slot already canceled)")
    public ResponseEntity<AppointmentSlotResponseDTO> cancelSlot(@PathVariable Long id) {
        // Get slot
        AppointmentSlotEntity slot = slotRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment Slot", id));

        // Check if already canceled
        if (slot.getStatus() == SlotStatus.CANCELED) {
            throw new BusinessException("Slot is already canceled");
        }

        // Update status
        slot.setStatus(SlotStatus.CANCELED);
        AppointmentSlotEntity savedSlot = slotRepository.save(slot);

        // TODO: If slot was BOOKED, cancel associated appointment
        // TODO: Log event (CANCELED)

        // Map entity to response DTO
        AppointmentSlotResponseDTO responseDTO = mapToResponseDTO(savedSlot);

        return ResponseEntity.ok(responseDTO);
    }

    private AppointmentSlotResponseDTO mapToResponseDTO(AppointmentSlotEntity slot) {
        return AppointmentSlotResponseDTO.builder()
                .id(slot.getId())
                .unit(mapToHealthUnitResponseDTO(slot.getUnit()))
                .specialty(mapToSpecialtyResponseDTO(slot.getSpecialty()))
                .date(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .shift(slot.getShift())
                .status(slot.getStatus())
                .createdAt(slot.getCreatedAt())
                .build();
    }

    private br.com.susfila.dto.HealthUnitResponseDTO mapToHealthUnitResponseDTO(HealthUnitEntity healthUnit) {
        return br.com.susfila.dto.HealthUnitResponseDTO.builder()
                .id(healthUnit.getId())
                .name(healthUnit.getName())
                .city(healthUnit.getCity())
                .state(healthUnit.getState())
                .build();
    }

    private br.com.susfila.dto.SpecialtyResponseDTO mapToSpecialtyResponseDTO(SpecialtyEntity specialty) {
        return br.com.susfila.dto.SpecialtyResponseDTO.builder()
                .id(specialty.getId())
                .name(specialty.getName())
                .build();
    }
}