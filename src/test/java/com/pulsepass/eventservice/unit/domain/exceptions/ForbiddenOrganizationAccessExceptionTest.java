package com.pulsepass.eventservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.exceptions.DomainException;
import com.pulsepass.eventservice.domain.exceptions.ForbiddenOrganizationAccessException;
import org.junit.jupiter.api.Test;

class ForbiddenOrganizationAccessExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new ForbiddenOrganizationAccessException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("GEN00403");
        assertThat(exception.getMessageKey()).isEqualTo("error.forbidden");
        assertThat(exception.getMessage()).isEqualTo("Access to the organization is not allowed");
    }
}
