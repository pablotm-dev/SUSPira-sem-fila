package br.com.susfila.service;

import br.com.susfila.domain.entity.*;
import br.com.susfila.domain.enums.RequestStatus;
import br.com.susfila.domain.enums.Shift;
import br.com.susfila.domain.enums.SlotStatus;
import br.com.susfila.dto.AppointmentRequestRequestDTO;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AppointmentRequestServiceTest {

    @Mock
    private AppointmentRequestRepository requestRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private HealthUnitRepository healthUnitRepository;

    @Mock
    private SpecialtyRepository specialtyRepository;

    @Mock
    private AppointmentSlotRepository slotRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private EventLogService eventLogService;

    @InjectMocks
    private AppointmentRequestService requestService;

    private PatientEntity patient;
    private HealthUnitEntity healthUnit;
    private SpecialtyEntity specialty;
    private AppointmentSlotEntity availableSlot;
    private AppointmentRequestRequestDTO requestDTO;

    @BeforeEach
    public void setup() {
        // Setup test data
        patient = PatientEntity.builder()
                .id(1L)
                .name("Test Patient")
                .cpf("12345678901")
                .birthDate(LocalDate.of(1980, 1, 1))
                .build();

        healthUnit = HealthUnitEntity.builder()
                .id(1L)
                .name("Test Unit")
                .build();

        specialty = SpecialtyEntity.builder()
                .id(1L)
                .name("Test Specialty")
                .build();

        availableSlot = AppointmentSlotEntity.builder()
                .id(1L)
                .unit(healthUnit)
                .specialty(specialty)
                .date(LocalDate.now())
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(9, 30))
                .shift(Shift.MORNING)
                .status(SlotStatus.AVAILABLE)
                .build();

        requestDTO = new AppointmentRequestRequestDTO();
        requestDTO.setPatientId(1L);
        requestDTO.setUnitId(1L);
        requestDTO.setSpecialtyId(1L);
        requestDTO.setPreferredShift(Shift.MORNING);

        // Setup repository mocks
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(healthUnitRepository.findById(1L)).thenReturn(Optional.of(healthUnit));
        when(specialtyRepository.findById(1L)).thenReturn(Optional.of(specialty));
    }

    @Test
    public void testImmediateScheduling() {
        // Arrange
        when(requestRepository.save(any(AppointmentRequestEntity.class))).thenAnswer(invocation -> {
            AppointmentRequestEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndShiftAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any(), any())).thenReturn(List.of(availableSlot));

        when(appointmentRepository.save(any(AppointmentEntity.class))).thenAnswer(invocation -> {
            AppointmentEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        // Act
        AppointmentRequestEntity result = requestService.createRequest(requestDTO);

        // Assert
        assertEquals(RequestStatus.SCHEDULED, result.getStatus(), "Request should be scheduled immediately");
        verify(slotRepository).save(any(AppointmentSlotEntity.class));
        verify(appointmentRepository).save(any(AppointmentEntity.class));
        verify(eventLogService).logRequestCreated(anyLong(), anyLong(), anyLong(), anyLong(), anyInt());
        verify(eventLogService).logAppointmentScheduled(anyLong(), anyLong(), anyLong(), anyInt());
    }

    @Test
    public void testQueueWhenNoSlotsAvailable() {
        // Arrange
        when(requestRepository.save(any(AppointmentRequestEntity.class))).thenAnswer(invocation -> {
            AppointmentRequestEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        when(slotRepository.findByUnitAndSpecialtyAndDateGreaterThanEqualAndShiftAndStatusOrderByDateAscStartTimeAsc(
                any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());

        // Act
        AppointmentRequestEntity result = requestService.createRequest(requestDTO);

        // Assert
        assertEquals(RequestStatus.QUEUED, result.getStatus(), "Request should be queued when no slots available");
        verify(eventLogService).logRequestCreated(anyLong(), anyLong(), anyLong(), anyLong(), anyInt());
        verify(eventLogService).logRequestQueued(anyLong(), anyLong(), anyLong(), anyLong(), anyInt(), anyString());
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    public void testCancelQueuedRequest() {
        // Arrange
        AppointmentRequestEntity queuedRequest = AppointmentRequestEntity.builder()
                .id(1L)
                .patient(patient)
                .unit(healthUnit)
                .specialty(specialty)
                .status(RequestStatus.QUEUED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .build();

        when(requestRepository.findById(1L)).thenReturn(Optional.of(queuedRequest));
        when(requestRepository.save(any(AppointmentRequestEntity.class))).thenReturn(queuedRequest);

        // Act
        AppointmentRequestEntity result = requestService.cancelRequest(1L);

        // Assert
        assertEquals(RequestStatus.CANCELED, result.getStatus(), "Request should be canceled");
        verify(eventLogService).logCanceled(eq("REQUEST"), eq("1"), anyString());
        verify(appointmentRepository, never()).findByRequest(any());
    }

    @Test
    public void testCancelScheduledRequest() {
        // Arrange
        AppointmentRequestEntity scheduledRequest = AppointmentRequestEntity.builder()
                .id(1L)
                .patient(patient)
                .unit(healthUnit)
                .specialty(specialty)
                .status(RequestStatus.SCHEDULED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .build();

        AppointmentEntity appointment = AppointmentEntity.builder()
                .id(1L)
                .request(scheduledRequest)
                .slot(availableSlot)
                .build();

        when(requestRepository.findById(1L)).thenReturn(Optional.of(scheduledRequest));
        when(requestRepository.save(any(AppointmentRequestEntity.class))).thenReturn(scheduledRequest);
        when(appointmentRepository.findByRequest(scheduledRequest)).thenReturn(Optional.of(appointment));

        // Act
        AppointmentRequestEntity result = requestService.cancelRequest(1L);

        // Assert
        assertEquals(RequestStatus.CANCELED, result.getStatus(), "Request should be canceled");
        verify(eventLogService).logCanceled(eq("REQUEST"), eq("1"), anyString());
        verify(eventLogService).logCanceled(eq("APPOINTMENT"), eq("1"), anyString());
        verify(appointmentRepository).findByRequest(scheduledRequest);
        verify(appointmentRepository).save(any(AppointmentEntity.class));
        verify(slotRepository).save(any(AppointmentSlotEntity.class));
    }

    @Test
    public void testCancelAlreadyCanceledRequest() {
        // Arrange
        AppointmentRequestEntity canceledRequest = AppointmentRequestEntity.builder()
                .id(1L)
                .patient(patient)
                .unit(healthUnit)
                .specialty(specialty)
                .status(RequestStatus.CANCELED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .build();

        when(requestRepository.findById(1L)).thenReturn(Optional.of(canceledRequest));

        // Act & Assert
        assertThrows(BusinessException.class, () -> requestService.cancelRequest(1L),
                "Should throw BusinessException when canceling an already canceled request");
    }

    @Test
    public void testGetRequestById() {
        // Arrange
        AppointmentRequestEntity request = AppointmentRequestEntity.builder()
                .id(1L)
                .patient(patient)
                .unit(healthUnit)
                .specialty(specialty)
                .status(RequestStatus.QUEUED)
                .createdAt(Instant.now())
                .lastStatusAt(Instant.now())
                .build();

        when(requestRepository.findById(1L)).thenReturn(Optional.of(request));

        // Act
        AppointmentRequestEntity result = requestService.getRequestById(1L);

        // Assert
        assertNotNull(result, "Should return a request");
        assertEquals(1L, result.getId(), "Should return the correct request");
    }

    @Test
    public void testGetRequestByIdNotFound() {
        // Arrange
        when(requestRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> requestService.getRequestById(1L),
                "Should throw NotFoundException when request not found");
    }
}
