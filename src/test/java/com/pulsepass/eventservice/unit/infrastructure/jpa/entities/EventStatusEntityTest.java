package com.pulsepass.eventservice.unit.infrastructure.jpa.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventStatusEntity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class EventStatusEntityTest {

    @Test
    void fromDomainToDomain_status_roundTrips() {
        var domain = new EventStatus(1L, "DRAFT", LocalDateTime.of(2026, 5, 6, 7, 8));

        var result = EventStatusEntity.fromDomain(domain).toDomain();

        assertThat(result).usingRecursiveComparison().isEqualTo(domain);
    }
}
