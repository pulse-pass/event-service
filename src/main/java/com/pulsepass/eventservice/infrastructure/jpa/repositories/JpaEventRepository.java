package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.infrastructure.jpa.entities.EventEntity;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

public interface JpaEventRepository extends JpaRepository<EventEntity, Long>, JpaSpecificationExecutor<EventEntity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EventEntity> findForUpdateByEventKey(String eventKey);

    Optional<EventEntity> findByEventKey(String eventKey);
}
