package com.pulsepass.eventservice.domain.exceptions;

public class OrganizationNotFoundException extends DomainException {

    public OrganizationNotFoundException() {
        super("Organization not found");
    }

    @Override
    public String getCode() {
        return "EVT00009";
    }

    @Override
    public String getMessageKey() {
        return "error.event.organization_not_found";
    }
}
