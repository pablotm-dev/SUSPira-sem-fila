package br.com.susfila.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for queue item responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueueItemDTO {

    @Schema(description = "Position in queue", example = "1")
    private int position;

    @Schema(description = "Request ID", example = "1")
    private Long requestId;

    @Schema(description = "Patient ID", example = "1")
    private Long patientId;

    @Schema(description = "Patient name", example = "Maria da Silva")
    private String patientName;

    @Schema(description = "Patient age", example = "43")
    private int patientAge;

    @Schema(description = "Priority score", example = "57")
    private int priorityScore;

    @Schema(description = "Days waiting", example = "7")
    private long daysWaiting;

    @Schema(description = "Priority justification", 
            example = "Idoso +30, Comorbidade +20, Espera +7 = 57")
    private String priorityJustification;
}