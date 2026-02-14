package br.com.susfila.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for patient creation/update requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientRequestDTO {

    @NotBlank(message = "Name is required")
    @Schema(description = "Patient's full name", example = "Maria da Silva")
    private String name;

    @NotBlank(message = "CPF is required")
    @Pattern(regexp = "\\d{11}", message = "CPF must be 11 digits")
    @Schema(description = "Patient's CPF (11 digits, numbers only)", example = "12345678901")
    private String cpf;

    @NotNull(message = "Birth date is required")
    @Past(message = "Birth date must be in the past")
    @Schema(description = "Patient's birth date", example = "1980-05-15")
    private LocalDate birthDate;

    @NotBlank(message = "Phone is required")
    @Schema(description = "Patient's phone number", example = "(11) 98765-4321")
    private String phone;

    @Schema(description = "Indicates if the patient is pregnant", example = "false")
    private boolean pregnant;

    @Schema(description = "Indicates if the patient has any comorbidity", example = "false")
    private boolean comorbidity;
}