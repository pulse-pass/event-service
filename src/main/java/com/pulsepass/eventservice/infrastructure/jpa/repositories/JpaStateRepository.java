package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.infrastructure.jpa.entities.StateEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaStateRepository extends JpaRepository<StateEntity, Long> {

    Optional<StateEntity> findByStateKey(String stateKey);
}
