package com.pulsepass.eventservice.unit.domain.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventHistory;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.State;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class EventHistoryTest {

    @Test
    void constructor_creationArguments_setsFieldsAndLeavesIdNull() {
        var event = new Event();
        var status = new EventStatus(1L, "DRAFT", null);

        var history = new EventHistory("key", event, null, status, "{}");

        assertThat(history.getId()).isNull();
        assertThat(history.getEventHistoryKey()).isEqualTo("key");
        assertThat(history.getEvent()).isSameAs(event);
        assertThat(history.getOldStatus()).isNull();
        assertThat(history.getNewStatus()).isSameAs(status);
        assertThat(history.getHistoryData()).isEqualTo("{}");
        assertThat(history.getCreatedAt()).isNull();
    }

    @Test
    void constructor_allArgumentsAndSetters_roundTripValues() {
        var now = LocalDateTime.now();
        var oldStatus = new EventStatus(1L, "DRAFT", now);
        var newStatus = new EventStatus(2L, "PUBLISHED", now);
        var event = new Event();

        var history = new EventHistory(5L, "key", event, oldStatus, newStatus, "{}", now);

        assertThat(history.getId()).isEqualTo(5L);
        assertThat(history.getOldStatus()).isSameAs(oldStatus);
        assertThat(history.getCreatedAt()).isEqualTo(now);

        var empty = new EventHistory();
        empty.setId(1L);
        empty.setEventHistoryKey("k");
        empty.setEvent(event);
        empty.setOldStatus(oldStatus);
        empty.setNewStatus(newStatus);
        empty.setHistoryData("{\"a\":1}");
        empty.setCreatedAt(now);
        assertThat(empty.getId()).isEqualTo(1L);
        assertThat(empty.getEventHistoryKey()).isEqualTo("k");
        assertThat(empty.getEvent()).isSameAs(event);
        assertThat(empty.getNewStatus()).isSameAs(newStatus);
        assertThat(empty.getHistoryData()).isEqualTo("{\"a\":1}");
    }

    @Test
    void fromEvent_eventAndNullOldStatus_buildsHistoryWithCurrentStatusAndSnapshot() {
        var now = LocalDateTime.of(2026, 5, 6, 7, 8);
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", now, now);
        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", now, now);
        var status = new EventStatus(1L, "DRAFT", now);
        var event = new Event(
                "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena", "Main Street 1",
                "https://cdn.example.com/cover.png", LocalDateTime.of(2026, 12, 20, 21, 0), null,
                LocalDateTime.of(2026, 10, 1, 12, 0), status);

        var history = EventHistory.fromEvent(event, null);

        assertThat(history.getEventHistoryKey()).hasSize(36);
        assertThat(history.getEvent()).isSameAs(event);
        assertThat(history.getOldStatus()).isNull();
        assertThat(history.getNewStatus()).isSameAs(status);
        assertThat(history.getHistoryData())
                .contains("\"event_key\":\"event-key\"")
                .contains("\"city_key\":\"city-key\"")
                .contains("\"starts_at\":\"2026-12-20T21:00:00Z\"")
                .contains("\"gates_open_at\":null")
                .contains("\"event_status\":\"DRAFT\"");
    }
}
