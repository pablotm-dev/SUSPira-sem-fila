package br.com.susfila.dto;

import br.com.susfila.domain.enums.Shift;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for appointment slot creation/update requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentSlotRequestDTO {

    @NotNull(message = "Unit ID is required")
    @Schema(description = "Health unit ID", example = "1")
    private Long unitId;

    @NotNull(message = "Specialty ID is required")
    @Schema(description = "Specialty ID", example = "1")
    private Long specialtyId;

    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Date must be today or in the future")
    @Schema(description = "Appointment date", example = "2023-10-20")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    @Schema(description = "Appointment start time", example = "14:00")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Schema(description = "Appointment end time", example = "14:30")
    private LocalTime endTime;

    @Schema(description = "Shift (optional, will be derived from start time if not provided)", 
            example = "AFTERNOON", nullable = true)
    private Shift shift;
}