package br.com.susfila.service;

import br.com.susfila.domain.entity.*;
import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.Shift;
import br.com.susfila.domain.enums.SlotStatus;
import br.com.susfila.exception.BusinessException;
import br.com.susfila.exception.NotFoundException;
import br.com.susfila.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class SchedulerServiceTest {

    @Mock
    private AppointmentRequestRepository requestRepository;

    @Mock
    private AppointmentSlotRepository slotRepository;

    @Mock
    private HealthUnitRepository healthUnitRepository;

    @Mock
    private SpecialtyRepository specialtyRepository;

    @Mock
    private AppointmentRequestService requestService;

    @Mock
    private EventLogService eventLogService;

    @InjectMocks
    private SchedulerService schedulerService;

    private HealthUnitEntity healthUnit;
    private SpecialtyEntity specialty;
    private PatientEntity patient1, patient2;
    private AppointmentSlotEntity slot1, slot2;
    private AppointmentRequestEntity request1, request2;

    @BeforeEach
    public void setup() {
        // Setup test data
        healthUnit = HealthUnitEntity.builder()
                .id(1L)
                .name("Test Unit")
                .build();

        specialty = SpecialtyEntity.builder()
                .id(1L)
                .name("Test Specialty")
                .build();

        patient1 = PatientEntity.builder()
                .id(1L)
                .name("Patient 1")
                .cpf("12345678901")
                .birthDate(LocalDate.of(1980, 1, 1))
                .build();

        patient2 = PatientEntity.builder()
                .id(2L)
                .name("Patient 2")
                .cpf("23456789012")
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();

        slot1 = AppointmentSlotEntity.builder()
                .id(1L)
                .unit(healthUnit)
                .specialty(specialty)
                .date(LocalDate.now())
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(9, 30))
                .shift(Shift.MORNING)
                .status(SlotStatus.AVAILABLE)
                .build();

        slot2 = AppointmentSlotEntity.builder()
                .id(2L)
                .unit(healthUnit)
                .specialty(specialty)
                .date(LocalDate.now())
                .startTime(LocalTime.of(14, 0))
                .endTime(LocalTime.of(14, 30))
                .shift(Shift.AFTERNOON)
                .status(SlotStatus.AVAILABLE)
                .build();

        request1 = AppointmentRequestEntity.builder()
                .id(1L)
                .patient(patient1)
                .unit(healthUnit)
                .specialty(specialty)
                .preferredShift(Shift.MORNING)
                .status(RequestStatus.QUEUED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .priorityScore(30)
                .build();

        request2 = AppointmentRequestEntity.builder()
                .id(2L)
                .patient(patient2)
                .unit(healthUnit)
                .specialty(specialty)
                .preferredShift(Shift.AFTERNOON)
                .status(RequestStatus.QUEUED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .priorityScore(20)
                .build();

        // Setup repository mocks
        when(healthUnitRepository.findById(1L)).thenReturn(Optional.of(healthUnit));
        when(specialtyRepository.findById(1L)).thenReturn(Optional.of(specialty));
    }

    @Test
    public void testProcessSchedulingWithMatchingShifts() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(List.of(slot1, slot2));

        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(new ArrayList<>(Arrays.asList(request1, request2)));

        AppointmentEntity appointment1 = AppointmentEntity.builder()
                .id(1L)
                .request(request1)
                .slot(slot1)
                .build();

        AppointmentEntity appointment2 = AppointmentEntity.builder()
                .id(2L)
                .request(request2)
                .slot(slot2)
                .build();

        when(requestService.scheduleAppointment(request1, slot1)).thenReturn(appointment1);
        when(requestService.scheduleAppointment(request2, slot2)).thenReturn(appointment2);

        // Act
        Map<String, Object> result = schedulerService.processScheduling(1L, 1L);

        // Assert
        assertEquals(2, result.get("availableSlots"), "Should have 2 available slots");
        assertEquals(2, result.get("queuedRequests"), "Should have 2 queued requests");
        assertEquals(2, result.get("allocationsCount"), "Should have 2 allocations");

        verify(requestService, times(2)).scheduleAppointment(any(), any());
        verify(eventLogService, times(2)).logReallocated(anyLong(), any(), anyLong(), anyLong(), anyInt());
    }

    @Test
    public void testProcessSchedulingWithNoMatchingShifts() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(List.of(slot1));

        // Request with no matching shift but highest priority
        AppointmentRequestEntity highPriorityRequest = AppointmentRequestEntity.builder()
                .id(3L)
                .patient(patient1)
                .unit(healthUnit)
                .specialty(specialty)
                .preferredShift(Shift.EVENING) // No matching slot
                .status(RequestStatus.QUEUED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .priorityScore(50) // Higher priority
                .build();

        // The order matters here - the service will pick the first request that matches the slot's shift
        // If no match, it will pick the first request in the list
        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(new ArrayList<>(Arrays.asList(highPriorityRequest)));

        AppointmentEntity appointment = AppointmentEntity.builder()
                .id(1L)
                .request(highPriorityRequest)
                .slot(slot1)
                .build();

        when(requestService.scheduleAppointment(highPriorityRequest, slot1)).thenReturn(appointment);

        // Act
        Map<String, Object> result = schedulerService.processScheduling(1L, 1L);

        // Assert
        assertEquals(1, result.get("availableSlots"), "Should have 1 available slot");
        assertEquals(1, result.get("queuedRequests"), "Should have 1 queued request");
        assertEquals(1, result.get("allocationsCount"), "Should have 1 allocation");

        verify(requestService).scheduleAppointment(highPriorityRequest, slot1);
        verify(eventLogService).logReallocated(eq(3L), any(), eq(1L), eq(1L), eq(50));
    }

    @Test
    public void testProcessSchedulingWithNoSlots() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(Collections.emptyList());

        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(new ArrayList<>(Arrays.asList(request1, request2)));

        // Act
        Map<String, Object> result = schedulerService.processScheduling(1L, 1L);

        // Assert
        assertEquals(0, result.get("availableSlots"), "Should have 0 available slots");
        assertEquals(2, result.get("queuedRequests"), "Should have 2 queued requests");
        assertEquals(0, result.get("allocationsCount"), "Should have 0 allocations");

        verify(requestService, never()).scheduleAppointment(any(), any());
        verify(eventLogService, never()).logReallocated(anyLong(), any(), anyLong(), anyLong(), anyInt());
    }

    @Test
    public void testProcessSchedulingWithNoRequests() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(List.of(slot1, slot2));

        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(Collections.emptyList());

        // Act
        Map<String, Object> result = schedulerService.processScheduling(1L, 1L);

        // Assert
        assertEquals(2, result.get("availableSlots"), "Should have 2 available slots");
        assertEquals(0, result.get("queuedRequests"), "Should have 0 queued requests");
        assertEquals(0, result.get("allocationsCount"), "Should have 0 allocations");

        verify(requestService, never()).scheduleAppointment(any(), any());
        verify(eventLogService, never()).logReallocated(anyLong(), any(), anyLong(), anyLong(), anyInt());
    }

    @Test
    public void testPreviewSchedulingWithMatchingShift() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(List.of(slot1));

        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(new ArrayList<>(Arrays.asList(request1)));

        // Act
        Map<String, Object> result = schedulerService.previewScheduling(1L, 1L);

        // Assert
        assertNotNull(result.get("slot"), "Result should contain slot info");
        assertNotNull(result.get("request"), "Result should contain request info");
        assertEquals("PREFERRED_SHIFT_MATCH", result.get("matchType"), "Should match preferred shift");

        Map<String, Object> slotInfo = (Map<String, Object>) result.get("slot");
        assertEquals(1L, slotInfo.get("id"), "Should be slot1");

        Map<String, Object> requestInfo = (Map<String, Object>) result.get("request");
        assertEquals(1L, requestInfo.get("id"), "Should be request1");
    }

    @Test
    public void testPreviewSchedulingWithNoMatchingShift() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(List.of(slot1));

        // Request with no matching shift
        AppointmentRequestEntity noMatchRequest = AppointmentRequestEntity.builder()
                .id(3L)
                .patient(patient1)
                .unit(healthUnit)
                .specialty(specialty)
                .preferredShift(Shift.EVENING) // No matching slot
                .status(RequestStatus.QUEUED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .priorityScore(30)
                .build();

        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(new ArrayList<>(Arrays.asList(noMatchRequest)));

        // Act
        Map<String, Object> result = schedulerService.previewScheduling(1L, 1L);

        // Assert
        assertNotNull(result.get("slot"), "Result should contain slot info");
        assertNotNull(result.get("request"), "Result should contain request info");
        assertEquals("PRIORITY_MATCH", result.get("matchType"), "Should be priority match");

        Map<String, Object> slotInfo = (Map<String, Object>) result.get("slot");
        assertEquals(1L, slotInfo.get("id"), "Should be slot1");

        Map<String, Object> requestInfo = (Map<String, Object>) result.get("request");
        assertEquals(3L, requestInfo.get("id"), "Should be noMatchRequest");
    }

    @Test
    public void testPreviewSchedulingWithNoSlots() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(Collections.emptyList());

        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(new ArrayList<>(Arrays.asList(request1)));

        // Act & Assert
        assertThrows(BusinessException.class, () -> schedulerService.previewScheduling(1L, 1L),
                "Should throw BusinessException when no slots available");
    }

    @Test
    public void testPreviewSchedulingWithNoRequests() {
        // Arrange
        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any())).thenReturn(List.of(slot1));

        when(requestRepository.findQueueByUnitAndSpecialty(1L, 1L, RequestStatus.QUEUED))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(BusinessException.class, () -> schedulerService.previewScheduling(1L, 1L),
                "Should throw BusinessException when no requests in queue");
    }

    @Test
    public void testHealthUnitNotFound() {
        // Arrange
        when(healthUnitRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> schedulerService.processScheduling(999L, 1L),
                "Should throw NotFoundException when health unit not found");
    }

    @Test
    public void testSpecialtyNotFound() {
        // Arrange
        when(specialtyRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> schedulerService.processScheduling(1L, 999L),
                "Should throw NotFoundException when specialty not found");
    }
}
