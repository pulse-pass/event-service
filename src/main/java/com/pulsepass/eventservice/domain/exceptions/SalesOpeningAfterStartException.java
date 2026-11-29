package com.pulsepass.eventservice.domain.exceptions;

public class SalesOpeningAfterStartException extends DomainException {

    public SalesOpeningAfterStartException() {
        super("Sales opening must not be after the event start");
    }

    @Override
    public String getCode() {
        return "EVT00005";
    }

    @Override
    public String getMessageKey() {
        return "error.event.sales_opening_after_start";
    }
}
