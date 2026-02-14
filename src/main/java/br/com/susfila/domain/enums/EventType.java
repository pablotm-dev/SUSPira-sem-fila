package br.com.susfila.domain.enums;

/**
 * Represents the type of event for audit logging
 */
public enum EventType {
    /**
     * A new appointment slot has been created
     */
    SLOT_CREATED,
    
    /**
     * A new appointment request has been created
     */
    REQUEST_CREATED,
    
    /**
     * A request has been placed in the waiting queue
     */
    QUEUED,
    
    /**
     * An appointment has been scheduled
     */
    SCHEDULED,
    
    /**
     * An appointment or request has been canceled
     */
    CANCELED,
    
    /**
     * A patient has been reallocated to a different slot
     */
    REALLOCATED
}