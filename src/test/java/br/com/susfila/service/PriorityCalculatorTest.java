package br.com.susfila.service;

import br.com.susfila.domain.entity.AppointmentRequestEntity;
import br.com.susfila.domain.entity.PatientEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class PriorityCalculatorTest {

    @Test
    public void testScoreCalculation() {
        // Arrange
        PatientEntity elderly = createPatient(65, false, false);
        PatientEntity pregnant = createPatient(30, true, false);
        PatientEntity withComorbidity = createPatient(40, false, true);
        PatientEntity normal = createPatient(35, false, false);

        Instant now = Instant.now();
        Instant tenDaysAgo = now.minus(10, ChronoUnit.DAYS);

        // Act
        int elderlyScore = PriorityCalculator.calculateScore(elderly, now);
        int pregnantScore = PriorityCalculator.calculateScore(pregnant, now);
        int comorbidityScore = PriorityCalculator.calculateScore(withComorbidity, now);
        int normalScore = PriorityCalculator.calculateScore(normal, now);
        int waitingScore = PriorityCalculator.calculateScore(normal, tenDaysAgo);

        // Assert
        assertEquals(30, elderlyScore, "Elderly should get +30 points");
        assertEquals(25, pregnantScore, "Pregnant should get +25 points");
        assertEquals(20, comorbidityScore, "Comorbidity should get +20 points");
        assertEquals(0, normalScore, "Normal patient should get 0 points");
        assertEquals(10, waitingScore, "Patient waiting 10 days should get +10 points");
    }

    @Test
    public void testCombinedScoreCalculation() {
        // Arrange
        PatientEntity elderlyWithComorbidity = createPatient(65, false, true);
        PatientEntity pregnantWithComorbidity = createPatient(30, true, true);
        PatientEntity elderlyPregnantWithComorbidity = createPatient(65, true, true);

        Instant now = Instant.now();
        Instant fiveDaysAgo = now.minus(5, ChronoUnit.DAYS);

        // Act
        int elderlyWithComorbidityScore = PriorityCalculator.calculateScore(elderlyWithComorbidity, now);
        int pregnantWithComorbidityScore = PriorityCalculator.calculateScore(pregnantWithComorbidity, now);
        int elderlyPregnantWithComorbidityScore = PriorityCalculator.calculateScore(elderlyPregnantWithComorbidity, now);
        int elderlyWithComorbidityWaitingScore = PriorityCalculator.calculateScore(elderlyWithComorbidity, fiveDaysAgo);

        // Assert
        assertEquals(50, elderlyWithComorbidityScore, "Elderly with comorbidity should get +50 points");
        assertEquals(45, pregnantWithComorbidityScore, "Pregnant with comorbidity should get +45 points");
        assertEquals(75, elderlyPregnantWithComorbidityScore, "Elderly pregnant with comorbidity should get +75 points");
        assertEquals(55, elderlyWithComorbidityWaitingScore, "Elderly with comorbidity waiting 5 days should get +55 points");
    }

    @Test
    public void testDaysWaitingCalculation() {
        // Arrange
        Instant now = Instant.now();
        Instant oneDayAgo = now.minus(1, ChronoUnit.DAYS);
        Instant fiveDaysAgo = now.minus(5, ChronoUnit.DAYS);
        Instant tenDaysAgo = now.minus(10, ChronoUnit.DAYS);

        // Act
        long zeroDays = PriorityCalculator.getDaysWaiting(now);
        long oneDay = PriorityCalculator.getDaysWaiting(oneDayAgo);
        long fiveDays = PriorityCalculator.getDaysWaiting(fiveDaysAgo);
        long tenDays = PriorityCalculator.getDaysWaiting(tenDaysAgo);

        // Assert
        assertEquals(0, zeroDays, "Same day should be 0 days waiting");
        assertEquals(1, oneDay, "One day ago should be 1 day waiting");
        assertEquals(5, fiveDays, "Five days ago should be 5 days waiting");
        assertEquals(10, tenDays, "Ten days ago should be 10 days waiting");
    }

    @Test
    public void testJustificationGeneration() {
        // Arrange
        PatientEntity elderly = createPatient(65, false, false);
        PatientEntity pregnantWithComorbidity = createPatient(30, true, true);
        PatientEntity normal = createPatient(35, false, false);

        Instant now = Instant.now();
        Instant fiveDaysAgo = now.minus(5, ChronoUnit.DAYS);

        // Act
        String elderlyJustification = PriorityCalculator.generateJustification(elderly, now);
        String pregnantWithComorbidityJustification = PriorityCalculator.generateJustification(pregnantWithComorbidity, now);
        String normalWithWaitingJustification = PriorityCalculator.generateJustification(normal, fiveDaysAgo);

        // Assert
        assertTrue(elderlyJustification.contains("Idoso +30"), "Justification should mention elderly bonus");
        assertTrue(pregnantWithComorbidityJustification.contains("Gestante +25"), "Justification should mention pregnancy bonus");
        assertTrue(pregnantWithComorbidityJustification.contains("Comorbidade +20"), "Justification should mention comorbidity bonus");
        assertTrue(normalWithWaitingJustification.contains("Espera +5"), "Justification should mention waiting days");

        assertTrue(elderlyJustification.contains("= 30"), "Justification should show correct total");
        assertTrue(pregnantWithComorbidityJustification.contains("= 45"), "Justification should show correct total");
        assertTrue(normalWithWaitingJustification.contains("= 5"), "Justification should show correct total");
    }

    @Test
    public void testQueueOrdering() {
        // Arrange - Create mock requests with different priorities
        MockRequest highPriority = new MockRequest(createPatient(65, true, true), Instant.now().minus(10, ChronoUnit.DAYS), 85);
        MockRequest mediumPriority1 = new MockRequest(createPatient(65, false, true), Instant.now().minus(5, ChronoUnit.DAYS), 55);
        MockRequest mediumPriority2 = new MockRequest(createPatient(40, true, true), Instant.now().minus(15, ChronoUnit.DAYS), 60);
        MockRequest lowPriority = new MockRequest(createPatient(35, false, false), Instant.now().minus(5, ChronoUnit.DAYS), 5);

        List<MockRequest> unsortedRequests = Arrays.asList(lowPriority, mediumPriority1, highPriority, mediumPriority2);

        // Act - Sort by priority (score, days waiting, age, createdAt)
        List<MockRequest> sortedRequests = unsortedRequests.stream()
                .sorted((r1, r2) -> {
                    // First by score
                    int scoreComparison = Integer.compare(r2.getPriorityScore(), r1.getPriorityScore());
                    if (scoreComparison != 0) return scoreComparison;

                    // Then by days waiting
                    long days1 = PriorityCalculator.getDaysWaiting(r1.getCreatedAt());
                    long days2 = PriorityCalculator.getDaysWaiting(r2.getCreatedAt());
                    int daysComparison = Long.compare(days2, days1);
                    if (daysComparison != 0) return daysComparison;

                    // Then by age
                    int ageComparison = Integer.compare(r2.getPatient().getAge(), r1.getPatient().getAge());
                    if (ageComparison != 0) return ageComparison;

                    // Finally by createdAt
                    return r1.getCreatedAt().compareTo(r2.getCreatedAt());
                })
                .toList();

        // Assert
        assertEquals(highPriority, sortedRequests.get(0), "Highest priority should be first");
        assertEquals(mediumPriority2, sortedRequests.get(1), "Medium priority with more waiting days should be second");
        assertEquals(mediumPriority1, sortedRequests.get(2), "Medium priority with higher age should be third");
        assertEquals(lowPriority, sortedRequests.get(3), "Lowest priority should be last");
    }

    private PatientEntity createPatient(int age, boolean pregnant, boolean comorbidity) {
        LocalDate birthDate = LocalDate.now().minusYears(age);
        return PatientEntity.builder()
                .name("Test Patient")
                .cpf("12345678901")
                .birthDate(birthDate)
                .pregnant(pregnant)
                .comorbidity(comorbidity)
                .build();
    }

    // Mock class for testing queue ordering
    private static class MockRequest {
        private final PatientEntity patient;
        private final Instant createdAt;
        private final int priorityScore;

        public MockRequest(PatientEntity patient, Instant createdAt, int priorityScore) {
            this.patient = patient;
            this.createdAt = createdAt;
            this.priorityScore = priorityScore;
        }

        public PatientEntity getPatient() {
            return patient;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }

        public int getPriorityScore() {
            return priorityScore;
        }
    }
}
