package com.pulsepass.eventservice.unit.api.controllers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pulsepass.eventservice.api.controllers.StateCityController;
import com.pulsepass.eventservice.api.exceptions.GlobalExceptionHandler;
import com.pulsepass.eventservice.application.services.StateCityService;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.exceptions.StateNotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StateCityController.class)
@Import(GlobalExceptionHandler.class)
@TestPropertySource(properties = {
        "spring.messages.basename=messages",
        "spring.messages.fallback-to-system-locale=false"
})
class StateCityControllerTest {

    private static final String CITIES_URL = "/event/states/{state_key}/cities";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StateCityService stateCityService;

    @Test
    void listStateCities_nameAndPage_returns200WithItemsAndPagination() throws Exception {
        when(stateCityService.listStateCities("state-key", "Porto", 2, 5)).thenReturn(List.of(
                new City(10L, "city-key", null, 4314902, "Porto Alegre", null, null)));

        mockMvc.perform(get(CITIES_URL, "state-key").param("name", "Porto").param("page", "2").param("page_size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].city_key").value("city-key"))
                .andExpect(jsonPath("$.data[0].name").value("Porto Alegre"))
                .andExpect(jsonPath("$.pagination.page").value(2))
                .andExpect(jsonPath("$.pagination.page_size").value(5));
    }

    @Test
    void listStateCities_noOptionalParameters_usesDefaultsAndNoNameFilter() throws Exception {
        when(stateCityService.listStateCities("state-key", null, 1, 30)).thenReturn(List.of());

        mockMvc.perform(get(CITIES_URL, "state-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));

        verify(stateCityService).listStateCities("state-key", null, 1, 30);
    }

    @Test
    void listStateCities_unknownState_returns404WithEvt00001() throws Exception {
        when(stateCityService.listStateCities("missing", null, 1, 30)).thenThrow(new StateNotFoundException());

        mockMvc.perform(get(CITIES_URL, "missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EVT00001"))
                .andExpect(jsonPath("$.message").value("The state was not found."));
    }

    @Test
    void listStateCities_pageSizeAboveLimit_returns400WithParameterField() throws Exception {
        mockMvc.perform(get(CITIES_URL, "state-key").param("page_size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.extra_fields[0].field").value("page_size"))
                .andExpect(jsonPath("$.extra_fields[0].error").value("SIZE"));

        verifyNoInteractions(stateCityService);
    }
}
