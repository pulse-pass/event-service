package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.GatesOpeningAfterStartException;
import org.junit.jupiter.api.Test;

class GatesOpeningAfterStartExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new GatesOpeningAfterStartException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00006");
        assertThat(exception.getMessageKey()).isEqualTo("error.event.gates_opening_after_start");
        assertThat(exception.getMessage()).isEqualTo("Gates opening must not be after the event start");
    }
}
