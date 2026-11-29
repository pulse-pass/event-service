package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.repositories.EventStatusRepository;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventStatusEntity;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class EventStatusRepositoryImpl implements EventStatusRepository {

    private final JpaEventStatusRepository jpaRepository;

    public EventStatusRepositoryImpl(JpaEventStatusRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<EventStatus> findByEnumerator(String enumerator) {
        return jpaRepository.findByEnumerator(enumerator).map(EventStatusEntity::toDomain);
    }
}
