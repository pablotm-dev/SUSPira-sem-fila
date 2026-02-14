package br.com.susfila.repository;

import br.com.susfila.domain.entity.AppointmentSlotEntity;
import br.com.susfila.domain.entity.HealthUnitEntity;
import br.com.susfila.domain.entity.SpecialtyEntity;
import br.com.susfila.domain.enums.Shift;
import br.com.susfila.domain.enums.SlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for managing AppointmentSlotEntity
 */
@Repository
public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlotEntity, Long> {
    
    /**
     * Find available slots by unit, specialty, and date
     * 
     * @param unit the health unit
     * @param specialty the specialty
     * @param date the date
     * @return a list of available slots
     */
    List<AppointmentSlotEntity> findByUnitAndSpecialtyAndDateAndStatus(
            HealthUnitEntity unit, 
            SpecialtyEntity specialty, 
            LocalDate date, 
            SlotStatus status);
    
    /**
     * Find available slots by unit, specialty, date, and shift
     * 
     * @param unit the health unit
     * @param specialty the specialty
     * @param date the date
     * @param shift the shift
     * @param status the status
     * @return a list of available slots
     */
    List<AppointmentSlotEntity> findByUnitAndSpecialtyAndDateAndShiftAndStatus(
            HealthUnitEntity unit, 
            SpecialtyEntity specialty, 
            LocalDate date, 
            Shift shift, 
            SlotStatus status);
    
    /**
     * Find available slots by unit and specialty for dates on or after the given date
     * 
     * @param unit the health unit
     * @param specialty the specialty
     * @param date the date
     * @param status the status
     * @return a list of available slots
     */
    List<AppointmentSlotEntity> findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
            HealthUnitEntity unit, 
            SpecialtyEntity specialty, 
            LocalDate date, 
            SlotStatus status);
    
    /**
     * Find available slots by unit, specialty, and shift for dates on or after the given date
     * 
     * @param unit the health unit
     * @param specialty the specialty
     * @param date the date
     * @param shift the shift
     * @param status the status
     * @return a list of available slots
     */
    List<AppointmentSlotEntity> findByUnitAndSpecialtyAndDateGreaterThanEqualAndShiftAndStatusOrderByDateAscStartTimeAsc(
            HealthUnitEntity unit, 
            SpecialtyEntity specialty, 
            LocalDate date, 
            Shift shift, 
            SlotStatus status);
    
    /**
     * Count available slots by unit and specialty for dates on or after the given date
     * 
     * @param unitId the health unit ID
     * @param specialtyId the specialty ID
     * @param date the date
     * @param status the status
     * @return the count of available slots
     */
    @Query("SELECT COUNT(s) FROM AppointmentSlotEntity s WHERE s.unit.id = :unitId AND s.specialty.id = :specialtyId AND s.date >= :date AND s.status = :status")
    long countAvailableSlots(Long unitId, Long specialtyId, LocalDate date, SlotStatus status);
}