package com.pulsepass.eventservice.unit.infrastructure.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventHistory;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventHistoryEntity;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.EventHistoryRepositoryImpl;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.JpaEventHistoryRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class EventHistoryRepositoryImplTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 5, 6, 7, 8);

    private JpaEventHistoryRepository jpaRepository;
    private EventHistoryRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaEventHistoryRepository.class);
        repository = new EventHistoryRepositoryImpl(jpaRepository);
    }

    @Test
    void save_history_persistsEntityAndReturnsMappedDomain() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", NOW, NOW);
        var city = new City(10L, "city-key", state, 4314902, "Porto Alegre", NOW, NOW);
        var status = new EventStatus(1L, "DRAFT", NOW);
        var event = new Event(
                5L, "event-key", "organization-key", city, "Rock Night", "A night of rock", "Arena",
                "Main Street 1", "https://cdn.example.com/cover.png", NOW.plusDays(30), null, NOW.plusDays(10),
                status, NOW, NOW);
        var history = new EventHistory("hist", event, null, status, "{}");
        when(jpaRepository.save(any(EventHistoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = repository.save(history);

        ArgumentCaptor<EventHistoryEntity> captor = ArgumentCaptor.forClass(EventHistoryEntity.class);
        verify(jpaRepository).save(captor.capture());
        assertThat(result.getEventHistoryKey()).isEqualTo("hist");
        assertThat(result.getEvent().getEventKey()).isEqualTo("event-key");
        assertThat(result.getNewStatus().getEnumerator()).isEqualTo("DRAFT");
    }
}
