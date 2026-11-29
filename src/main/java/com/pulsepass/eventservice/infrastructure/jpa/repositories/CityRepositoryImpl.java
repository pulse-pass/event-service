package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.repositories.CityRepository;
import com.pulsepass.eventservice.infrastructure.jpa.entities.CityEntity;
import com.pulsepass.eventservice.infrastructure.jpa.specifications.CitySpecification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class CityRepositoryImpl implements CityRepository {

    private final JpaCityRepository jpaRepository;

    public CityRepositoryImpl(JpaCityRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<City> findByCityKey(String cityKey) {
        return jpaRepository.findByCityKey(cityKey).map(CityEntity::toDomain);
    }

    @Override
    public List<City> findAll(String stateKey, String name, int page, int pageSize) {
        var spec = CitySpecification.withFilters(stateKey, name);
        var pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
        return jpaRepository.findAll(spec, pageable).map(CityEntity::toDomain).getContent();
    }
}
