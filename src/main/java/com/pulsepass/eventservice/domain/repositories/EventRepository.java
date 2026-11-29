package com.pulsepass.eventservice.domain.repositories;

import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import java.util.List;
import java.util.Optional;

public interface EventRepository {

    Event save(Event event);

    Optional<Event> findForUpdateByEventKey(String eventKey);

    Optional<Event> findByEventKey(String eventKey);

    List<Event> findAll(
            String organizationKey,
            EventStatusEnum eventStatus,
            String name,
            int page,
            int pageSize);
}
