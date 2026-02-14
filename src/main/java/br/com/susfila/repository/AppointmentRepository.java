package br.com.susfila.repository;

import br.com.susfila.domain.entity.AppointmentEntity;
import br.com.susfila.domain.entity.AppointmentRequestEntity;
import br.com.susfila.domain.entity.AppointmentSlotEntity;
import br.com.susfila.domain.entity.PatientEntity;
import br.com.susfila.domain.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing AppointmentEntity
 */
@Repository
public interface AppointmentRepository extends JpaRepository<AppointmentEntity, Long> {
    
    /**
     * Find an appointment by request
     * 
     * @param request the appointment request
     * @return an Optional containing the appointment if found
     */
    Optional<AppointmentEntity> findByRequest(AppointmentRequestEntity request);
    
    /**
     * Find an appointment by slot
     * 
     * @param slot the appointment slot
     * @return an Optional containing the appointment if found
     */
    Optional<AppointmentEntity> findBySlot(AppointmentSlotEntity slot);
    
    /**
     * Find appointments by patient (via request.patient)
     * 
     * @param patient the patient
     * @return a list of appointments
     */
    @Query("SELECT a FROM AppointmentEntity a WHERE a.request.patient = :patient")
    List<AppointmentEntity> findByPatient(PatientEntity patient);
    
    /**
     * Find appointments by patient and status
     * 
     * @param patient the patient
     * @param status the status
     * @return a list of appointments
     */
    @Query("SELECT a FROM AppointmentEntity a WHERE a.request.patient = :patient AND a.status = :status")
    List<AppointmentEntity> findByPatientAndStatus(PatientEntity patient, AppointmentStatus status);
    
    /**
     * Find appointments by date (via slot.date)
     * 
     * @param date the date
     * @return a list of appointments
     */
    @Query("SELECT a FROM AppointmentEntity a WHERE a.slot.date = :date")
    List<AppointmentEntity> findByDate(LocalDate date);
    
    /**
     * Find appointments by date range (via slot.date)
     * 
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return a list of appointments
     */
    @Query("SELECT a FROM AppointmentEntity a WHERE a.slot.date BETWEEN :startDate AND :endDate")
    List<AppointmentEntity> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * Find appointments by unit, specialty, and date
     * 
     * @param unitId the health unit ID
     * @param specialtyId the specialty ID
     * @param date the date
     * @return a list of appointments
     */
    @Query("SELECT a FROM AppointmentEntity a " +
           "WHERE a.slot.unit.id = :unitId AND a.slot.specialty.id = :specialtyId AND a.slot.date = :date")
    List<AppointmentEntity> findByUnitAndSpecialtyAndDate(Long unitId, Long specialtyId, LocalDate date);
    
    /**
     * Check if a patient has any scheduled appointments
     * 
     * @param patientId the patient ID
     * @param status the status
     * @return true if the patient has any scheduled appointments, false otherwise
     */
    @Query("SELECT COUNT(a) > 0 FROM AppointmentEntity a " +
           "WHERE a.request.patient.id = :patientId AND a.status = :status")
    boolean hasScheduledAppointments(Long patientId, AppointmentStatus status);
}