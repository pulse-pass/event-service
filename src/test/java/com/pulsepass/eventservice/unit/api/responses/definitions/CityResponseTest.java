package com.pulsepass.eventservice.unit.api.responses.definitions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.responses.definitions.CityResponse;
import com.pulsepass.eventservice.api.responses.definitions.StateResponse;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.State;
import org.junit.jupiter.api.Test;

class CityResponseTest {

    @Test
    void fromEntity_cityWithState_mapsKeyNameAndNestedState() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null);
        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", null, null);

        var response = CityResponse.fromEntity(city);

        assertThat(response).isEqualTo(new CityResponse(
                "city-key", "Porto Alegre", new StateResponse("state-key", "RS", "Rio Grande do Sul")));
    }
}
