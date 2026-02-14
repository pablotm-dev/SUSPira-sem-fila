package br.com.susfila.repository;

import br.com.susfila.domain.entity.AppointmentRequestEntity;
import br.com.susfila.domain.entity.HealthUnitEntity;
import br.com.susfila.domain.entity.PatientEntity;
import br.com.susfila.domain.entity.SpecialtyEntity;
import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.Shift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing AppointmentRequestEntity
 */
@Repository
public interface AppointmentRequestRepository extends JpaRepository<AppointmentRequestEntity, Long> {

    /**
     * Find requests by patient and status
     * 
     * @param patient the patient
     * @param status the status
     * @return a list of requests
     */
    List<AppointmentRequestEntity> findByPatientAndStatus(PatientEntity patient, RequestStatus status);

    /**
     * Find requests by unit, specialty, and status
     * 
     * @param unit the health unit
     * @param specialty the specialty
     * @param status the status
     * @return a list of requests
     */
    List<AppointmentRequestEntity> findByUnitAndSpecialtyAndStatus(
            HealthUnitEntity unit, 
            SpecialtyEntity specialty, 
            RequestStatus status);

    /**
     * Find requests by unit, specialty, preferred shift, and status
     * 
     * @param unit the health unit
     * @param specialty the specialty
     * @param preferredShift the preferred shift
     * @param status the status
     * @return a list of requests
     */
    List<AppointmentRequestEntity> findByUnitAndSpecialtyAndPreferredShiftAndStatus(
            HealthUnitEntity unit, 
            SpecialtyEntity specialty, 
            Shift preferredShift, 
            RequestStatus status);

    /**
     * Find requests by unit, specialty, and status, ordered by priority score (descending), 
     * days waiting (descending), patient age (descending), and creation date (ascending)
     * 
     * @param unitId the health unit ID
     * @param specialtyId the specialty ID
     * @param status the status
     * @return a list of requests ordered by priority
     */
    @Query("SELECT r FROM AppointmentRequestEntity r " +
           "JOIN r.patient p " +
           "WHERE r.unit.id = :unitId AND r.specialty.id = :specialtyId AND r.status = :status " +
           "ORDER BY r.priorityScore DESC, " +
           "r.createdAt ASC, " +
           "p.birthDate ASC")
    List<AppointmentRequestEntity> findQueueByUnitAndSpecialty(Long unitId, Long specialtyId, RequestStatus status);

    /**
     * Find requests by unit, specialty, preferred shift, and status, ordered by priority
     * 
     * @param unitId the health unit ID
     * @param specialtyId the specialty ID
     * @param shift the preferred shift
     * @param status the status
     * @return a list of requests ordered by priority
     */
    @Query("SELECT r FROM AppointmentRequestEntity r " +
           "JOIN r.patient p " +
           "WHERE r.unit.id = :unitId AND r.specialty.id = :specialtyId " +
           "AND (r.preferredShift = :shift OR r.preferredShift IS NULL) " +
           "AND r.status = :status " +
           "ORDER BY r.priorityScore DESC, " +
           "r.createdAt ASC, " +
           "p.birthDate ASC")
    List<AppointmentRequestEntity> findQueueByUnitAndSpecialtyAndShift(
            Long unitId, Long specialtyId, Shift shift, RequestStatus status);

    /**
     * Count requests by unit, specialty, and status
     * 
     * @param unitId the health unit ID
     * @param specialtyId the specialty ID
     * @param status the status
     * @return the count of requests
     */
    @Query("SELECT COUNT(r) FROM AppointmentRequestEntity r " +
           "WHERE r.unit.id = :unitId AND r.specialty.id = :specialtyId AND r.status = :status")
    long countQueueByUnitAndSpecialty(Long unitId, Long specialtyId, RequestStatus status);

    /**
     * Find the position of a request in the queue
     * 
     * @param requestId the request ID
     * @param unitId the health unit ID
     * @param specialtyId the specialty ID
     * @param status the status
     * @return the position of the request in the queue (1-based)
     */
    @Query(value = "SELECT position FROM (" +
                  "SELECT id, ROW_NUMBER() OVER (ORDER BY priority_score DESC, " +
                  "DATEDIFF('DAY', created_at, CURRENT_DATE) DESC, " +
                  "DATEDIFF('DAY', (SELECT birth_date FROM patients WHERE id = patient_id), CURRENT_DATE) DESC, " +
                  "created_at ASC) as position " +
                  "FROM appointment_requests " +
                  "WHERE unit_id = :unitId AND specialty_id = :specialtyId AND status = :status) as queue " +
                  "WHERE id = :requestId", 
           nativeQuery = true)
    Integer findPositionInQueue(Long requestId, Long unitId, Long specialtyId, String status);
}
