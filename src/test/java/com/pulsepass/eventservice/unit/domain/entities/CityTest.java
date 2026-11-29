package com.pulsepass.eventservice.unit.domain.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.State;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CityTest {

    @Test
    void constructor_allArguments_setsFields() {
        var now = LocalDateTime.now();
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", now, now);

        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", now, now);

        assertThat(city.getId()).isEqualTo(10L);
        assertThat(city.getCityKey()).isEqualTo("city-key");
        assertThat(city.getState()).isSameAs(state);
        assertThat(city.getIbgeCode()).isEqualTo(4314902);
        assertThat(city.getName()).isEqualTo("Porto Alegre");
        assertThat(city.getCreatedAt()).isEqualTo(now);
        assertThat(city.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void setters_values_areReflectedByGetters() {
        var now = LocalDateTime.now();
        var state = new State();
        var city = new City();

        city.setId(11L);
        city.setCityKey("other-key");
        city.setState(state);
        city.setIbgeCode(4304606);
        city.setName("Canoas");
        city.setCreatedAt(now);
        city.setUpdatedAt(now);

        assertThat(city.getId()).isEqualTo(11L);
        assertThat(city.getCityKey()).isEqualTo("other-key");
        assertThat(city.getState()).isSameAs(state);
        assertThat(city.getIbgeCode()).isEqualTo(4304606);
        assertThat(city.getName()).isEqualTo("Canoas");
        assertThat(city.getCreatedAt()).isEqualTo(now);
        assertThat(city.getUpdatedAt()).isEqualTo(now);
    }
}
