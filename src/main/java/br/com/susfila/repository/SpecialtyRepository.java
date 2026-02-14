package br.com.susfila.repository;

import br.com.susfila.domain.entity.SpecialtyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for managing SpecialtyEntity
 */
@Repository
public interface SpecialtyRepository extends JpaRepository<SpecialtyEntity, Long> {
    
    /**
     * Find a specialty by name (exact match)
     * 
     * @param name the name to search for
     * @return an Optional containing the specialty if found
     */
    Optional<SpecialtyEntity> findByName(String name);
    
    /**
     * Find a specialty by name containing the given string (case insensitive)
     * 
     * @param name the name to search for
     * @return an Optional containing the specialty if found
     */
    Optional<SpecialtyEntity> findByNameContainingIgnoreCase(String name);
    
    /**
     * Check if a specialty exists with the given name
     * 
     * @param name the name to check
     * @return true if a specialty exists with the given name, false otherwise
     */
    boolean existsByName(String name);
}