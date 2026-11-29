package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.SalesOpeningNotInFutureException;
import org.junit.jupiter.api.Test;

class SalesOpeningNotInFutureExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new SalesOpeningNotInFutureException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00004");
        assertThat(exception.getMessageKey()).isEqualTo("error.event.sales_opening_not_in_future");
        assertThat(exception.getMessage()).isEqualTo("Sales opening must be in the future");
    }
}
