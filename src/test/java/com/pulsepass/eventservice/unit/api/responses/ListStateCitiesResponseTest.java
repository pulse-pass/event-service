package com.pulsepass.eventservice.unit.api.responses;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.responses.ListStateCitiesResponse;
import com.pulsepass.eventservice.domain.entities.City;
import org.junit.jupiter.api.Test;

class ListStateCitiesResponseTest {

    @Test
    void fromEntity_city_mapsKeyAndName() {
        var city = new City(10L, "city-key", null, 4314902, "Porto Alegre", null, null);

        var response = ListStateCitiesResponse.fromEntity(city);

        assertThat(response.cityKey()).isEqualTo("city-key");
        assertThat(response.name()).isEqualTo("Porto Alegre");
    }
}
