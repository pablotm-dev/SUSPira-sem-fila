package br.com.susfila.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for specialty responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecialtyResponseDTO {

    @Schema(description = "Specialty ID", example = "1")
    private Long id;

    @Schema(description = "Specialty name", example = "Cardiologia")
    private String name;
}