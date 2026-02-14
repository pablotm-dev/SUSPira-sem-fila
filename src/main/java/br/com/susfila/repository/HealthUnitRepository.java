package br.com.susfila.repository;

import br.com.susfila.domain.entity.HealthUnitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for managing HealthUnitEntity
 */
@Repository
public interface HealthUnitRepository extends JpaRepository<HealthUnitEntity, Long> {
    
    /**
     * Find health units by city
     * 
     * @param city the city to search for
     * @return a list of health units in the given city
     */
    List<HealthUnitEntity> findByCity(String city);
    
    /**
     * Find health units by state
     * 
     * @param state the state to search for
     * @return a list of health units in the given state
     */
    List<HealthUnitEntity> findByState(String state);
    
    /**
     * Find health units by name containing the given string (case insensitive)
     * 
     * @param name the name to search for
     * @return a list of health units with names containing the given string
     */
    List<HealthUnitEntity> findByNameContainingIgnoreCase(String name);
}