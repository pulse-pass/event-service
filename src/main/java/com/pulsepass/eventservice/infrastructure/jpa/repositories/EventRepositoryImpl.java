package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import com.pulsepass.eventservice.domain.repositories.EventRepository;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventEntity;
import com.pulsepass.eventservice.infrastructure.jpa.specifications.EventSpecification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class EventRepositoryImpl implements EventRepository {

    private final JpaEventRepository jpaRepository;

    public EventRepositoryImpl(JpaEventRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Event save(Event event) {
        var saved = jpaRepository.save(EventEntity.fromDomain(event));
        return saved.toDomain();
    }

    @Override
    public Optional<Event> findForUpdateByEventKey(String eventKey) {
        return jpaRepository.findForUpdateByEventKey(eventKey).map(EventEntity::toDomain);
    }

    @Override
    public Optional<Event> findByEventKey(String eventKey) {
        return jpaRepository.findByEventKey(eventKey).map(EventEntity::toDomain);
    }

    @Override
    public List<Event> findAll(
            String organizationKey,
            EventStatusEnum eventStatus,
            String name,
            int page,
            int pageSize) {
        var spec = EventSpecification.withFilters(organizationKey, eventStatus, name);
        var pageable = PageRequest.of(
                page - 1,
                pageSize,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))
        );
        return jpaRepository.findAll(spec, pageable).map(EventEntity::toDomain).getContent();
    }
}
