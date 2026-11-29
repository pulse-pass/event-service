package com.pulsepass.eventservice.unit.domain.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.EventStatus;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class EventStatusTest {

    @Test
    void constructor_allArguments_setsFields() {
        var now = LocalDateTime.now();

        var status = new EventStatus(1L, "DRAFT", now);

        assertThat(status.getId()).isEqualTo(1L);
        assertThat(status.getEnumerator()).isEqualTo("DRAFT");
        assertThat(status.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void setters_values_areReflectedByGetters() {
        var now = LocalDateTime.now();
        var status = new EventStatus();

        status.setId(2L);
        status.setEnumerator("PUBLISHED");
        status.setCreatedAt(now);

        assertThat(status.getId()).isEqualTo(2L);
        assertThat(status.getEnumerator()).isEqualTo("PUBLISHED");
        assertThat(status.getCreatedAt()).isEqualTo(now);
    }
}
