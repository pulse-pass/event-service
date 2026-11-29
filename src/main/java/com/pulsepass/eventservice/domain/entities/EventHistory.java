package com.pulsepass.eventservice.domain.entities;

import com.pulsepass.eventservice.common.JsonHandlers;
import java.time.LocalDateTime;
import java.util.UUID;

public class EventHistory {

    private Long id;
    private String eventHistoryKey;
    private Event event;
    private EventStatus oldStatus;
    private EventStatus newStatus;
    private String historyData;
    private LocalDateTime createdAt;

    public EventHistory() {
    }

    public EventHistory(
            String eventHistoryKey,
            Event event,
            EventStatus oldStatus,
            EventStatus newStatus,
            String historyData
    ) {
        this.eventHistoryKey = eventHistoryKey;
        this.event = event;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.historyData = historyData;
    }

    public EventHistory(
            Long id,
            String eventHistoryKey,
            Event event,
            EventStatus oldStatus,
            EventStatus newStatus,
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

    public static EventHistory fromEvent(Event event, EventStatus oldStatus) {
        return new EventHistory(
                UUID.randomUUID().toString(),
                event,
                oldStatus,
                event.getEventStatus(),
                JsonHandlers.toJson(event.toHistoryData())
        );
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventHistoryKey() {
        return this.eventHistoryKey;
    }

    public void setEventHistoryKey(String eventHistoryKey) {
        this.eventHistoryKey = eventHistoryKey;
    }

    public Event getEvent() {
        return this.event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public EventStatus getOldStatus() {
        return this.oldStatus;
    }

    public void setOldStatus(EventStatus oldStatus) {
        this.oldStatus = oldStatus;
    }

    public EventStatus getNewStatus() {
        return this.newStatus;
    }

    public void setNewStatus(EventStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getHistoryData() {
        return this.historyData;
    }

    public void setHistoryData(String historyData) {
        this.historyData = historyData;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
