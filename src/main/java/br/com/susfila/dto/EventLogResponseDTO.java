package br.com.susfila.dto;

import br.com.susfila.domain.enums.EventType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for event log responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventLogResponseDTO {

    @Schema(description = "Event ID", example = "1")
    private Long id;

    @Schema(description = "Entity type", example = "PATIENT")
    private String entityType;

    @Schema(description = "Entity ID", example = "1")
    private String entityId;

    @Schema(description = "Event type", example = "SCHEDULED")
    private EventType eventType;

    @Schema(description = "When the event occurred", example = "2023-10-15T14:35:00Z")
    private Instant createdAt;

    @Schema(description = "Additional details in JSON format", 
            example = "{\"requestId\":1,\"slotId\":2,\"score\":57}", 
            nullable = true)
    private String detailsJson;
}