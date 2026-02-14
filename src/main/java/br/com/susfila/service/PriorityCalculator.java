package br.com.susfila.service;

import br.com.susfila.domain.entity.PatientEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for calculating priority scores
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PriorityCalculator {

    /**
     * Calculate the priority score for a patient
     * 
     * score = (idade >= 60 ? +30 : 0)
     *       + (pregnant == true ? +25 : 0)
     *       + (comorbidity == true ? +20 : 0)
     *       + (diasEmEspera * 1)
     * 
     * @param patient the patient
     * @param createdAt when the request was created
     * @return the priority score
     */
    public static int calculateScore(PatientEntity patient, Instant createdAt) {
        int score = 0;
        
        // Age points (30 points if 60 or older)
        if (patient.getAge() >= 60) {
            score += 30;
        }
        
        // Pregnancy points (25 points)
        if (patient.isPregnant()) {
            score += 25;
        }
        
        // Comorbidity points (20 points)
        if (patient.isComorbidity()) {
            score += 20;
        }
        
        // Waiting days points (1 point per day)
        long daysWaiting = getDaysWaiting(createdAt);
        score += daysWaiting;
        
        return score;
    }
    
    /**
     * Calculate the number of days waiting
     * 
     * @param createdAt when the request was created
     * @return the number of days waiting
     */
    public static long getDaysWaiting(Instant createdAt) {
        return Math.max(0, ChronoUnit.DAYS.between(createdAt, Instant.now()));
    }
    
    /**
     * Generate a justification text for the priority score
     * 
     * @param patient the patient
     * @param createdAt when the request was created
     * @return the justification text
     */
    public static String generateJustification(PatientEntity patient, Instant createdAt) {
        StringBuilder justification = new StringBuilder();
        int total = 0;
        
        // Age justification
        if (patient.getAge() >= 60) {
            justification.append("Idoso +30");
            total += 30;
        }
        
        // Pregnancy justification
        if (patient.isPregnant()) {
            if (justification.length() > 0) {
                justification.append(", ");
            }
            justification.append("Gestante +25");
            total += 25;
        }
        
        // Comorbidity justification
        if (patient.isComorbidity()) {
            if (justification.length() > 0) {
                justification.append(", ");
            }
            justification.append("Comorbidade +20");
            total += 20;
        }
        
        // Waiting days justification
        long daysWaiting = getDaysWaiting(createdAt);
        if (daysWaiting > 0) {
            if (justification.length() > 0) {
                justification.append(", ");
            }
            justification.append("Espera +").append(daysWaiting);
            total += daysWaiting;
        }
        
        // Total
        justification.append(" = ").append(total);
        
        return justification.toString();
    }
}