package com.pulsepass.eventservice.api.responses.definitions;

import com.pulsepass.eventservice.domain.entities.City;

public record CityResponse(String cityKey, String name, StateResponse state) {

    public static CityResponse fromEntity(City city) {
        return new CityResponse(city.getCityKey(), city.getName(), StateResponse.fromEntity(city.getState()));
    }
}
