package br.com.susfila.dto;

import br.com.susfila.domain.enums.AppointmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for appointment responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponseDTO {

    @Schema(description = "Appointment ID", example = "1")
    private Long id;

    @Schema(description = "Appointment request information")
    private AppointmentRequestResponseDTO request;

    @Schema(description = "Appointment slot information")
    private AppointmentSlotResponseDTO slot;

    @Schema(description = "When the appointment was scheduled", example = "2023-10-15T14:35:00Z")
    private Instant scheduledAt;

    @Schema(description = "Appointment status", example = "SCHEDULED")
    private AppointmentStatus status;
}