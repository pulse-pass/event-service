package com.pulsepass.eventservice.domain.repositories;

import com.pulsepass.eventservice.domain.entities.State;
import java.util.List;
import java.util.Optional;

public interface StateRepository {

    Optional<State> findByStateKey(String stateKey);

    List<State> findAll(int page, int pageSize);
}
