package com.pulsepass.eventservice.unit.domain.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.State;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 5, 6, 7, 8);
    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 12, 20, 21, 0);
    private static final LocalDateTime GATES_OPEN_AT = LocalDateTime.of(2026, 12, 20, 19, 30);
    private static final LocalDateTime SALES_OPEN_AT = LocalDateTime.of(2026, 10, 1, 12, 0);

    private static City city() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", NOW, NOW);
        return new City(10L, "city-key", state, 4314902, "Porto Alegre", NOW, NOW);
    }

    @Test
    void constructor_creationArguments_setsFieldsAndLeavesIdNullAndNullTimestamps() {
        var city = city();
        var status = new EventStatus(1L, "DRAFT", NOW);

        var event = new Event(
                "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena", "Main Street 1",
                "https://cdn.example.com/cover.png", STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT, status);

        assertThat(event.getId()).isNull();
        assertThat(event.getEventKey()).isEqualTo("event-key");
        assertThat(event.getOrganizationKey()).isEqualTo("organization-key");
        assertThat(event.getCity()).isSameAs(city);
        assertThat(event.getName()).isEqualTo("Rock Night");
        assertThat(event.getDescription()).isEqualTo("A night of rock");
        assertThat(event.getVenueName()).isEqualTo("Arena");
        assertThat(event.getAddress()).isEqualTo("Main Street 1");
        assertThat(event.getCoverImageUrl()).isEqualTo("https://cdn.example.com/cover.png");
        assertThat(event.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(event.getGatesOpenAt()).isEqualTo(GATES_OPEN_AT);
        assertThat(event.getSalesOpenAt()).isEqualTo(SALES_OPEN_AT);
        assertThat(event.getEventStatus()).isSameAs(status);
        assertThat(event.getCreatedAt()).isNull();
        assertThat(event.getUpdatedAt()).isNull();
    }

    @Test
    void constructor_allArguments_setsFields() {
        var city = city();
        var status = new EventStatus(1L, "DRAFT", NOW);
        var updatedAt = NOW.plusDays(1);

        var event = new Event(
                5L, "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena",
                "Main Street 1", "https://cdn.example.com/cover.png", STARTS_AT, null, SALES_OPEN_AT, status,
                NOW, updatedAt);

        assertThat(event.getId()).isEqualTo(5L);
        assertThat(event.getGatesOpenAt()).isNull();
        assertThat(event.getCreatedAt()).isEqualTo(NOW);
        assertThat(event.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void setters_values_areReflectedByGetters() {
        var city = city();
        var status = new EventStatus(2L, "PUBLISHED", NOW);
        var event = new Event();

        event.setId(7L);
        event.setEventKey("k");
        event.setOrganizationKey("o");
        event.setCity(city);
        event.setName("n");
        event.setDescription("d");
        event.setVenueName("v");
        event.setAddress("a");
        event.setCoverImageUrl("https://c");
        event.setStartsAt(STARTS_AT);
        event.setGatesOpenAt(GATES_OPEN_AT);
        event.setSalesOpenAt(SALES_OPEN_AT);
        event.setEventStatus(status);
        event.setCreatedAt(NOW);
        event.setUpdatedAt(NOW);

        assertThat(event.getId()).isEqualTo(7L);
        assertThat(event.getEventKey()).isEqualTo("k");
        assertThat(event.getOrganizationKey()).isEqualTo("o");
        assertThat(event.getCity()).isSameAs(city);
        assertThat(event.getName()).isEqualTo("n");
        assertThat(event.getDescription()).isEqualTo("d");
        assertThat(event.getVenueName()).isEqualTo("v");
        assertThat(event.getAddress()).isEqualTo("a");
        assertThat(event.getCoverImageUrl()).isEqualTo("https://c");
        assertThat(event.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(event.getGatesOpenAt()).isEqualTo(GATES_OPEN_AT);
        assertThat(event.getSalesOpenAt()).isEqualTo(SALES_OPEN_AT);
        assertThat(event.getEventStatus()).isSameAs(status);
        assertThat(event.getCreatedAt()).isEqualTo(NOW);
        assertThat(event.getUpdatedAt()).isEqualTo(NOW);
    }

    @Test
    void toHistoryData_eventWithGates_returnsSnapshotInOrderWithUtcInstants() {
        var event = new Event(
                "event-key", "organization-key", city(), "Rock Night", "A night of rock", "Arena", "Main Street 1",
                "https://cdn.example.com/cover.png", STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT,
                new EventStatus(1L, "DRAFT", NOW));

        var data = event.toHistoryData();

        assertThat(List.copyOf(data.keySet())).containsExactly(
                "event_key", "organization_key", "city_key", "name", "description", "venue_name", "address",
                "cover_image_url", "starts_at", "gates_open_at", "sales_open_at", "event_status");
        assertThat(data.get("event_key")).isEqualTo("event-key");
        assertThat(data.get("organization_key")).isEqualTo("organization-key");
        assertThat(data.get("city_key")).isEqualTo("city-key");
        assertThat(data.get("starts_at")).isEqualTo(Instant.parse("2026-12-20T21:00:00Z"));
        assertThat(data.get("gates_open_at")).isEqualTo(Instant.parse("2026-12-20T19:30:00Z"));
        assertThat(data.get("sales_open_at")).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"));
        assertThat(data.get("event_status")).isEqualTo("DRAFT");
    }

    @Test
    void toHistoryData_eventWithoutGates_returnsNullGatesOpenAt() {
        var event = new Event(
                "event-key", "organization-key", city(), "Rock Night", "A night of rock", "Arena", "Main Street 1",
                "https://cdn.example.com/cover.png", STARTS_AT, null, SALES_OPEN_AT,
                new EventStatus(1L, "DRAFT", NOW));

        var data = event.toHistoryData();

        assertThat(data).containsEntry("gates_open_at", null);
    }
}
