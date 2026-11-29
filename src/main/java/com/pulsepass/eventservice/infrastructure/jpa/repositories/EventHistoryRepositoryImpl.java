package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.domain.entities.EventHistory;
import com.pulsepass.eventservice.domain.repositories.EventHistoryRepository;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventHistoryEntity;
import org.springframework.stereotype.Repository;

@Repository
public class EventHistoryRepositoryImpl implements EventHistoryRepository {

    private final JpaEventHistoryRepository jpaRepository;

    public EventHistoryRepositoryImpl(JpaEventHistoryRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public EventHistory save(EventHistory eventHistory) {
        var saved = jpaRepository.save(EventHistoryEntity.fromDomain(eventHistory));
        return saved.toDomain();
    }
}
