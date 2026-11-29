package com.pulsepass.eventservice.infrastructure.jpa.repositories;

import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.domain.repositories.StateRepository;
import com.pulsepass.eventservice.infrastructure.jpa.entities.StateEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class StateRepositoryImpl implements StateRepository {

    private final JpaStateRepository jpaRepository;

    public StateRepositoryImpl(JpaStateRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<State> findByStateKey(String stateKey) {
        return jpaRepository.findByStateKey(stateKey).map(StateEntity::toDomain);
    }

    @Override
    public List<State> findAll(int page, int pageSize) {
        var pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
        return jpaRepository.findAll(pageable).map(StateEntity::toDomain).getContent();
    }
}
