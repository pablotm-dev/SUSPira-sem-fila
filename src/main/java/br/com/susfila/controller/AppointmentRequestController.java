package br.com.susfila.controller;

import br.com.susfila.domain.entity.*;
import br.com.susfila.domain.entity.AppointmentRequestEntity;
import br.com.susfila.domain.entity.HealthUnitEntity;
import br.com.susfila.domain.entity.PatientEntity;
import br.com.susfila.domain.entity.SpecialtyEntity;
import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.dto.AppointmentRequestRequestDTO;
import br.com.susfila.dto.AppointmentRequestResponseDTO;
import br.com.susfila.dto.QueueItemDTO;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.AppointmentRepository;
import br.com.susfila.repository.AppointmentRequestRepository;
import br.com.susfila.repository.HealthUnitRepository;
import br.com.susfila.repository.PatientRepository;
import br.com.susfila.repository.SpecialtyRepository;
import br.com.susfila.service.PriorityCalculator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Tag(name = "Appointment Requests", description = "Endpoints for managing appointment requests")
public class AppointmentRequestController {

    private final AppointmentRequestRepository requestRepository;
    private final PatientRepository patientRepository;
    private final HealthUnitRepository healthUnitRepository;
    private final SpecialtyRepository specialtyRepository;
    private final AppointmentRepository appointmentRepository;

    @Autowired
    public AppointmentRequestController(
            AppointmentRequestRepository requestRepository,
            PatientRepository patientRepository,
            HealthUnitRepository healthUnitRepository,
            SpecialtyRepository specialtyRepository,
            AppointmentRepository appointmentRepository) {
        this.requestRepository = requestRepository;
        this.patientRepository = patientRepository;
        this.healthUnitRepository = healthUnitRepository;
        this.specialtyRepository = specialtyRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @PostMapping("/requests")
    @Operation(summary = "Create a new appointment request", 
               description = "Creates a new appointment request and attempts to schedule it immediately if slots are available")
    @ApiResponse(responseCode = "201", description = "Appointment request created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "404", description = "Patient, health unit, or specialty not found")
    public ResponseEntity<AppointmentRequestResponseDTO> createRequest(@Valid @RequestBody AppointmentRequestRequestDTO requestDTO) {
        // Get patient
        PatientEntity patient = patientRepository.findById(requestDTO.getPatientId())
                .orElseThrow(() -> new NotFoundException("Patient", requestDTO.getPatientId()));

        // Get health unit
        HealthUnitEntity healthUnit = healthUnitRepository.findById(requestDTO.getUnitId())
                .orElseThrow(() -> new NotFoundException("Health Unit", requestDTO.getUnitId()));

        // Get specialty
        SpecialtyEntity specialty = specialtyRepository.findById(requestDTO.getSpecialtyId())
                .orElseThrow(() -> new NotFoundException("Specialty", requestDTO.getSpecialtyId()));

        // Calculate priority score
        int priorityScore = PriorityCalculator.calculateScore(patient, Instant.now());

        // Create request entity
        AppointmentRequestEntity request = AppointmentRequestEntity.builder()
                .patient(patient)
                .unit(healthUnit)
                .specialty(specialty)
                .preferredShift(requestDTO.getPreferredShift())
                .status(RequestStatus.REQUESTED) // Will be updated to SCHEDULED or QUEUED
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .priorityScore(priorityScore)
                .build();

        // Save entity
        AppointmentRequestEntity savedRequest = requestRepository.save(request);

        // TODO: Try to schedule immediately if slots available
        // TODO: Otherwise, set status to QUEUED
        // TODO: Log events (REQUEST_CREATED, SCHEDULED or QUEUED)

        // For now, just set to QUEUED
        savedRequest.setStatus(RequestStatus.QUEUED);
        savedRequest = requestRepository.save(savedRequest);

        // Map entity to response DTO
        AppointmentRequestResponseDTO responseDTO = mapToResponseDTO(savedRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/requests/{id}")
    @Operation(summary = "Get an appointment request by ID", 
               description = "Retrieves an appointment request by its ID")
    @ApiResponse(responseCode = "200", description = "Request found")
    @ApiResponse(responseCode = "404", description = "Request not found")
    public ResponseEntity<AppointmentRequestResponseDTO> getRequestById(@PathVariable Long id) {
        AppointmentRequestEntity request = requestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment Request", id));

        AppointmentRequestResponseDTO responseDTO = mapToResponseDTO(request);
        return ResponseEntity.ok(responseDTO);
    }

    @PostMapping("/requests/{id}/cancel")
    @Operation(summary = "Cancel an appointment request", 
               description = "Cancels an appointment request and any associated appointment")
    @ApiResponse(responseCode = "200", description = "Request canceled successfully")
    @ApiResponse(responseCode = "404", description = "Request not found")
    public ResponseEntity<AppointmentRequestResponseDTO> cancelRequest(@PathVariable Long id) {
        AppointmentRequestEntity request = requestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment Request", id));

        // Update status
        request.setStatus(RequestStatus.CANCELED);
        request.setLastStatusAt(Instant.now());
        AppointmentRequestEntity savedRequest = requestRepository.save(request);

        // TODO: If request was SCHEDULED, cancel associated appointment and free up slot
        // TODO: Log event (CANCELED)

        // Map entity to response DTO
        AppointmentRequestResponseDTO responseDTO = mapToResponseDTO(savedRequest);

        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/queue")
    @Operation(summary = "Get the queue for a unit and specialty", 
               description = "Retrieves the queue of appointment requests for a specific unit and specialty")
    @ApiResponse(responseCode = "200", description = "Queue retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Health unit or specialty not found")
    public ResponseEntity<List<QueueItemDTO>> getQueue(
            @RequestParam Long unitId,
            @RequestParam Long specialtyId) {

        // Verify health unit exists
        if (!healthUnitRepository.existsById(unitId)) {
            throw new NotFoundException("Health Unit", unitId);
        }

        // Verify specialty exists
        if (!specialtyRepository.existsById(specialtyId)) {
            throw new NotFoundException("Specialty", specialtyId);
        }

        // Get queue
        List<AppointmentRequestEntity> queue = requestRepository.findQueueByUnitAndSpecialty(
                unitId, specialtyId, RequestStatus.QUEUED);

        // Map to DTOs
        List<QueueItemDTO> queueItems = new ArrayList<>();
        for (int i = 0; i < queue.size(); i++) {
            AppointmentRequestEntity request = queue.get(i);
            PatientEntity patient = request.getPatient();

            QueueItemDTO queueItem = QueueItemDTO.builder()
                    .position(i + 1)
                    .requestId(request.getId())
                    .patientId(patient.getId())
                    .patientName(patient.getName())
                    .patientAge(patient.getAge())
                    .priorityScore(request.getPriorityScore())
                    .daysWaiting(PriorityCalculator.getDaysWaiting(request.getCreatedAt()))
                    .priorityJustification(PriorityCalculator.generateJustification(patient, request.getCreatedAt()))
                    .build();

            queueItems.add(queueItem);
        }

        return ResponseEntity.ok(queueItems);
    }

    private AppointmentRequestResponseDTO mapToResponseDTO(AppointmentRequestEntity request) {
        PatientEntity patient = request.getPatient();

        // Calculate queue position if QUEUED
        Integer queuePosition = null;
        if (request.getStatus() == RequestStatus.QUEUED) {
            queuePosition = requestRepository.findPositionInQueue(
                    request.getId(), 
                    request.getUnit().getId(), 
                    request.getSpecialty().getId(), 
                    RequestStatus.QUEUED.name());
        }

        // Get appointment details if SCHEDULED
        LocalDate appointmentDate = null;
        LocalTime appointmentStartTime = null;
        LocalTime appointmentEndTime = null;

        if (request.getStatus() == RequestStatus.SCHEDULED) {
            Optional<AppointmentEntity> appointmentOpt = appointmentRepository.findByRequest(request);
            if (appointmentOpt.isPresent()) {
                AppointmentEntity appointment = appointmentOpt.get();
                AppointmentSlotEntity slot = appointment.getSlot();
                if (slot != null) {
                    appointmentDate = slot.getDate();
                    appointmentStartTime = slot.getStartTime();
                    appointmentEndTime = slot.getEndTime();
                }
            }
        }

        long daysWaiting = PriorityCalculator.getDaysWaiting(request.getCreatedAt());
        String priorityJustification = PriorityCalculator.generateJustification(patient, request.getCreatedAt());

        AppointmentRequestResponseDTO responseDTO = new AppointmentRequestResponseDTO();
        responseDTO.setId(request.getId());
        responseDTO.setPatient(mapToPatientResponseDTO(patient));
        responseDTO.setUnit(mapToHealthUnitResponseDTO(request.getUnit()));
        responseDTO.setSpecialty(mapToSpecialtyResponseDTO(request.getSpecialty()));
        responseDTO.setPreferredShift(request.getPreferredShift());
        responseDTO.setStatus(request.getStatus());
        responseDTO.setCreatedAt(request.getCreatedAt());
        responseDTO.setLastStatusAt(request.getLastStatusAt());
        responseDTO.setPriorityScore(request.getPriorityScore());
        responseDTO.setQueuePosition(queuePosition);
        responseDTO.setDaysWaiting(daysWaiting);
        responseDTO.setPriorityJustification(priorityJustification);
        responseDTO.setAppointmentDate(appointmentDate);
        responseDTO.setAppointmentStartTime(appointmentStartTime);
        responseDTO.setAppointmentEndTime(appointmentEndTime);

        return responseDTO;
    }

    private br.com.susfila.dto.PatientResponseDTO mapToPatientResponseDTO(PatientEntity patient) {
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
