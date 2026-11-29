package com.pulsepass.eventservice.unit.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.application.services.StateCityService;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.domain.exceptions.StateNotFoundException;
import com.pulsepass.eventservice.domain.repositories.CityRepository;
import com.pulsepass.eventservice.domain.repositories.StateRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StateCityServiceTest {

    @Mock
    private StateRepository stateRepository;

    @Mock
    private CityRepository cityRepository;

    private StateCityService service;

    @BeforeEach
    void setUp() {
        service = new StateCityService(stateRepository, cityRepository);
    }

    @Test
    void listStateCities_existingState_returnsRepositoryResultFilteredByStateAndName() {
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null);
        var cities = List.of(new City(10L, "city-key", state, 4314902, "Porto Alegre", null, null));
        when(stateRepository.findByStateKey("state-key")).thenReturn(Optional.of(state));
        when(cityRepository.findAll("state-key", "Porto", 2, 5)).thenReturn(cities);

        var result = service.listStateCities("state-key", "Porto", 2, 5);

        assertThat(result).isSameAs(cities);
        verify(cityRepository).findAll("state-key", "Porto", 2, 5);
    }

    @Test
    void listStateCities_missingState_throwsStateNotFound() {
        when(stateRepository.findByStateKey("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listStateCities("missing", null, 1, 30))
                .isInstanceOf(StateNotFoundException.class);

        verifyNoInteractions(cityRepository);
    }
}
