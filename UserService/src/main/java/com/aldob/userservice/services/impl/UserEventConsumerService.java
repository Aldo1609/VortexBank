package com.aldob.userservice.services.impl;

import com.aldob.userservice.dtos.UserCreatedEventDto;
import com.aldob.userservice.entities.ProcessedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.aldob.userservice.mappers.UserMapper;
import com.aldob.userservice.repositories.ProcessedEventRepository;
import com.aldob.userservice.repositories.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
public class UserEventConsumerService {

    private final ProcessedEventRepository processedEventRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "user-created", groupId = "user-group")
    @Transactional(readOnly = true)
    public void consume(String payload) {
        UserCreatedEventDto event = parsePayload(payload);

        log.info("Received UserCreatedEventDto eventId={}, userId={}", event.getEventId(), event.getId());

        if (processedEventRepository.existsById(event.getEventId())) {
            log.info("Skipping already processed event eventId={}", event.getEventId());
            return;
        }

        userRepository.save(userMapper.userCreatedEventDtoToEntity(event));
        processedEventRepository.save(new ProcessedEvent(event.getEventId()));

        log.info("Processed UserCreatedEventDto eventId={}, userId={}", event.getEventId(), event.getId());
    }

    private UserCreatedEventDto parsePayload(String payload) {
        try {
            if (payload != null && payload.startsWith("\"") && payload.endsWith("\"")) {
                String innerJson = objectMapper.readValue(payload, String.class);
                return objectMapper.readValue(innerJson, UserCreatedEventDto.class);
            }

            return objectMapper.readValue(payload, UserCreatedEventDto.class);
        } catch (JsonProcessingException ex) {
            log.error("Invalid user-created payload: {}", payload, ex);
            throw new IllegalArgumentException("No se pudo deserializar el evento user-created", ex);
        }
    }
}
