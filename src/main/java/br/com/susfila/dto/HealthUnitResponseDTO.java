package br.com.susfila.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for health unit responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthUnitResponseDTO {

    @Schema(description = "Health unit ID", example = "1")
    private Long id;

    @Schema(description = "Health unit name", example = "UBS Centro")
    private String name;

    @Schema(description = "City where the health unit is located", example = "São Paulo")
    private String city;

    @Schema(description = "State where the health unit is located", example = "SP")
    private String state;
}