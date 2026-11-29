package com.pulsepass.eventservice.unit.api.responses;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.responses.CreateEventResponse;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.State;
import java.time.Instant;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CreateEventResponseTest {

    private static Event event(LocalDateTime gatesOpenAt) {
        var created = LocalDateTime.of(2026, 5, 6, 7, 8);
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", created, created);
        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", created, created);
        return new Event(
                5L, "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena",
                "Main Street 1", "https://cdn.example.com/cover.png", LocalDateTime.of(2026, 12, 20, 21, 0),
                gatesOpenAt, LocalDateTime.of(2026, 10, 1, 12, 0), new EventStatus(1L, "DRAFT", created), created,
                created.plusHours(1));
    }

    @Test
    void fromEntity_eventWithGates_mapsAllFieldsAndConvertsDatesToInstants() {
        var response = CreateEventResponse.fromEntity(event(LocalDateTime.of(2026, 12, 20, 19, 30)));

        assertThat(response.eventKey()).isEqualTo("event-key");
        assertThat(response.organizationKey()).isEqualTo("organization-key");
        assertThat(response.name()).isEqualTo("Rock Night");
        assertThat(response.description()).isEqualTo("A night of rock");
        assertThat(response.venueName()).isEqualTo("Arena");
        assertThat(response.address()).isEqualTo("Main Street 1");
        assertThat(response.coverImageUrl()).isEqualTo("https://cdn.example.com/cover.png");
        assertThat(response.startsAt()).isEqualTo(Instant.parse("2026-12-20T21:00:00Z"));
        assertThat(response.gatesOpenAt()).isEqualTo(Instant.parse("2026-12-20T19:30:00Z"));
        assertThat(response.salesOpenAt()).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"));
        assertThat(response.eventStatus()).isEqualTo("DRAFT");
        assertThat(response.city().cityKey()).isEqualTo("city-key");
        assertThat(response.city().name()).isEqualTo("Porto Alegre");
        assertThat(response.city().state().stateKey()).isEqualTo("state-key");
        assertThat(response.city().state().acronym()).isEqualTo("RS");
        assertThat(response.city().state().name()).isEqualTo("Rio Grande do Sul");
    }

    @Test
    void fromEntity_eventWithoutGates_mapsGatesOpenAtToNull() {
        var response = CreateEventResponse.fromEntity(event(null));

        assertThat(response.gatesOpenAt()).isNull();
    }
}
