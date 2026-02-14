package br.com.susfila.config;

import br.com.susfila.domain.entity.*;
import br.com.susfila.domain.enums.EventType;
import br.com.susfila.domain.enums.Shift;
import br.com.susfila.domain.enums.SlotStatus;
import br.com.susfila.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedData(
            HealthUnitRepository healthUnitRepository,
            SpecialtyRepository specialtyRepository,
            PatientRepository patientRepository,
            AppointmentSlotRepository slotRepository,
            EventLogRepository eventLogRepository) {
        
        return args -> {
            // Create health unit
            HealthUnitEntity healthUnit = HealthUnitEntity.builder()
                    .name("UBS Centro")
                    .city("São Paulo")
                    .state("SP")
                    .build();
            healthUnit = healthUnitRepository.save(healthUnit);
            
            // Create specialties
            SpecialtyEntity clinicalSpecialty = SpecialtyEntity.builder()
                    .name("Clínico Geral")
                    .build();
            clinicalSpecialty = specialtyRepository.save(clinicalSpecialty);
            
            SpecialtyEntity cardioSpecialty = SpecialtyEntity.builder()
                    .name("Cardiologia")
                    .build();
            cardioSpecialty = specialtyRepository.save(cardioSpecialty);
            
            // Create patients with variations
            PatientEntity patient1 = PatientEntity.builder()
                    .name("Maria da Silva")
                    .cpf("12345678901")
                    .birthDate(LocalDate.of(1950, 5, 15)) // Elderly
                    .phone("(11) 98765-4321")
                    .pregnant(false)
                    .comorbidity(true) // With comorbidity
                    .createdAt(Instant.now())
                    .build();
            patientRepository.save(patient1);
            
            PatientEntity patient2 = PatientEntity.builder()
                    .name("João Oliveira")
                    .cpf("23456789012")
                    .birthDate(LocalDate.of(1980, 8, 20))
                    .phone("(11) 91234-5678")
                    .pregnant(false)
                    .comorbidity(false)
                    .createdAt(Instant.now())
                    .build();
            patientRepository.save(patient2);
            
            PatientEntity patient3 = PatientEntity.builder()
                    .name("Ana Souza")
                    .cpf("34567890123")
                    .birthDate(LocalDate.of(1990, 3, 10))
                    .phone("(11) 92345-6789")
                    .pregnant(true) // Pregnant
                    .comorbidity(false)
                    .createdAt(Instant.now())
                    .build();
            patientRepository.save(patient3);
            
            PatientEntity patient4 = PatientEntity.builder()
                    .name("Carlos Santos")
                    .cpf("45678901234")
                    .birthDate(LocalDate.of(1945, 11, 5)) // Elderly
                    .phone("(11) 93456-7890")
                    .pregnant(false)
                    .comorbidity(true) // With comorbidity
                    .createdAt(Instant.now().minus(10, ChronoUnit.DAYS)) // Created 10 days ago
                    .build();
            patientRepository.save(patient4);
            
            PatientEntity patient5 = PatientEntity.builder()
                    .name("Juliana Lima")
                    .cpf("56789012345")
                    .birthDate(LocalDate.of(1985, 7, 25))
                    .phone("(11) 94567-8901")
                    .pregnant(true) // Pregnant
                    .comorbidity(true) // With comorbidity
                    .createdAt(Instant.now())
                    .build();
            patientRepository.save(patient5);
            
            PatientEntity patient6 = PatientEntity.builder()
                    .name("Roberto Alves")
                    .cpf("67890123456")
                    .birthDate(LocalDate.of(1975, 2, 18))
                    .phone("(11) 95678-9012")
                    .pregnant(false)
                    .comorbidity(false)
                    .createdAt(Instant.now().minus(5, ChronoUnit.DAYS)) // Created 5 days ago
                    .build();
            patientRepository.save(patient6);
            
            // Create slots for Clínico Geral (one morning, one afternoon)
            LocalDate today = LocalDate.now();
            
            AppointmentSlotEntity morningSlot = AppointmentSlotEntity.builder()
                    .unit(healthUnit)
                    .specialty(clinicalSpecialty)
                    .date(today)
                    .startTime(LocalTime.of(9, 0))
                    .endTime(LocalTime.of(9, 30))
                    .shift(Shift.MORNING)
                    .status(SlotStatus.AVAILABLE)
                    .createdAt(Instant.now())
                    .build();
            slotRepository.save(morningSlot);
            
            // Log event for morning slot creation
            EventLogEntity morningSlotEvent = EventLogEntity.builder()
                    .entityType("SLOT")
                    .entityId(morningSlot.getId().toString())
                    .eventType(EventType.SLOT_CREATED)
                    .createdAt(Instant.now())
                    .detailsJson("{\"unitId\":" + healthUnit.getId() + 
                                ",\"specialtyId\":" + clinicalSpecialty.getId() + 
                                ",\"date\":\"" + today + 
                                "\",\"shift\":\"MORNING\"}")
                    .build();
            eventLogRepository.save(morningSlotEvent);
            
            AppointmentSlotEntity afternoonSlot = AppointmentSlotEntity.builder()
                    .unit(healthUnit)
                    .specialty(clinicalSpecialty)
                    .date(today)
                    .startTime(LocalTime.of(14, 0))
                    .endTime(LocalTime.of(14, 30))
                    .shift(Shift.AFTERNOON)
                    .status(SlotStatus.AVAILABLE)
                    .createdAt(Instant.now())
                    .build();
            slotRepository.save(afternoonSlot);
            
            // Log event for afternoon slot creation
            EventLogEntity afternoonSlotEvent = EventLogEntity.builder()
                    .entityType("SLOT")
                    .entityId(afternoonSlot.getId().toString())
                    .eventType(EventType.SLOT_CREATED)
                    .createdAt(Instant.now())
                    .detailsJson("{\"unitId\":" + healthUnit.getId() + 
                                ",\"specialtyId\":" + clinicalSpecialty.getId() + 
                                ",\"date\":\"" + today + 
                                "\",\"shift\":\"AFTERNOON\"}")
                    .build();
            eventLogRepository.save(afternoonSlotEvent);
            
            // No slots for Cardiologia (to force queue)
            
            System.out.println("Data seeding completed!");
        };
    }
}