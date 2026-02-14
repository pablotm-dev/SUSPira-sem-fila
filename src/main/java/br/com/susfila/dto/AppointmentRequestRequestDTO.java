package br.com.susfila.dto;

import br.com.susfila.domain.enums.Shift;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for appointment request creation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestRequestDTO {

    @NotNull(message = "Patient ID is required")
    @Schema(description = "Patient ID", example = "1")
    private Long patientId;

    @NotNull(message = "Unit ID is required")
    @Schema(description = "Health unit ID", example = "1")
    private Long unitId;

    @NotNull(message = "Specialty ID is required")
    @Schema(description = "Specialty ID", example = "1")
    private Long specialtyId;

    @Schema(description = "Preferred shift (optional)", example = "MORNING", nullable = true)
    private Shift preferredShift;
}