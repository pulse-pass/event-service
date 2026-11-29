package com.pulsepass.eventservice.unit.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.application.services.StateService;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.domain.repositories.StateRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StateServiceTest {

    @Mock
    private StateRepository stateRepository;

    private StateService service;

    @BeforeEach
    void setUp() {
        service = new StateService(stateRepository);
    }

    @Test
    void listStates_pageParameters_returnsRepositoryResult() {
        var states = List.of(new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null));
        when(stateRepository.findAll(2, 5)).thenReturn(states);

        var result = service.listStates(2, 5);

        assertThat(result).isSameAs(states);
        verify(stateRepository).findAll(2, 5);
    }
}
