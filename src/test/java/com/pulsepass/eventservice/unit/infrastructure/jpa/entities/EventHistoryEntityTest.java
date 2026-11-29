package com.pulsepass.eventservice.unit.infrastructure.jpa.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventHistory;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventHistoryEntity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class EventHistoryEntityTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 5, 6, 7, 8);

    private static Event event(EventStatus status) {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", NOW, NOW);
        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", NOW, NOW);
        return new Event(
                5L, "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena",
                "Main Street 1", "https://cdn.example.com/cover.png", LocalDateTime.of(2026, 12, 20, 21, 0),
                null, LocalDateTime.of(2026, 10, 1, 12, 0), status, NOW, NOW);
    }

    @Test
    void fromDomainToDomain_nullOldStatus_roundTrips() {
        var status = new EventStatus(1L, "DRAFT", NOW);
        var domain = new EventHistory(9L, "hist", event(status), null, status, "{\"a\":1}", NOW);

        var result = EventHistoryEntity.fromDomain(domain).toDomain();

        assertThat(result).usingRecursiveComparison().isEqualTo(domain);
        assertThat(result.getOldStatus()).isNull();
    }

    @Test
    void fromDomainToDomain_withOldStatus_roundTrips() {
        var oldStatus = new EventStatus(1L, "DRAFT", NOW);
        var newStatus = new EventStatus(2L, "PUBLISHED", NOW);
        var domain = new EventHistory(9L, "hist", event(newStatus), oldStatus, newStatus, "{}", NOW);

        var result = EventHistoryEntity.fromDomain(domain).toDomain();

        assertThat(result).usingRecursiveComparison().isEqualTo(domain);
    }
}
