package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.SalesOpeningAfterStartException;
import org.junit.jupiter.api.Test;

class SalesOpeningAfterStartExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new SalesOpeningAfterStartException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00005");
        assertThat(exception.getMessageKey()).isEqualTo("error.event.sales_opening_after_start");
        assertThat(exception.getMessage()).isEqualTo("Sales opening must not be after the event start");
    }
}
