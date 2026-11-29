package com.pulsepass.eventservice.domain.exceptions;

public class OrganizationRetrievalException extends DomainException {

    public OrganizationRetrievalException() {
        super("Organization could not be retrieved");
    }

    @Override
    public String getCode() {
        return "EVT00008";
    }

    @Override
    public String getMessageKey() {
        return "error.event.organization_retrieval";
    }
}
