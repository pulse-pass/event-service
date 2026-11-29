package com.pulsepass.eventservice.unit.domain.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.State;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class StateTest {

    @Test
    void constructor_allArguments_setsFields() {
        var now = LocalDateTime.now();

        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", now, now);

        assertThat(state.getId()).isEqualTo(1L);
        assertThat(state.getStateKey()).isEqualTo("state-key");
        assertThat(state.getIbgeCode()).isEqualTo(43);
        assertThat(state.getAcronym()).isEqualTo("RS");
        assertThat(state.getName()).isEqualTo("Rio Grande do Sul");
        assertThat(state.getCreatedAt()).isEqualTo(now);
        assertThat(state.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void setters_values_areReflectedByGetters() {
        var now = LocalDateTime.now();
        var state = new State();

        state.setId(2L);
        state.setStateKey("other-key");
        state.setIbgeCode(42);
        state.setAcronym("SC");
        state.setName("Santa Catarina");
        state.setCreatedAt(now);
        state.setUpdatedAt(now);

        assertThat(state.getId()).isEqualTo(2L);
        assertThat(state.getStateKey()).isEqualTo("other-key");
        assertThat(state.getIbgeCode()).isEqualTo(42);
        assertThat(state.getAcronym()).isEqualTo("SC");
        assertThat(state.getName()).isEqualTo("Santa Catarina");
        assertThat(state.getCreatedAt()).isEqualTo(now);
        assertThat(state.getUpdatedAt()).isEqualTo(now);
    }
}
