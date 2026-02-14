package br.com.susfila.domain.entity;

import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.Shift;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Entity representing a request for an appointment
 */
@Entity
@Table(name = "appointment_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientEntity patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unit_id", nullable = false)
    private HealthUnitEntity unit;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "specialty_id", nullable = false)
    private SpecialtyEntity specialty;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_shift")
    private Shift preferredShift;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant lastStatusAt;

    @Column(nullable = false)
    private int priorityScore;

    @Column
    private Integer queuePositionSnapshot;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (lastStatusAt == null) {
            lastStatusAt = Instant.now();
        }
        if (status == null) {
            status = RequestStatus.REQUESTED;
        }
    }
}