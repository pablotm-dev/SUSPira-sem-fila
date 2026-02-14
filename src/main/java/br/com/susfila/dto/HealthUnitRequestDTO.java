package br.com.susfila.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for health unit creation/update requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthUnitRequestDTO {

    @NotBlank(message = "Name is required")
    @Schema(description = "Health unit name", example = "UBS Centro")
    private String name;

    @NotBlank(message = "City is required")
    @Schema(description = "City where the health unit is located", example = "São Paulo")
    private String city;

    @NotBlank(message = "State is required")
    @Schema(description = "State where the health unit is located", example = "SP")
    private String state;
}