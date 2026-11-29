package com.pulsepass.eventservice.unit.api.controllers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pulsepass.eventservice.api.controllers.StateController;
import com.pulsepass.eventservice.api.exceptions.GlobalExceptionHandler;
import com.pulsepass.eventservice.application.services.StateService;
import com.pulsepass.eventservice.domain.entities.State;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StateController.class)
@Import(GlobalExceptionHandler.class)
@TestPropertySource(properties = {
        "spring.messages.basename=messages",
        "spring.messages.fallback-to-system-locale=false"
})
class StateControllerTest {

    private static final String STATES_URL = "/event/states";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StateService stateService;

    @Test
    void listStates_noParameters_returns200WithItemsAndDefaultPagination() throws Exception {
        when(stateService.listStates(1, 30)).thenReturn(List.of(
                new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", null, null),
                new State(2L, "other-key", 42, "SC", "Santa Catarina", null, null)));

        mockMvc.perform(get(STATES_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].state_key").value("state-key"))
                .andExpect(jsonPath("$.data[0].acronym").value("RS"))
                .andExpect(jsonPath("$.data[0].name").value("Rio Grande do Sul"))
                .andExpect(jsonPath("$.pagination.page").value(1))
                .andExpect(jsonPath("$.pagination.page_size").value(30));
    }

    @Test
    void listStates_pageParameters_forwardsThemToService() throws Exception {
        when(stateService.listStates(2, 5)).thenReturn(List.of());

        mockMvc.perform(get(STATES_URL).param("page", "2").param("page_size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0))
                .andExpect(jsonPath("$.pagination.page").value(2))
                .andExpect(jsonPath("$.pagination.page_size").value(5));

        verify(stateService).listStates(2, 5);
    }

    @ParameterizedTest
    @CsvSource({
            "page,0", "page_size,0", "page_size,101"
    })
    void listStates_outOfRangeParameter_returns400WithParameterField(String name, String value) throws Exception {
        mockMvc.perform(get(STATES_URL).param(name, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("GEN00400"))
                .andExpect(jsonPath("$.extra_fields.length()").value(1))
                .andExpect(jsonPath("$.extra_fields[0].field").value(name))
                .andExpect(jsonPath("$.extra_fields[0].error").value("SIZE"));

        verifyNoInteractions(stateService);
    }

    @Test
    void listStates_nonNumericPage_returns400WithParameterField() throws Exception {
        mockMvc.perform(get(STATES_URL).param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.extra_fields[0].field").value("page"))
                .andExpect(jsonPath("$.extra_fields[0].error").value("INVALID_FORMAT"));

        verifyNoInteractions(stateService);
    }
}
