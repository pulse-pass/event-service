package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.infrastructure.jpa.entities.CityEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JpaCityRepository extends JpaRepository<CityEntity, Long>, JpaSpecificationExecutor<CityEntity> {

    Optional<CityEntity> findByCityKey(String cityKey);
}
