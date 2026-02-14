package br.com.susfila.domain.enums;

/**
 * Represents the status of an appointment request
 */
public enum RequestStatus {
    /**
     * Request has been created but not yet processed
     */
    REQUESTED,
    
    /**
     * Request has been processed and placed in the waiting queue
     */
    QUEUED,
    
    /**
     * Request has been scheduled for an appointment
     */
    SCHEDULED,
    
    /**
     * Request has been canceled
     */
    CANCELED
}