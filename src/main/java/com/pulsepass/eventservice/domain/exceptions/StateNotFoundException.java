package com.pulsepass.eventservice.domain.exceptions;

public class StateNotFoundException extends DomainException {

    public StateNotFoundException() {
        super("State not found");
    }

    @Override
    public String getCode() {
        return "EVT00001";
    }

    @Override
    public String getMessageKey() {
        return "error.state.not_found";
    }
}
