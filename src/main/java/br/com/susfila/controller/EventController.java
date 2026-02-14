package br.com.susfila.controller;

import br.com.susfila.domain.entity.EventLogEntity;
import br.com.susfila.domain.enums.EventType;
import br.com.susfila.dto.EventLogResponseDTO;
import br.com.susfila.repository.EventLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@Tag(name = "Events", description = "Endpoints for event logs")
public class EventController {

    private final EventLogRepository eventLogRepository;

    @Autowired
    public EventController(EventLogRepository eventLogRepository) {
        this.eventLogRepository = eventLogRepository;
    }

    @GetMapping("/events")
    @Operation(summary = "Get events by entity", 
               description = "Retrieves events by entity type and entity ID")
    @ApiResponse(responseCode = "200", description = "Events found")
    public ResponseEntity<List<EventLogResponseDTO>> getEventsByEntity(
            @RequestParam String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) EventType eventType) {
        
        List<EventLogEntity> events;
        
        if (entityId != null && eventType != null) {
            // Filter by entity type, entity ID, and event type
            events = eventLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId)
                    .stream()
                    .filter(e -> e.getEventType() == eventType)
                    .collect(Collectors.toList());
        } else if (entityId != null) {
            // Filter by entity type and entity ID
            events = eventLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId);
        } else if (eventType != null) {
            // Filter by entity type and event type
            events = eventLogRepository.findByEntityTypeAndEventTypeOrderByCreatedAtDesc(entityType, eventType);
        } else {
            // Filter by entity type only
            events = eventLogRepository.findByEntityTypeOrderByCreatedAtDesc(entityType);
        }
        
        List<EventLogResponseDTO> responseDTOs = events.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/events/recent")
    @Operation(summary = "Get recent events", 
               description = "Retrieves the 50 most recent events")
    @ApiResponse(responseCode = "200", description = "Events found")
    public ResponseEntity<List<EventLogResponseDTO>> getRecentEvents() {
        List<EventLogEntity> events = eventLogRepository.findRecent50Events();
        
        List<EventLogResponseDTO> responseDTOs = events.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(responseDTOs);
    }

    private EventLogResponseDTO mapToResponseDTO(EventLogEntity event) {
        return EventLogResponseDTO.builder()
                .id(event.getId())
                .entityType(event.getEntityType())
                .entityId(event.getEntityId())
                .eventType(event.getEventType())
                .createdAt(event.getCreatedAt())
                .detailsJson(event.getDetailsJson())
                .build();
    }
}