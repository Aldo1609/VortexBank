package com.aldob.authservice.mappers;

import com.aldob.authservice.dtos.UserCreatedEventDto;
import com.aldob.authservice.entities.OutboxEvent;
import com.aldob.authservice.entities.User;
import com.aldob.authservice.exceptions.custom.SerializingException;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@AllArgsConstructor
public class OutboxEventMapper {

    private final ObjectMapper objectMapper;

    public OutboxEvent userCreated(User user) {
        try {
            UUID eventId = UUID.randomUUID();

            UserCreatedEventDto payload = new UserCreatedEventDto(
                    eventId,
                    user.getId(),
                    user.getEmail(),
                    user.getFullName()
            );

            OutboxEvent event = new OutboxEvent();
            event.setId(eventId);
            event.setEventType("UserCreated");
            event.setPayload(objectMapper.writeValueAsString(payload));
            event.setStatus("PENDING");
            event.setCreatedAt(LocalDateTime.now());
            return event;
        } catch (Exception e) {
            throw new SerializingException("Error serializing event", e);
        }
    }
}
