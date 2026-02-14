package br.com.susfila.dto;

import br.com.susfila.domain.enums.Shift;
import br.com.susfila.domain.enums.SlotStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for appointment slot responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentSlotResponseDTO {

    @Schema(description = "Slot ID", example = "1")
    private Long id;

    @Schema(description = "Health unit information")
    private HealthUnitResponseDTO unit;

    @Schema(description = "Specialty information")
    private SpecialtyResponseDTO specialty;

    @Schema(description = "Appointment date", example = "2023-10-20")
    private LocalDate date;

    @Schema(description = "Appointment start time", example = "14:00")
    private LocalTime startTime;

    @Schema(description = "Appointment end time", example = "14:30")
    private LocalTime endTime;

    @Schema(description = "Shift", example = "AFTERNOON")
    private Shift shift;

    @Schema(description = "Slot status", example = "AVAILABLE")
    private SlotStatus status;

    @Schema(description = "When the slot was created", example = "2023-10-15T14:30:00Z")
    private Instant createdAt;
}