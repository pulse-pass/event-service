package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.EventNotEditableException;
import org.junit.jupiter.api.Test;

class EventNotEditableExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new EventNotEditableException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00007");
        assertThat(exception.getMessageKey()).isEqualTo("error.event.not_editable");
        assertThat(exception.getMessage()).isEqualTo("Event can no longer be edited");
    }
}
