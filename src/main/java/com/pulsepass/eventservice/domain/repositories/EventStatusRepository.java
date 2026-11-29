package com.pulsepass.eventservice.domain.repositories;

import com.pulsepass.eventservice.domain.entities.EventStatus;
import java.util.Optional;

public interface EventStatusRepository {

    Optional<EventStatus> findByEnumerator(String enumerator);
}
