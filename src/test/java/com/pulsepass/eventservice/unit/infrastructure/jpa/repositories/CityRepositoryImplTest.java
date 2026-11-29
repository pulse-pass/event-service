package com.pulsepass.eventservice.unit.infrastructure.jpa.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.infrastructure.jpa.entities.CityEntity;
import com.pulsepass.eventservice.infrastructure.jpa.entities.StateEntity;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.CityRepositoryImpl;
import com.pulsepass.eventservice.infrastructure.jpa.repositories.JpaCityRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class CityRepositoryImplTest {

    private JpaCityRepository jpaRepository;
    private CityRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaCityRepository.class);
        repository = new CityRepositoryImpl(jpaRepository);
    }

    @Test
    void findByCityKey_existing_returnsMappedDomainWithState() {
        var state = new StateEntity(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null);
        when(jpaRepository.findByCityKey("city-key")).thenReturn(Optional.of(
                new CityEntity(10L, "city-key", state, 4314902, "Porto Alegre", null, null)));

        var result = repository.findByCityKey("city-key");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Porto Alegre");
        assertThat(result.get().getState().getAcronym()).isEqualTo("RS");
    }

    @Test
    void findByCityKey_missing_returnsEmpty() {
        when(jpaRepository.findByCityKey("missing")).thenReturn(Optional.empty());

        assertThat(repository.findByCityKey("missing")).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAll_existingPage_returnsMappedDomainsOrderedByNameAndIdUsingZeroBasedPageable() {
        var state = new StateEntity(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null);
        when(jpaRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(new CityEntity(10L, "city-key", state, 4314902, "Porto Alegre", null, null))));

        var result = repository.findAll("state-key", "Porto", 2, 5);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(jpaRepository).findAll(any(Specification.class), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().getPageSize()).isEqualTo(5);
        assertThat(captor.getValue().getSort()).containsExactly(Sort.Order.asc("name"), Sort.Order.asc("id"));
        assertThat(result).extracting(city -> city.getCityKey()).containsExactly("city-key");
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAll_emptyPage_returnsEmptyList() {
        when(jpaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<CityEntity>(List.of()));

        assertThat(repository.findAll("state-key", null, 1, 30)).isEmpty();
    }
}
