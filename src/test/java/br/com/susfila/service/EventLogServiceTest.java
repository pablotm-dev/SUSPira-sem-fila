package br.com.susfila.service;

import br.com.susfila.domain.entity.EventLogEntity;
import br.com.susfila.domain.enums.EventType;
import br.com.susfila.repository.EventLogRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventLogServiceTest {

    @Mock
    private EventLogRepository eventLogRepository;

    @InjectMocks
    private EventLogService eventLogService;

    @Test
    public void testLogEvent() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenAnswer(invocation -> {
            EventLogEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        // Act
        EventLogEntity result = eventLogService.logEvent("TEST", "123", EventType.SLOT_CREATED, "{\"test\":\"value\"}");

        // Assert
        assertNotNull(result, "Event log should not be null");
        assertEquals(1L, result.getId(), "Event log should have ID set");
        assertEquals("TEST", result.getEntityType(), "Entity type should match");
        assertEquals("123", result.getEntityId(), "Entity ID should match");
        assertEquals(EventType.SLOT_CREATED, result.getEventType(), "Event type should match");
        assertEquals("{\"test\":\"value\"}", result.getDetailsJson(), "Details should match");

        verify(eventLogRepository).save(any(EventLogEntity.class));
    }

    @Test
    public void testLogSlotCreated() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenReturn(new EventLogEntity());

        // Act
        eventLogService.logSlotCreated(1L, 2L, 3L, "2023-05-01", "MORNING");

        // Assert
        ArgumentCaptor<EventLogEntity> captor = ArgumentCaptor.forClass(EventLogEntity.class);
        verify(eventLogRepository).save(captor.capture());

        EventLogEntity captured = captor.getValue();
        assertEquals("SLOT", captured.getEntityType(), "Entity type should be SLOT");
        assertEquals("1", captured.getEntityId(), "Entity ID should be 1");
        assertEquals(EventType.SLOT_CREATED, captured.getEventType(), "Event type should be SLOT_CREATED");

        String details = captured.getDetailsJson();
        assertTrue(details.contains("\"unitId\":2"), "Details should contain unitId");
        assertTrue(details.contains("\"specialtyId\":3"), "Details should contain specialtyId");
        assertTrue(details.contains("\"date\":\"2023-05-01\""), "Details should contain date");
        assertTrue(details.contains("\"shift\":\"MORNING\""), "Details should contain shift");
    }

    @Test
    public void testLogRequestCreated() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenReturn(new EventLogEntity());

        // Act
        eventLogService.logRequestCreated(1L, 2L, 3L, 4L, 30);

        // Assert
        ArgumentCaptor<EventLogEntity> captor = ArgumentCaptor.forClass(EventLogEntity.class);
        verify(eventLogRepository).save(captor.capture());

        EventLogEntity captured = captor.getValue();
        assertEquals("REQUEST", captured.getEntityType(), "Entity type should be REQUEST");
        assertEquals("1", captured.getEntityId(), "Entity ID should be 1");
        assertEquals(EventType.REQUEST_CREATED, captured.getEventType(), "Event type should be REQUEST_CREATED");

        String details = captured.getDetailsJson();
        assertTrue(details.contains("\"patientId\":2"), "Details should contain patientId");
        assertTrue(details.contains("\"unitId\":3"), "Details should contain unitId");
        assertTrue(details.contains("\"specialtyId\":4"), "Details should contain specialtyId");
        assertTrue(details.contains("\"score\":30"), "Details should contain score");
    }

    @Test
    public void testLogRequestQueued() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenReturn(new EventLogEntity());

        // Act
        eventLogService.logRequestQueued(1L, 2L, 3L, 4L, 30, "No slots available");

        // Assert
        ArgumentCaptor<EventLogEntity> captor = ArgumentCaptor.forClass(EventLogEntity.class);
        verify(eventLogRepository).save(captor.capture());

        EventLogEntity captured = captor.getValue();
        assertEquals("REQUEST", captured.getEntityType(), "Entity type should be REQUEST");
        assertEquals("1", captured.getEntityId(), "Entity ID should be 1");
        assertEquals(EventType.QUEUED, captured.getEventType(), "Event type should be QUEUED");

        String details = captured.getDetailsJson();
        assertTrue(details.contains("\"patientId\":2"), "Details should contain patientId");
        assertTrue(details.contains("\"unitId\":3"), "Details should contain unitId");
        assertTrue(details.contains("\"specialtyId\":4"), "Details should contain specialtyId");
        assertTrue(details.contains("\"score\":30"), "Details should contain score");
        assertTrue(details.contains("\"reason\":\"No slots available\""), "Details should contain reason");
    }

    @Test
    public void testLogAppointmentScheduled() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenReturn(new EventLogEntity());

        // Act
        eventLogService.logAppointmentScheduled(1L, 2L, 3L, 30);

        // Assert
        ArgumentCaptor<EventLogEntity> captor = ArgumentCaptor.forClass(EventLogEntity.class);
        verify(eventLogRepository).save(captor.capture());

        EventLogEntity captured = captor.getValue();
        assertEquals("APPOINTMENT", captured.getEntityType(), "Entity type should be APPOINTMENT");
        assertEquals("1", captured.getEntityId(), "Entity ID should be 1");
        assertEquals(EventType.SCHEDULED, captured.getEventType(), "Event type should be SCHEDULED");

        String details = captured.getDetailsJson();
        assertTrue(details.contains("\"requestId\":1"), "Details should contain requestId");
        assertTrue(details.contains("\"slotId\":2"), "Details should contain slotId");
        assertTrue(details.contains("\"patientId\":3"), "Details should contain patientId");
        assertTrue(details.contains("\"score\":30"), "Details should contain score");
    }

    @Test
    public void testLogCanceled() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenReturn(new EventLogEntity());

        // Act
        eventLogService.logCanceled("REQUEST", "1", "Canceled by user");

        // Assert
        ArgumentCaptor<EventLogEntity> captor = ArgumentCaptor.forClass(EventLogEntity.class);
        verify(eventLogRepository).save(captor.capture());

        EventLogEntity captured = captor.getValue();
        assertEquals("REQUEST", captured.getEntityType(), "Entity type should be REQUEST");
        assertEquals("1", captured.getEntityId(), "Entity ID should be 1");
        assertEquals(EventType.CANCELED, captured.getEventType(), "Event type should be CANCELED");

        String details = captured.getDetailsJson();
        assertTrue(details.contains("\"reason\":\"Canceled by user\""), "Details should contain reason");
    }

    @Test
    public void testLogReallocated() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenReturn(new EventLogEntity());

        // Act
        eventLogService.logReallocated(1L, 2L, 3L, 4L, 30);

        // Assert
        ArgumentCaptor<EventLogEntity> captor = ArgumentCaptor.forClass(EventLogEntity.class);
        verify(eventLogRepository).save(captor.capture());

        EventLogEntity captured = captor.getValue();
        assertEquals("APPOINTMENT", captured.getEntityType(), "Entity type should be APPOINTMENT");
        assertEquals("1", captured.getEntityId(), "Entity ID should be 1");
        assertEquals(EventType.REALLOCATED, captured.getEventType(), "Event type should be REALLOCATED");

        String details = captured.getDetailsJson();
        assertTrue(details.contains("\"requestId\":1"), "Details should contain requestId");
        assertTrue(details.contains("\"oldSlotId\":2"), "Details should contain oldSlotId");
        assertTrue(details.contains("\"newSlotId\":3"), "Details should contain newSlotId");
        assertTrue(details.contains("\"patientId\":4"), "Details should contain patientId");
        assertTrue(details.contains("\"score\":30"), "Details should contain score");
    }

    @Test
    public void testLogReallocatedWithNullOldSlot() {
        // Arrange
        when(eventLogRepository.save(any(EventLogEntity.class))).thenReturn(new EventLogEntity());

        // Act
        eventLogService.logReallocated(1L, null, 3L, 4L, 30);

        // Assert
        ArgumentCaptor<EventLogEntity> captor = ArgumentCaptor.forClass(EventLogEntity.class);
        verify(eventLogRepository).save(captor.capture());

        EventLogEntity captured = captor.getValue();
        String details = captured.getDetailsJson();
        assertTrue(details.contains("\"oldSlotId\":null"), "Details should contain null oldSlotId");
    }
}
