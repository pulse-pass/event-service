package com.pulsepass.eventservice.application.services;

import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.domain.repositories.StateRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StateService {

    private static final Logger logger = LoggerFactory.getLogger(StateService.class);

    private final StateRepository stateRepository;

    public StateService(StateRepository stateRepository) {
        this.stateRepository = stateRepository;
    }

    public List<State> listStates(int page, int pageSize) {
        logger.info("StateService.listStates - Starting");
        var states = stateRepository.findAll(page, pageSize);
        logger.info("StateService.listStates - Successfully finished");
        return states;
    }
}
