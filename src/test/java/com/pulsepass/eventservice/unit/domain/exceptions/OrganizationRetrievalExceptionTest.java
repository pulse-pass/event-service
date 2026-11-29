package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.OrganizationRetrievalException;
import org.junit.jupiter.api.Test;

class OrganizationRetrievalExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new OrganizationRetrievalException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("EVT00008");
        assertThat(exception.getMessageKey()).isEqualTo("error.event.organization_retrieval");
        assertThat(exception.getMessage()).isEqualTo("Organization could not be retrieved");
    }
}
