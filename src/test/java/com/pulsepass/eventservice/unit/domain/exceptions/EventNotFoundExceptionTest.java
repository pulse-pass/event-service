package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.EventNotFoundException;
import org.junit.jupiter.api.Test;

class EventNotFoundExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new EventNotFoundException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00003");
        assertThat(exception.getMessageKey()).isEqualTo("error.event.not_found");
        assertThat(exception.getMessage()).isEqualTo("Event not found");
    }
}
