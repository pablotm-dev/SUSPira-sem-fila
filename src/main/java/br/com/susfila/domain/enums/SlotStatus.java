package br.com.susfila.domain.enums;

/**
 * Represents the status of an appointment slot
 */
public enum SlotStatus {
    /**
     * Slot is available for booking
     */
    AVAILABLE,
    
    /**
     * Slot has been booked for an appointment
     */
    BOOKED,
    
    /**
     * Slot has been canceled and is no longer available
     */
    CANCELED
}