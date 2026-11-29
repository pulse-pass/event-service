package com.pulsepass.eventservice.unit.infrastructure.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.infrastructure.jpa.entities.StateEntity;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.JpaStateRepository;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.StateRepositoryImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

class StateRepositoryImplTest {

    private JpaStateRepository jpaRepository;
    private StateRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaStateRepository.class);
        repository = new StateRepositoryImpl(jpaRepository);
    }

    @Test
    void findByStateKey_existing_returnsMappedDomain() {
        when(jpaRepository.findByStateKey("state-key"))
                .thenReturn(Optional.of(new StateEntity(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null)));

        var result = repository.findByStateKey("state-key");

        assertThat(result).isPresent();
        assertThat(result.get().getAcronym()).isEqualTo("RS");
    }

    @Test
    void findByStateKey_missing_returnsEmpty() {
        when(jpaRepository.findByStateKey("missing")).thenReturn(Optional.empty());

        assertThat(repository.findByStateKey("missing")).isEmpty();
    }

    @Test
    void findAll_existingPage_returnsMappedDomainsOrderedByNameAndIdUsingZeroBasedPageable() {
        when(jpaRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(new StateEntity(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null))));

        var result = repository.findAll(3, 10);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(jpaRepository).findAll(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(2);
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getSort()).containsExactly(Sort.Order.asc("name"), Sort.Order.asc("id"));
        assertThat(result).extracting(state -> state.getStateKey()).containsExactly("state-key");
    }

    @Test
    void findAll_emptyPage_returnsEmptyList() {
        when(jpaRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<StateEntity>(List.of()));

        assertThat(repository.findAll(1, 30)).isEmpty();
    }
}
