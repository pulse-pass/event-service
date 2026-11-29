package com.pulsepass.eventservice.domain.exceptions;

public class GatesOpeningAfterStartException extends DomainException {

    public GatesOpeningAfterStartException() {
        super("Gates opening must not be after the event start");
    }

    @Override
    public String getCode() {
        return "EVT00006";
    }

    @Override
    public String getMessageKey() {
        return "error.event.gates_opening_after_start";
    }
}
