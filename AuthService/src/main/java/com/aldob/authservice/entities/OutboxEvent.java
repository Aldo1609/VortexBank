package com.aldob.authservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OutboxEvent {

    @Id
    private UUID id;

    private String eventType;

    @Column(columnDefinition = "TEXT")
    private String payload;

    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
}


