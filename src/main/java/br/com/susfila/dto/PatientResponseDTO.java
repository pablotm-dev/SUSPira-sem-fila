package br.com.susfila.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * DTO for patient responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponseDTO {

    @Schema(description = "Patient's ID", example = "1")
    private Long id;

    @Schema(description = "Patient's full name", example = "Maria da Silva")
    private String name;

    @Schema(description = "Patient's CPF", example = "12345678901")
    private String cpf;

    @Schema(description = "Patient's birth date", example = "1980-05-15")
    private LocalDate birthDate;

    @Schema(description = "Patient's age in years", example = "43")
    private int age;

    @Schema(description = "Patient's phone number", example = "(11) 98765-4321")
    private String phone;

    @Schema(description = "Indicates if the patient is pregnant", example = "false")
    private boolean pregnant;

    @Schema(description = "Indicates if the patient has any comorbidity", example = "false")
    private boolean comorbidity;

    @Schema(description = "When the patient was registered", example = "2023-10-15T14:30:00Z")
    private Instant createdAt;
}