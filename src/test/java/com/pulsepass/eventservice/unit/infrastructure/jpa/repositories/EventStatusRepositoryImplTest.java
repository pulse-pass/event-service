package com.pulsepass.eventservice.unit.infrastructure.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.infrastructure.jpa.entities.EventStatusEntity;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.EventStatusRepositoryImpl;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.JpaEventStatusRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EventStatusRepositoryImplTest {

    private JpaEventStatusRepository jpaRepository;
    private EventStatusRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaEventStatusRepository.class);
        repository = new EventStatusRepositoryImpl(jpaRepository);
    }

    @Test
    void findByEnumerator_existing_returnsMappedDomain() {
        when(jpaRepository.findByEnumerator("DRAFT"))
                .thenReturn(Optional.of(new EventStatusEntity(1L, "DRAFT", null)));

        var result = repository.findByEnumerator("DRAFT");

        assertThat(result).isPresent();
        assertThat(result.get().getEnumerator()).isEqualTo("DRAFT");
    }

    @Test
    void findByEnumerator_missing_returnsEmpty() {
        when(jpaRepository.findByEnumerator("MISSING")).thenReturn(Optional.empty());

        assertThat(repository.findByEnumerator("MISSING")).isEmpty();
    }
}
