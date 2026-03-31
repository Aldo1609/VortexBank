package com.aldob.authservice.repositories;

import com.aldob.authservice.entities.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {

    @Query(value = """
    SELECT * FROM outbox_events
    WHERE status = 'PENDING'
    OR (status = 'PROCESSING' AND processed_at < NOW() - INTERVAL '1 minute')
    FOR UPDATE SKIP LOCKED
    LIMIT 10
    """, nativeQuery = true)
    List<OutboxEvent> findBatchForProcessing();

    long deleteByStatusAndCreatedAtBefore(String status, LocalDateTime date);

}
