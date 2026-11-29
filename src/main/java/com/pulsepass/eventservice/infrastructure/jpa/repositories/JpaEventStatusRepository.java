package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.infrastructure.jpa.entities.EventStatusEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaEventStatusRepository extends JpaRepository<EventStatusEntity, Long> {

    Optional<EventStatusEntity> findByEnumerator(String enumerator);
}
