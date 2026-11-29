package com.pulsepass.eventservice.unit.infrastructure.jpa.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.infrastructure.jpa.entities.CityEntity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CityEntityTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 5, 6, 7, 8);

    @Test
    void fromDomainToDomain_cityWithState_roundTrips() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", NOW, NOW);
        var domain = new City(10L, "city-key", state, 4314902, "Porto Alegre", NOW, NOW);

        var result = CityEntity.fromDomain(domain).toDomain();

        assertThat(result).usingRecursiveComparison().isEqualTo(domain);
    }
}
