package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.StateNotFoundException;
import org.junit.jupiter.api.Test;

class StateNotFoundExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new StateNotFoundException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00001");
        assertThat(exception.getMessageKey()).isEqualTo("error.state.not_found");
        assertThat(exception.getMessage()).isEqualTo("State not found");
    }
}
