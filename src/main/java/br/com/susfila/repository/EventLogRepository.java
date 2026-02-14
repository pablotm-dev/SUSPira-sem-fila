package br.com.susfila.repository;

import br.com.susfila.domain.entity.EventLogEntity;
import br.com.susfila.domain.enums.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for managing EventLogEntity
 */
@Repository
public interface EventLogRepository extends JpaRepository<EventLogEntity, Long> {

    /**
     * Find events by entity type and entity ID
     * 
     * @param entityType the entity type
     * @param entityId the entity ID
     * @return a list of events
     */
    List<EventLogEntity> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, String entityId);

    /**
     * Find events by entity type
     * 
     * @param entityType the entity type
     * @return a list of events
     */
    List<EventLogEntity> findByEntityTypeOrderByCreatedAtDesc(String entityType);

    /**
     * Find events by event type
     * 
     * @param eventType the event type
     * @return a list of events
     */
    List<EventLogEntity> findByEventTypeOrderByCreatedAtDesc(EventType eventType);

    /**
     * Find the most recent events
     * 
     * @param pageable pagination information
     * @return a list of events
     */
    @Query("SELECT e FROM EventLogEntity e ORDER BY e.createdAt DESC")
    List<EventLogEntity> findRecentEvents(Pageable pageable);

    /**
     * Find the most recent events (convenience method for the 50 most recent events)
     * 
     * @return a list of events
     */
    @Query(value = "SELECT * FROM event_logs ORDER BY created_at DESC LIMIT 50", nativeQuery = true)
    List<EventLogEntity> findRecent50Events();

    /**
     * Find events by entity type and event type
     * 
     * @param entityType the entity type
     * @param eventType the event type
     * @return a list of events
     */
    List<EventLogEntity> findByEntityTypeAndEventTypeOrderByCreatedAtDesc(String entityType, EventType eventType);
}
