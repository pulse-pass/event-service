package com.pulsepass.eventservice.infrastructure.jpa.entities;

import com.pulsepass.eventservice.domain.entities.EventHistory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_history")
public class EventHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_history_key", nullable = false, unique = true, length = 36)
    private String eventHistoryKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private EventEntity event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "old_status_id")
    private EventStatusEntity oldStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_status_id", nullable = false)
    private EventStatusEntity newStatus;

    @Column(name = "history_data", nullable = false, columnDefinition = "json")
    private String historyData;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public EventHistoryEntity() {
    }

    public EventHistoryEntity(
            Long id,
            String eventHistoryKey,
            EventEntity event,
            EventStatusEntity oldStatus,
            EventStatusEntity newStatus,
            String historyData,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.eventHistoryKey = eventHistoryKey;
        this.event = event;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.historyData = historyData;
        this.createdAt = createdAt;
    }

    public static EventHistoryEntity fromDomain(EventHistory domain) {
        var oldStatus = domain.getOldStatus();
        return new EventHistoryEntity(
                domain.getId(),
                domain.getEventHistoryKey(),
                EventEntity.fromDomain(domain.getEvent()),
                oldStatus == null ? null : EventStatusEntity.fromDomain(oldStatus),
                EventStatusEntity.fromDomain(domain.getNewStatus()),
                domain.getHistoryData(),
                domain.getCreatedAt()
        );
    }

    public EventHistory toDomain() {
        return new EventHistory(
                this.id,
                this.eventHistoryKey,
                this.event.toDomain(),
                this.oldStatus == null ? null : this.oldStatus.toDomain(),
                this.newStatus.toDomain(),
                this.historyData,
                this.createdAt
        );
    }
}
