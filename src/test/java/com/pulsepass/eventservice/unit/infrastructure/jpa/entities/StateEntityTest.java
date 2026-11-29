package com.pulsepass.eventservice.unit.infrastructure.jpa.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.infrastructure.jpa.entities.StateEntity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class StateEntityTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 5, 6, 7, 8);

    @Test
    void fromDomainToDomain_state_roundTrips() {
        var domain = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", NOW, NOW);

        var result = StateEntity.fromDomain(domain).toDomain();

        assertThat(result).usingRecursiveComparison().isEqualTo(domain);
    }
}
