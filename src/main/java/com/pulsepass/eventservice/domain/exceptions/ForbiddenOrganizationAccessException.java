package com.pulsepass.eventservice.domain.exceptions;

public class ForbiddenOrganizationAccessException extends DomainException {

    public ForbiddenOrganizationAccessException() {
        super("Access to the organization is not allowed");
    }

    @Override
    public String getCode() {
        return "GEN00403";
    }

    @Override
    public String getMessageKey() {
        return "error.forbidden";
    }
}
