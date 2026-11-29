package com.pulsepass.eventservice.domain.exceptions;

public class EventNotFoundException extends DomainException {

    public EventNotFoundException() {
        super("Event not found");
    }

    @Override
    public String getCode() {
        return "EVT00003";
    }

    @Override
    public String getMessageKey() {
        return "error.event.not_found";
    }
}
