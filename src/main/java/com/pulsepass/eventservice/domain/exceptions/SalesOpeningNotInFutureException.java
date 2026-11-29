package com.pulsepass.eventservice.domain.exceptions;

public class SalesOpeningNotInFutureException extends DomainException {

    public SalesOpeningNotInFutureException() {
        super("Sales opening must be in the future");
    }

    @Override
    public String getCode() {
        return "EVT00004";
    }

    @Override
    public String getMessageKey() {
        return "error.event.sales_opening_not_in_future";
    }
}
