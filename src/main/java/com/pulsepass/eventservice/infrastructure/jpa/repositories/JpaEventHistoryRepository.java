package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.infrastructure.jpa.entities.EventHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaEventHistoryRepository extends JpaRepository<EventHistoryEntity, Long> {
}
