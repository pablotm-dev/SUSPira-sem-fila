package br.com.susfila.service;

import br.com.susfila.domain.entity.EventLogEntity;
import br.com.susfila.domain.enums.EventType;
import br.com.susfila.repository.EventLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Service for standardized event logging across the application
 */
@Service
public class EventLogService {
    
    private final EventLogRepository eventLogRepository;
    
    @Autowired
    public EventLogService(EventLogRepository eventLogRepository) {
        this.eventLogRepository = eventLogRepository;
    }
    
    /**
     * Log an event
     * 
     * @param entityType the type of entity (PATIENT, REQUEST, SLOT, APPOINTMENT)
     * @param entityId the ID of the entity
     * @param eventType the type of event
     * @param details additional details in JSON format
     * @return the created event log
     */
    public EventLogEntity logEvent(String entityType, String entityId, EventType eventType, String details) {
        EventLogEntity eventLog = EventLogEntity.builder()
                .entityType(entityType)
                .entityId(entityId)
                .eventType(eventType)
                .createdAt(Instant.now())
                .detailsJson(details)
                .build();
        
        return eventLogRepository.save(eventLog);
    }
    
    /**
     * Log a slot creation event
     * 
     * @param slotId the ID of the slot
     * @param unitId the ID of the health unit
     * @param specialtyId the ID of the specialty
     * @param date the date of the slot
     * @param shift the shift of the slot
     * @return the created event log
     */
    public EventLogEntity logSlotCreated(Long slotId, Long unitId, Long specialtyId, String date, String shift) {
        String details = String.format(
                "{\"unitId\":%d,\"specialtyId\":%d,\"date\":\"%s\",\"shift\":\"%s\"}",
                unitId, specialtyId, date, shift);
        
        return logEvent("SLOT", slotId.toString(), EventType.SLOT_CREATED, details);
    }
    
    /**
     * Log a request creation event
     * 
     * @param requestId the ID of the request
     * @param patientId the ID of the patient
     * @param unitId the ID of the health unit
     * @param specialtyId the ID of the specialty
     * @param score the priority score
     * @return the created event log
     */
    public EventLogEntity logRequestCreated(Long requestId, Long patientId, Long unitId, Long specialtyId, int score) {
        String details = String.format(
                "{\"patientId\":%d,\"unitId\":%d,\"specialtyId\":%d,\"score\":%d}",
                patientId, unitId, specialtyId, score);
        
        return logEvent("REQUEST", requestId.toString(), EventType.REQUEST_CREATED, details);
    }
    
    /**
     * Log a request queued event
     * 
     * @param requestId the ID of the request
     * @param patientId the ID of the patient
     * @param unitId the ID of the health unit
     * @param specialtyId the ID of the specialty
     * @param score the priority score
     * @param reason the reason for queuing
     * @return the created event log
     */
    public EventLogEntity logRequestQueued(Long requestId, Long patientId, Long unitId, Long specialtyId, int score, String reason) {
        String details = String.format(
                "{\"patientId\":%d,\"unitId\":%d,\"specialtyId\":%d,\"score\":%d,\"reason\":\"%s\"}",
                patientId, unitId, specialtyId, score, reason);
        
        return logEvent("REQUEST", requestId.toString(), EventType.QUEUED, details);
    }
    
    /**
     * Log an appointment scheduled event
     * 
     * @param requestId the ID of the request
     * @param slotId the ID of the slot
     * @param patientId the ID of the patient
     * @param score the priority score
     * @return the created event log
     */
    public EventLogEntity logAppointmentScheduled(Long requestId, Long slotId, Long patientId, int score) {
        String details = String.format(
                "{\"requestId\":%d,\"slotId\":%d,\"patientId\":%d,\"score\":%d}",
                requestId, slotId, patientId, score);
        
        return logEvent("APPOINTMENT", requestId.toString(), EventType.SCHEDULED, details);
    }
    
    /**
     * Log a cancellation event
     * 
     * @param entityType the type of entity being canceled
     * @param entityId the ID of the entity
     * @param reason the reason for cancellation
     * @return the created event log
     */
    public EventLogEntity logCanceled(String entityType, String entityId, String reason) {
        String details = String.format("{\"reason\":\"%s\"}", reason);
        
        return logEvent(entityType, entityId, EventType.CANCELED, details);
    }
    
    /**
     * Log a reallocation event
     * 
     * @param requestId the ID of the request
     * @param oldSlotId the ID of the old slot (if any)
     * @param newSlotId the ID of the new slot
     * @param patientId the ID of the patient
     * @param score the priority score
     * @return the created event log
     */
    public EventLogEntity logReallocated(Long requestId, Long oldSlotId, Long newSlotId, Long patientId, int score) {
        String details = String.format(
                "{\"requestId\":%d,\"oldSlotId\":%s,\"newSlotId\":%d,\"patientId\":%d,\"score\":%d}",
                requestId, oldSlotId != null ? oldSlotId : "null", newSlotId, patientId, score);
        
        return logEvent("APPOINTMENT", requestId.toString(), EventType.REALLOCATED, details);
    }
}