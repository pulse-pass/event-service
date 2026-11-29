package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.CityNotFoundException;
import com.pulsepass.eventservice.domain.exceptions.DomainException;
import org.junit.jupiter.api.Test;

class CityNotFoundExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new CityNotFoundException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00002");
        assertThat(exception.getMessageKey()).isEqualTo("error.city.not_found");
        assertThat(exception.getMessage()).isEqualTo("City not found");
    }
}
