package com.pulsepass.eventservice.domain.repositories;

import com.pulsepass.eventservice.domain.entities.EventHistory;

public interface EventHistoryRepository {

    EventHistory save(EventHistory eventHistory);
}
