package com.pulsepass.eventservice.unit.api.responses;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.responses.ListEventsResponse;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.State;
import java.time.Instant;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ListEventsResponseTest {

    @Test
    void fromEntity_event_mapsListFieldsAndConvertsDatesToInstants() {
        var created = LocalDateTime.of(2026, 5, 6, 7, 8);
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", created, created);
        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", created, created);
        var event = new Event(
                5L, "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena",
                "Main Street 1", "https://cdn.example.com/cover.png", LocalDateTime.of(2026, 12, 20, 21, 0),
                null, LocalDateTime.of(2026, 10, 1, 12, 0), new EventStatus(1L, "DRAFT", created), created,
                created.plusHours(1));

        var response = ListEventsResponse.fromEntity(event);

        assertThat(response.eventKey()).isEqualTo("event-key");
        assertThat(response.name()).isEqualTo("Rock Night");
        assertThat(response.venueName()).isEqualTo("Arena");
        assertThat(response.coverImageUrl()).isEqualTo("https://cdn.example.com/cover.png");
        assertThat(response.startsAt()).isEqualTo(Instant.parse("2026-12-20T21:00:00Z"));
        assertThat(response.salesOpenAt()).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"));
        assertThat(response.eventStatus()).isEqualTo("DRAFT");
        assertThat(response.city().name()).isEqualTo("Porto Alegre");
        assertThat(response.city().state().acronym()).isEqualTo("RS");
        assertThat(response.createdAt()).isEqualTo(Instant.parse("2026-05-06T07:08:00Z"));
        assertThat(response.updatedAt()).isEqualTo(Instant.parse("2026-05-06T08:08:00Z"));
    }
}
