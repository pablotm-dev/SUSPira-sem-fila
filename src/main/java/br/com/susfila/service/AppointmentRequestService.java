package br.com.susfila.service;

import br.com.susfila.domain.entity.*;
import br.com.susfila.domain.enums.AppointmentStatus;
import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.SlotStatus;
import br.com.susfila.dto.AppointmentRequestRequestDTO;
import br.com.susfila.dto.QueueItemDTO;
import br.com.susfila.exception.BusinessException;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing appointment requests
 */
@Service
public class AppointmentRequestService {

    private final AppointmentRequestRepository requestRepository;
    private final PatientRepository patientRepository;
    private final HealthUnitRepository healthUnitRepository;
    private final SpecialtyRepository specialtyRepository;
    private final AppointmentSlotRepository slotRepository;
    private final AppointmentRepository appointmentRepository;
    private final EventLogService eventLogService;

    @Autowired
    public AppointmentRequestService(
            AppointmentRequestRepository requestRepository,
            PatientRepository patientRepository,
            HealthUnitRepository healthUnitRepository,
            SpecialtyRepository specialtyRepository,
            AppointmentSlotRepository slotRepository,
            AppointmentRepository appointmentRepository,
            EventLogService eventLogService) {
        this.requestRepository = requestRepository;
        this.patientRepository = patientRepository;
        this.healthUnitRepository = healthUnitRepository;
        this.specialtyRepository = specialtyRepository;
        this.slotRepository = slotRepository;
        this.appointmentRepository = appointmentRepository;
        this.eventLogService = eventLogService;
    }

    /**
     * Create a new appointment request and try to schedule it immediately if slots are available
     *
     * @param requestDTO the request data
     * @return the created request entity
     */
    @Transactional
    public AppointmentRequestEntity createRequest(AppointmentRequestRequestDTO requestDTO) {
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

        // Log request creation
        eventLogService.logRequestCreated(
                savedRequest.getId(),
                patient.getId(),
                healthUnit.getId(),
                specialty.getId(),
                priorityScore);

        // Try to schedule immediately
        Optional<AppointmentSlotEntity> availableSlot = findAvailableSlot(savedRequest);

        if (availableSlot.isPresent()) {
            // Schedule appointment
            scheduleAppointment(savedRequest, availableSlot.get());
        } else {
            // Queue request
            queueRequest(savedRequest, "No available slots found");
        }

        return savedRequest;
    }

    /**
     * Find an available slot for the request
     *
     * @param request the appointment request
     * @return an optional containing the available slot if found
     */
    private Optional<AppointmentSlotEntity> findAvailableSlot(AppointmentRequestEntity request) {
        List<AppointmentSlotEntity> availableSlots;

        // If preferred shift is specified, find slots for that shift
        if (request.getPreferredShift() != null) {
            availableSlots = slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndShiftAndStatusOrderByDateAscStartTimeAsc(
                    request.getUnit(),
                    request.getSpecialty(),
                    LocalDate.now(),
                    request.getPreferredShift(),
                    SlotStatus.AVAILABLE);
        } else {
            // Otherwise, find any available slots
            availableSlots = slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                    request.getUnit(),
                    request.getSpecialty(),
                    LocalDate.now(),
                    SlotStatus.AVAILABLE);
        }

        return availableSlots.stream().findFirst();
    }

    /**
     * Schedule an appointment for the request
     *
     * @param request the appointment request
     * @param slot the appointment slot
     * @return the created appointment
     */
    @Transactional
    public AppointmentEntity scheduleAppointment(AppointmentRequestEntity request, AppointmentSlotEntity slot) {
        // Update request status
        request.setStatus(RequestStatus.SCHEDULED);
        request.setLastStatusAt(Instant.now());
        requestRepository.save(request);

        // Update slot status
        slot.setStatus(SlotStatus.BOOKED);
        slotRepository.save(slot);

        // Create appointment
        AppointmentEntity appointment = AppointmentEntity.builder()
                .request(request)
                .slot(slot)
                .scheduledAt(Instant.now())
                .status(AppointmentStatus.SCHEDULED)
                .build();

        AppointmentEntity savedAppointment = appointmentRepository.save(appointment);

        // Log appointment scheduled
        eventLogService.logAppointmentScheduled(
                request.getId(),
                slot.getId(),
                request.getPatient().getId(),
                request.getPriorityScore());

        return savedAppointment;
    }

    /**
     * Queue a request
     *
     * @param request the appointment request
     * @param reason the reason for queuing
     * @return the updated request
     */
    @Transactional
    public AppointmentRequestEntity queueRequest(AppointmentRequestEntity request, String reason) {
        // Update request status
        request.setStatus(RequestStatus.QUEUED);
        request.setLastStatusAt(Instant.now());
        AppointmentRequestEntity savedRequest = requestRepository.save(request);

        // Log request queued
        eventLogService.logRequestQueued(
                request.getId(),
                request.getPatient().getId(),
                request.getUnit().getId(),
                request.getSpecialty().getId(),
                request.getPriorityScore(),
                reason);

        return savedRequest;
    }

    /**
     * Cancel a request
     *
     * @param requestId the request ID
     * @return the updated request
     */
    @Transactional
    public AppointmentRequestEntity cancelRequest(Long requestId) {
        AppointmentRequestEntity request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Appointment Request", requestId));

        // Check if already canceled
        if (request.getStatus() == RequestStatus.CANCELED) {
            throw new BusinessException("Request is already canceled");
        }

        // If request was scheduled, cancel associated appointment and free up slot
        if (request.getStatus() == RequestStatus.SCHEDULED) {
            Optional<AppointmentEntity> appointment = appointmentRepository.findByRequest(request);
            
            if (appointment.isPresent()) {
                AppointmentEntity appointmentEntity = appointment.get();
                
                // Cancel appointment
                appointmentEntity.setStatus(AppointmentStatus.CANCELED);
                appointmentRepository.save(appointmentEntity);
                
                // Free up slot
                AppointmentSlotEntity slot = appointmentEntity.getSlot();
                slot.setStatus(SlotStatus.AVAILABLE);
                slotRepository.save(slot);
                
                // Log cancellation
                eventLogService.logCanceled(
                        "APPOINTMENT",
                        appointmentEntity.getId().toString(),
                        "Request canceled by user");
            }
        }

        // Update request status
        request.setStatus(RequestStatus.CANCELED);
        request.setLastStatusAt(Instant.now());
        AppointmentRequestEntity savedRequest = requestRepository.save(request);

        // Log cancellation
        eventLogService.logCanceled(
                "REQUEST",
                request.getId().toString(),
                "Canceled by user");

        return savedRequest;
    }

    /**
     * Get a request by ID
     *
     * @param requestId the request ID
     * @return the request entity
     */
    public AppointmentRequestEntity getRequestById(Long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Appointment Request", requestId));
    }

    /**
     * Get the queue for a unit and specialty
     *
     * @param unitId the unit ID
     * @param specialtyId the specialty ID
     * @return a list of queue items
     */
    public List<QueueItemDTO> getQueue(Long unitId, Long specialtyId) {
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

        return queueItems;
    }

    /**
     * Get the position of a request in the queue
     *
     * @param requestId the request ID
     * @return the position in the queue (1-based), or null if not in queue
     */
    public Integer getQueuePosition(Long requestId) {
        AppointmentRequestEntity request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Appointment Request", requestId));

        if (request.getStatus() != RequestStatus.QUEUED) {
            return null;
        }

        return requestRepository.findPositionInQueue(
                requestId,
                request.getUnit().getId(),
                request.getSpecialty().getId(),
                RequestStatus.QUEUED.name());
    }
}