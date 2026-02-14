package br.com.susfila.service;

import br.com.susfila.domain.entity.*;
import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.SlotStatus;
import br.com.susfila.exception.BusinessException;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.AppointmentRequestRepository;
import br.com.susfila.repository.AppointmentSlotRepository;
import br.com.susfila.repository.HealthUnitRepository;
import br.com.susfila.repository.SpecialtyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Service for automatic scheduling of appointments
 */
@Service
public class SchedulerService {

    private final AppointmentRequestRepository requestRepository;
    private final AppointmentSlotRepository slotRepository;
    private final HealthUnitRepository healthUnitRepository;
    private final SpecialtyRepository specialtyRepository;
    private final AppointmentRequestService requestService;
    private final EventLogService eventLogService;

    @Autowired
    public SchedulerService(
            AppointmentRequestRepository requestRepository,
            AppointmentSlotRepository slotRepository,
            HealthUnitRepository healthUnitRepository,
            SpecialtyRepository specialtyRepository,
            AppointmentRequestService requestService,
            EventLogService eventLogService) {
        this.requestRepository = requestRepository;
        this.slotRepository = slotRepository;
        this.healthUnitRepository = healthUnitRepository;
        this.specialtyRepository = specialtyRepository;
        this.requestService = requestService;
        this.eventLogService = eventLogService;
    }

    /**
     * Process scheduling for a unit and specialty
     * 
     * @param unitId the unit ID
     * @param specialtyId the specialty ID
     * @return a map with the results of the scheduling process
     */
    @Transactional
    public Map<String, Object> processScheduling(Long unitId, Long specialtyId) {
        // Get health unit
        HealthUnitEntity healthUnit = healthUnitRepository.findById(unitId)
                .orElseThrow(() -> new NotFoundException("Health Unit", unitId));

        // Get specialty
        SpecialtyEntity specialty = specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new NotFoundException("Specialty", specialtyId));

        // Get available slots
        List<AppointmentSlotEntity> availableSlots = slotRepository
                .findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                        healthUnit, specialty, LocalDate.now(), SlotStatus.AVAILABLE);

        // Get queued requests
        List<AppointmentRequestEntity> queuedRequests = requestRepository
                .findQueueByUnitAndSpecialty(unitId, specialtyId, RequestStatus.QUEUED);

        // Process allocations
        List<Map<String, Object>> allocations = new ArrayList<>();
        int allocationsCount = 0;

        // For each available slot, find the best matching request
        for (AppointmentSlotEntity slot : availableSlots) {
            // If no more requests in queue, stop processing
            if (queuedRequests.isEmpty()) {
                break;
            }

            // Find the best matching request for this slot
            Optional<AppointmentRequestEntity> bestMatch = findBestMatchingRequest(queuedRequests, slot);

            if (bestMatch.isPresent()) {
                AppointmentRequestEntity request = bestMatch.get();
                
                // Schedule appointment
                AppointmentEntity appointment = requestService.scheduleAppointment(request, slot);
                
                // Log reallocation
                eventLogService.logReallocated(
                        request.getId(),
                        null, // No old slot
                        slot.getId(),
                        request.getPatient().getId(),
                        request.getPriorityScore());
                
                // Add to allocations list
                Map<String, Object> allocation = new HashMap<>();
                allocation.put("requestId", request.getId());
                allocation.put("patientId", request.getPatient().getId());
                allocation.put("patientName", request.getPatient().getName());
                allocation.put("slotId", slot.getId());
                allocation.put("date", slot.getDate());
                allocation.put("startTime", slot.getStartTime());
                allocation.put("score", request.getPriorityScore());
                
                allocations.add(allocation);
                allocationsCount++;
                
                // Remove the request from the queue
                queuedRequests.remove(request);
            }
        }

        // Create result map
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Scheduler ran successfully");
        result.put("availableSlots", availableSlots.size());
        result.put("queuedRequests", queuedRequests.size() + allocationsCount); // Original queue size
        result.put("allocationsCount", allocationsCount);
        result.put("allocations", allocations);
        
        return result;
    }

    /**
     * Find the best matching request for a slot
     * 
     * @param queuedRequests the list of queued requests
     * @param slot the slot to match
     * @return an optional containing the best matching request if found
     */
    private Optional<AppointmentRequestEntity> findBestMatchingRequest(
            List<AppointmentRequestEntity> queuedRequests, AppointmentSlotEntity slot) {
        
        // First, try to find a request with matching preferred shift
        for (AppointmentRequestEntity request : queuedRequests) {
            if (request.getPreferredShift() == slot.getShift()) {
                return Optional.of(request);
            }
        }
        
        // If no match with preferred shift, take the highest priority request
        // (the list is already ordered by priority)
        if (!queuedRequests.isEmpty()) {
            return Optional.of(queuedRequests.get(0));
        }
        
        return Optional.empty();
    }

    /**
     * Preview the next allocation without persisting changes
     * 
     * @param unitId the unit ID
     * @param specialtyId the specialty ID
     * @return a map with the preview of the next allocation
     */
    public Map<String, Object> previewScheduling(Long unitId, Long specialtyId) {
        // Get health unit
        HealthUnitEntity healthUnit = healthUnitRepository.findById(unitId)
                .orElseThrow(() -> new NotFoundException("Health Unit", unitId));

        // Get specialty
        SpecialtyEntity specialty = specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new NotFoundException("Specialty", specialtyId));

        // Get next available slot
        List<AppointmentSlotEntity> availableSlots = slotRepository
                .findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                        healthUnit, specialty, LocalDate.now(), SlotStatus.AVAILABLE);

        if (availableSlots.isEmpty()) {
            throw new BusinessException("No available slots found for the specified unit and specialty");
        }

        // Get next request in queue
        List<AppointmentRequestEntity> queuedRequests = requestRepository
                .findQueueByUnitAndSpecialty(unitId, specialtyId, RequestStatus.QUEUED);

        if (queuedRequests.isEmpty()) {
            throw new BusinessException("No queued requests found for the specified unit and specialty");
        }

        // Get the first available slot
        AppointmentSlotEntity nextSlot = availableSlots.get(0);
        
        // Find the best matching request for this slot
        Optional<AppointmentRequestEntity> bestMatch = findBestMatchingRequest(queuedRequests, nextSlot);
        
        if (bestMatch.isEmpty()) {
            throw new BusinessException("No matching request found for the available slot");
        }
        
        AppointmentRequestEntity nextRequest = bestMatch.get();

        // Create preview map
        Map<String, Object> preview = new HashMap<>();
        
        // Slot info
        Map<String, Object> slotInfo = new HashMap<>();
        slotInfo.put("id", nextSlot.getId());
        slotInfo.put("unitId", nextSlot.getUnit().getId());
        slotInfo.put("unitName", nextSlot.getUnit().getName());
        slotInfo.put("specialtyId", nextSlot.getSpecialty().getId());
        slotInfo.put("specialtyName", nextSlot.getSpecialty().getName());
        slotInfo.put("date", nextSlot.getDate());
        slotInfo.put("startTime", nextSlot.getStartTime());
        slotInfo.put("endTime", nextSlot.getEndTime());
        slotInfo.put("shift", nextSlot.getShift());
        
        // Request info
        Map<String, Object> requestInfo = new HashMap<>();
        requestInfo.put("id", nextRequest.getId());
        requestInfo.put("patientId", nextRequest.getPatient().getId());
        requestInfo.put("patientName", nextRequest.getPatient().getName());
        requestInfo.put("patientAge", nextRequest.getPatient().getAge());
        requestInfo.put("score", nextRequest.getPriorityScore());
        requestInfo.put("createdAt", nextRequest.getCreatedAt());
        requestInfo.put("daysWaiting", PriorityCalculator.getDaysWaiting(nextRequest.getCreatedAt()));
        requestInfo.put("preferredShift", nextRequest.getPreferredShift());
        requestInfo.put("priorityJustification", 
                PriorityCalculator.generateJustification(nextRequest.getPatient(), nextRequest.getCreatedAt()));
        
        preview.put("slot", slotInfo);
        preview.put("request", requestInfo);
        preview.put("matchType", nextRequest.getPreferredShift() == nextSlot.getShift() ? 
                "PREFERRED_SHIFT_MATCH" : "PRIORITY_MATCH");
        
        return preview;
    }
}