package com.aldob.authservice.services;

import com.aldob.authservice.entities.OutboxEvent;
import com.aldob.authservice.repositories.OutboxRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class OutboxPublisherService {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final String USER_CREATED_TOPIC = "user-created";

    @Scheduled(fixedRate = 5000)
    public void publishEvents() {
        List<OutboxEvent> events = outboxRepository.findBatchForProcessing();

        for (OutboxEvent event : events) {
            processSingleEvent(event.getId());
        }
    }

    @Scheduled(fixedRate = 600000)
    @Transactional
    public void cleanOldSentEvents() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(1);
        long deleted = outboxRepository.deleteByStatusAndCreatedAtBefore("SENT", threshold);
        log.info("Deleted {} old SENT events", deleted);
    }

    @Transactional
    public void processSingleEvent(UUID eventId) {
        OutboxEvent event = outboxRepository.findById(eventId).orElse(null);

        if (event == null) {
            log.warn("Event not found id={}", eventId);
            return;
        }

        try {
            log.info("Processing event id={}", event.getId());

            event.setStatus("PROCESSING");
            event.setProcessedAt(LocalDateTime.now());
            outboxRepository.saveAndFlush(event);

            kafkaTemplate.send(USER_CREATED_TOPIC, event.getPayload()).get();

            event.setStatus("SENT");
            outboxRepository.save(event);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted for event id={}", event.getId(), e);
            event.setStatus("PENDING");
            outboxRepository.save(event);
        } catch (Exception e) {
            log.error("Error processing event id={}", event.getId(), e);
            event.setStatus("PENDING");
            outboxRepository.save(event);
        }
    }

}
