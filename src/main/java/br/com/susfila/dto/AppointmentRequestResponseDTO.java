package br.com.susfila.dto;

import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.Shift;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for appointment request responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestResponseDTO {

    @Schema(description = "Request ID", example = "1")
    private Long id;

    @Schema(description = "Patient information")
    private PatientResponseDTO patient;

    @Schema(description = "Health unit information")
    private HealthUnitResponseDTO unit;

    @Schema(description = "Specialty information")
    private SpecialtyResponseDTO specialty;

    @Schema(description = "Preferred shift (optional)", example = "MORNING", nullable = true)
    private Shift preferredShift;

    @Schema(description = "Request status", example = "QUEUED")
    private RequestStatus status;

    @Schema(description = "When the request was created", example = "2023-10-15T14:30:00Z")
    private Instant createdAt;

    @Schema(description = "When the status was last updated", example = "2023-10-15T14:35:00Z")
    private Instant lastStatusAt;

    @Schema(description = "Priority score", example = "57")
    private int priorityScore;

    @Schema(description = "Position in queue (if status is QUEUED)", example = "3", nullable = true)
    private Integer queuePosition;

    @Schema(description = "Days waiting", example = "7")
    private long daysWaiting;

    @Schema(description = "Priority justification", 
            example = "Idoso +30, Comorbidade +20, Espera +7 = 57", 
            nullable = true)
    private String priorityJustification;

    @Schema(description = "Appointment date (if status is SCHEDULED)", 
            example = "2023-10-20", 
            nullable = true)
    private LocalDate appointmentDate;

    @Schema(description = "Appointment start time (if status is SCHEDULED)", 
            example = "14:30", 
            nullable = true)
    private LocalTime appointmentStartTime;

    @Schema(description = "Appointment end time (if status is SCHEDULED)", 
            example = "15:00", 
            nullable = true)
    private LocalTime appointmentEndTime;
}
