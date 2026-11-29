package com.pulsepass.eventservice.domain.exceptions;

public class CityNotFoundException extends DomainException {

    public CityNotFoundException() {
        super("City not found");
    }

    @Override
    public String getCode() {
        return "EVT00002";
    }

    @Override
    public String getMessageKey() {
        return "error.city.not_found";
    }
}
