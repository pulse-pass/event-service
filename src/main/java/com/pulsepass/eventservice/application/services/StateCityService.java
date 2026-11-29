package com.pulsepass.eventservice.application.services;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.exceptions.StateNotFoundException;
import com.pulsepass.eventservice.domain.repositories.CityRepository;
import com.pulsepass.eventservice.domain.repositories.StateRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StateCityService {

    private static final Logger logger = LoggerFactory.getLogger(StateCityService.class);

    private final StateRepository stateRepository;
    private final CityRepository cityRepository;

    public StateCityService(StateRepository stateRepository, CityRepository cityRepository) {
        this.stateRepository = stateRepository;
        this.cityRepository = cityRepository;
    }

    public List<City> listStateCities(String stateKey, String name, int page, int pageSize) {
        logger.info("StateCityService.listStateCities - Starting");
        var state = stateRepository.findByStateKey(stateKey).orElseThrow(StateNotFoundException::new);
        var cities = cityRepository.findAll(state.getStateKey(), name, page, pageSize);
        logger.info("StateCityService.listStateCities - Successfully finished");
        return cities;
    }
}
