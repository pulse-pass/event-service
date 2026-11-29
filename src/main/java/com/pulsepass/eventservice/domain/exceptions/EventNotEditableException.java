package com.pulsepass.eventservice.domain.exceptions;

public class EventNotEditableException extends DomainException {

    public EventNotEditableException() {
        super("Event can no longer be edited");
    }

    @Override
    public String getCode() {
        return "EVT00007";
    }

    @Override
    public String getMessageKey() {
        return "error.event.not_editable";
    }
}
