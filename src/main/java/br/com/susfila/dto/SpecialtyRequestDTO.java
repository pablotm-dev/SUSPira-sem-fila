package br.com.susfila.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for specialty creation/update requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecialtyRequestDTO {

    @NotBlank(message = "Name is required")
    @Schema(description = "Specialty name", example = "Cardiologia")
    private String name;
}