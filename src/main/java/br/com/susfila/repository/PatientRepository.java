package br.com.susfila.repository;

import br.com.susfila.domain.entity.PatientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for managing PatientEntity
 */
@Repository
public interface PatientRepository extends JpaRepository<PatientEntity, Long> {
    
    /**
     * Find a patient by CPF
     * 
     * @param cpf the CPF to search for
     * @return an Optional containing the patient if found
     */
    Optional<PatientEntity> findByCpf(String cpf);
    
    /**
     * Check if a patient exists with the given CPF
     * 
     * @param cpf the CPF to check
     * @return true if a patient exists with the given CPF, false otherwise
     */
    boolean existsByCpf(String cpf);
}