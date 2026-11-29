package com.pulsepass.eventservice.api.responses.definitions;

import com.pulsepass.eventservice.domain.entities.State;

public record StateResponse(String stateKey, String acronym, String name) {

    public static StateResponse fromEntity(State state) {
        return new StateResponse(state.getStateKey(), state.getAcronym(), state.getName());
    }
}
