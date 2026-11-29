package com.pulsepass.eventservice.unit.infrastructure.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventEntity;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.EventRepositoryImpl;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.JpaEventRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class EventRepositoryImplTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 5, 6, 7, 8);

    private JpaEventRepository jpaRepository;
    private EventRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaEventRepository.class);
        repository = new EventRepositoryImpl(jpaRepository);
    }

    private static Event event() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", NOW, NOW);
        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", NOW, NOW);
        return new Event(
                5L, "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena",
                "Main Street 1", "https://cdn.example.com/cover.png", NOW.plusDays(30), null, NOW.plusDays(10),
                new EventStatus(1L, "DRAFT", NOW), NOW, NOW);
    }

    @Test
    void save_event_persistsEntityAndReturnsMappedDomain() {
        when(jpaRepository.save(any(EventEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = repository.save(event());

        verify(jpaRepository).save(any(EventEntity.class));
        assertThat(result.getEventKey()).isEqualTo("event-key");
        assertThat(result.getCity().getState().getAcronym()).isEqualTo("RS");
    }

    @Test
    void findForUpdateByEventKey_existing_returnsMappedDomain() {
        when(jpaRepository.findForUpdateByEventKey("event-key"))
                .thenReturn(Optional.of(EventEntity.fromDomain(event())));

        var result = repository.findForUpdateByEventKey("event-key");

        assertThat(result).isPresent();
        assertThat(result.get().getEventKey()).isEqualTo("event-key");
    }

    @Test
    void findForUpdateByEventKey_missing_returnsEmpty() {
        when(jpaRepository.findForUpdateByEventKey("missing")).thenReturn(Optional.empty());

        assertThat(repository.findForUpdateByEventKey("missing")).isEmpty();
    }

    @Test
    void findByEventKey_existing_returnsMappedDomain() {
        when(jpaRepository.findByEventKey("event-key")).thenReturn(Optional.of(EventEntity.fromDomain(event())));

        var result = repository.findByEventKey("event-key");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Rock Night");
    }

    @Test
    void findByEventKey_missing_returnsEmpty() {
        when(jpaRepository.findByEventKey("missing")).thenReturn(Optional.empty());

        assertThat(repository.findByEventKey("missing")).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAll_existingPage_returnsMappedDomainsOrderedByCreatedAtAndIdDescUsingZeroBasedPageable() {
        when(jpaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(EventEntity.fromDomain(event()))));

        var result = repository.findAll("organization-key", EventStatusEnum.DRAFT, "Rock", 2, 5);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(jpaRepository).findAll(any(Specification.class), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().getPageSize()).isEqualTo(5);
        assertThat(captor.getValue().getSort())
                .containsExactly(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
        assertThat(result).extracting(Event::getEventKey).containsExactly("event-key");
    }
}
