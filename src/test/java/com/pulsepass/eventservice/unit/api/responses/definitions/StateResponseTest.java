package com.pulsepass.eventservice.unit.api.responses.definitions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.responses.definitions.StateResponse;
import com.pulsepass.eventservice.domain.entities.State;
import org.junit.jupiter.api.Test;

class StateResponseTest {

    @Test
    void fromEntity_state_mapsKeyAcronymAndName() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null);

        var response = StateResponse.fromEntity(state);

        assertThat(response).isEqualTo(new StateResponse("state-key", "RS", "Rio Grande do Sul"));
    }
}
