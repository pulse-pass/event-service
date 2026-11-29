package com.pulsepass.eventservice.unit.api.responses;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.responses.ListStatesResponse;
import com.pulsepass.eventservice.domain.entities.State;
import org.junit.jupiter.api.Test;

class ListStatesResponseTest {

    @Test
    void fromEntity_state_mapsKeyAcronymAndName() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null);

        var response = ListStatesResponse.fromEntity(state);

        assertThat(response.stateKey()).isEqualTo("state-key");
        assertThat(response.acronym()).isEqualTo("RS");
        assertThat(response.name()).isEqualTo("Rio Grande do Sul");
    }
}
