package br.com.susfila.controller;

import br.com.susfila.domain.entity.AppointmentRequestEntity;
import br.com.susfila.domain.entity.AppointmentSlotEntity;
import br.com.susfila.domain.entity.HealthUnitEntity;
import br.com.susfila.domain.entity.SpecialtyEntity;
import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.SlotStatus;
import br.com.susfila.dto.AppointmentRequestResponseDTO;
import br.com.susfila.dto.AppointmentSlotResponseDTO;
import br.com.susfila.exception.BusinessException;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.AppointmentRequestRepository;
import br.com.susfila.repository.AppointmentSlotRepository;
import br.com.susfila.repository.HealthUnitRepository;
import br.com.susfila.repository.SpecialtyRepository;
import br.com.susfila.service.SchedulerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/scheduler")
@Tag(name = "Scheduler", description = "Endpoints for the automatic scheduling system")
public class SchedulerController {

    private final AppointmentRequestRepository requestRepository;
    private final AppointmentSlotRepository slotRepository;
    private final HealthUnitRepository healthUnitRepository;
    private final SpecialtyRepository specialtyRepository;
    private final SchedulerService schedulerService;

    @Autowired
    public SchedulerController(
            AppointmentRequestRepository requestRepository,
            AppointmentSlotRepository slotRepository,
            HealthUnitRepository healthUnitRepository,
            SpecialtyRepository specialtyRepository,
            SchedulerService schedulerService) {
        this.requestRepository = requestRepository;
        this.slotRepository = slotRepository;
        this.healthUnitRepository = healthUnitRepository;
        this.specialtyRepository = specialtyRepository;
        this.schedulerService = schedulerService;
    }

    @PostMapping("/run")
    @Operation(summary = "Run the scheduler", 
               description = "Runs the scheduler to allocate available slots to queued requests")
    @ApiResponse(responseCode = "200", description = "Scheduler ran successfully")
    @ApiResponse(responseCode = "404", description = "Health unit or specialty not found")
    public ResponseEntity<Map<String, Object>> runScheduler(
            @RequestParam Long unitId,
            @RequestParam Long specialtyId) {

        // Use the scheduler service to process scheduling
        Map<String, Object> result = schedulerService.processScheduling(unitId, specialtyId);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/preview")
    @Operation(summary = "Preview scheduler allocation", 
               description = "Previews the next allocation without persisting changes")
    @ApiResponse(responseCode = "200", description = "Preview generated successfully")
    @ApiResponse(responseCode = "404", description = "Health unit or specialty not found")
    public ResponseEntity<Map<String, Object>> previewScheduler(
            @RequestParam Long unitId,
            @RequestParam Long specialtyId) {

        // Use the scheduler service to preview scheduling
        Map<String, Object> preview = schedulerService.previewScheduling(unitId, specialtyId);

        return ResponseEntity.ok(preview);
    }

    private AppointmentSlotResponseDTO mapToSlotResponseDTO(AppointmentSlotEntity slot) {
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

    private AppointmentRequestResponseDTO mapToRequestResponseDTO(AppointmentRequestEntity request) {
        return AppointmentRequestResponseDTO.builder()
                .id(request.getId())
                .patient(mapToPatientResponseDTO(request.getPatient()))
                .unit(mapToHealthUnitResponseDTO(request.getUnit()))
                .specialty(mapToSpecialtyResponseDTO(request.getSpecialty()))
                .preferredShift(request.getPreferredShift())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .lastStatusAt(request.getLastStatusAt())
                .priorityScore(request.getPriorityScore())
                .build();
    }

    private br.com.susfila.dto.PatientResponseDTO mapToPatientResponseDTO(br.com.susfila.domain.entity.PatientEntity patient) {
        return br.com.susfila.dto.PatientResponseDTO.builder()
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
