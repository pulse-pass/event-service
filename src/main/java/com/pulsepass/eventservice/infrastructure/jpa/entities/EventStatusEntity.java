package com.pulsepass.eventservice.infrastructure.jpa.entities;

import com.pulsepass.eventservice.domain.entities.EventStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_status")
public class EventStatusEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enumerator", nullable = false, unique = true, length = 50)
    private String enumerator;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public EventStatusEntity() {
    }

    public EventStatusEntity(Long id, String enumerator, LocalDateTime createdAt) {
        this.id = id;
        this.enumerator = enumerator;
        this.createdAt = createdAt;
    }

    public static EventStatusEntity fromDomain(EventStatus domain) {
        return new EventStatusEntity(domain.getId(), domain.getEnumerator(), domain.getCreatedAt());
    }

    public EventStatus toDomain() {
        return new EventStatus(this.id, this.enumerator, this.createdAt);
    }
}
