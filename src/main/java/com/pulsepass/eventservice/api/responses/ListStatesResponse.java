package com.pulsepass.eventservice.api.responses;

import com.pulsepass.eventservice.domain.entities.State;

public record ListStatesResponse(String stateKey, String acronym, String name) {

    public static ListStatesResponse fromEntity(State state) {
        return new ListStatesResponse(state.getStateKey(), state.getAcronym(), state.getName());
    }
}
