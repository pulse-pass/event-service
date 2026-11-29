package com.pulsepass.eventservice.api.responses;

import com.pulsepass.eventservice.domain.entities.City;

public record ListStateCitiesResponse(String cityKey, String name) {

    public static ListStateCitiesResponse fromEntity(City city) {
        return new ListStateCitiesResponse(city.getCityKey(), city.getName());
    }
}
