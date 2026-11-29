package com.pulsepass.eventservice.domain.repositories;

import com.pulsepass.eventservice.domain.entities.City;
import java.util.List;
import java.util.Optional;

public interface CityRepository {

    Optional<City> findByCityKey(String cityKey);

    List<City> findAll(String stateKey, String name, int page, int pageSize);
}
