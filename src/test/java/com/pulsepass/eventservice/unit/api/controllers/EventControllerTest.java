package com.pulsepass.eventservice.unit.api.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pulsepass.eventservice.api.controllers.EventController;
import com.pulsepass.eventservice.api.exceptions.GlobalExceptionHandler;
import com.pulsepass.eventservice.api.validators.InternalRequestValidator;
import com.pulsepass.eventservice.application.dtos.input.CreateEventDTO;
import com.pulsepass.eventservice.application.dtos.input.UpdateEventDTO;
import com.pulsepass.eventservice.application.services.EventService;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.domain.exceptions.EventNotFoundException;
import com.pulsepass.eventservice.domain.exceptions.ForbiddenOrganizationAccessException;
import com.pulsepass.eventservice.domain.exceptions.SalesOpeningNotInFutureException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventController.class)
@Import({GlobalExceptionHandler.class, InternalRequestValidator.class})
@TestPropertySource(properties = {
        "spring.messages.basename=messages",
        "spring.messages.fallback-to-system-locale=false",
        "app.internal-token=internal-secret"
})
class EventControllerTest {

    private static final String EVENTS_URL = "/event/organizations/{organization_key}/events";
    private static final String EVENT_URL = "/event/organizations/{organization_key}/events/{event_key}";
    private static final String AGENT_HEADER = "selected-agent-key";
    private static final String AGENT_KEY = "legal-person-key";
    private static final String ORGANIZATION_KEY = "organization-key";
    private static final String EVENT_KEY = "event-key";
    private static final String CITY_KEY = "7b0f5e6a-1c3d-4e8f-9a2b-0d1e2f3a4b5c";
    private static final String BODY = """
            {
              "name": "Rock Night",
              "description": "A night of rock",
              "venue_name": "Arena",
              "address": "Main Street 1",
              "city_key": "7b0f5e6a-1c3d-4e8f-9a2b-0d1e2f3a4b5c",
              "cover_image_url": "https://cdn.example.com/cover.png",
              "starts_at": "2026-12-20T21:00:00-03:00",
              "gates_open_at": "2026-12-20T19:30:00-03:00",
              "sales_open_at": "2026-10-01T12:00:00Z"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    private static Event event() {
        var created = LocalDateTime.of(2026, 5, 6, 7, 8);
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", created, created);
        var city = new City(10L, CITY_KEY, state, 4314902, "Porto Alegre", created, created);
        return new Event(
                5L, EVENT_KEY, ORGANIZATION_KEY, city, "Rock Night", "A night of rock", "Arena", "Main Street 1",
                "https://cdn.example.com/cover.png", LocalDateTime.of(2026, 12, 20, 21, 0), null,
                LocalDateTime.of(2026, 10, 1, 12, 0), new EventStatus(1L, "DRAFT", created), created, created);
    }

    @Test
    void createEvent_validRequest_returns201WithEventAndForwardsUtcDates() throws Exception {
        when(eventService.createEvent(eq(AGENT_KEY), eq(ORGANIZATION_KEY), any(CreateEventDTO.class)))
                .thenReturn(event());

        mockMvc.perform(post(EVENTS_URL, ORGANIZATION_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.event_key").value(EVENT_KEY))
                .andExpect(jsonPath("$.organization_key").value(ORGANIZATION_KEY))
                .andExpect(jsonPath("$.event_status").value("DRAFT"))
                .andExpect(jsonPath("$.starts_at").value("2026-12-20T21:00:00Z"))
                .andExpect(jsonPath("$.city.city_key").value(CITY_KEY))
                .andExpect(jsonPath("$.city.state.acronym").value("RS"))
                .andExpect(jsonPath("$.created_at").doesNotExist())
                .andExpect(jsonPath("$.updated_at").doesNotExist());

        ArgumentCaptor<CreateEventDTO> captor = ArgumentCaptor.forClass(CreateEventDTO.class);
        verify(eventService).createEvent(eq(AGENT_KEY), eq(ORGANIZATION_KEY), captor.capture());
        assertThat(captor.getValue().startsAt())
                .isEqualTo(LocalDateTime.of(2026, 12, 20, 21, 0).plusHours(3));
        assertThat(captor.getValue().salesOpenAt())
                .isEqualTo(LocalDateTime.of(2026, 10, 1, 12, 0));
    }

    @Test
    void createEvent_missingSelectedAgentKey_returns401WithoutCallingService() throws Exception {
        mockMvc.perform(post(EVENTS_URL, ORGANIZATION_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("GEN00401"));

        verifyNoInteractions(eventService);
    }

    @Test
    void createEvent_missingRequiredField_returns400WithField() throws Exception {
        mockMvc.perform(post(EVENTS_URL, ORGANIZATION_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"name\": \"Rock Night\",", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("GEN00400"))
                .andExpect(jsonPath("$.extra_fields[0].field").value("name"))
                .andExpect(jsonPath("$.extra_fields[0].error").value("REQUIRED"));

        verifyNoInteractions(eventService);
    }

    @Test
    void createEvent_dateWithoutOffset_returns400WithBodyField() throws Exception {
        mockMvc.perform(post(EVENTS_URL, ORGANIZATION_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("2026-12-20T21:00:00-03:00", "2026-12-20T21:00:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.extra_fields[0].field").value("body"))
                .andExpect(jsonPath("$.extra_fields[0].error").value("INVALID_FORMAT"));

        verifyNoInteractions(eventService);
    }

    @Test
    void createEvent_forbiddenOrganization_returns403() throws Exception {
        when(eventService.createEvent(eq(AGENT_KEY), eq(ORGANIZATION_KEY), any(CreateEventDTO.class)))
                .thenThrow(new ForbiddenOrganizationAccessException());

        mockMvc.perform(post(EVENTS_URL, ORGANIZATION_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("GEN00403"));
    }

    @Test
    void createEvent_businessRuleViolation_returns422() throws Exception {
        when(eventService.createEvent(eq(AGENT_KEY), eq(ORGANIZATION_KEY), any(CreateEventDTO.class)))
                .thenThrow(new SalesOpeningNotInFutureException());

        mockMvc.perform(post(EVENTS_URL, ORGANIZATION_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("EVT00004"));
    }

    @Test
    void updateEvent_validRequest_returns200WithEvent() throws Exception {
        when(eventService.updateEvent(eq(AGENT_KEY), eq(ORGANIZATION_KEY), eq(EVENT_KEY), any(UpdateEventDTO.class)))
                .thenReturn(event());

        mockMvc.perform(put(EVENT_URL, ORGANIZATION_KEY, EVENT_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.event_key").value(EVENT_KEY))
                .andExpect(jsonPath("$.created_at").doesNotExist())
                .andExpect(jsonPath("$.updated_at").doesNotExist());
    }

    @Test
    void updateEvent_missingSelectedAgentKey_returns401WithoutCallingService() throws Exception {
        mockMvc.perform(put(EVENT_URL, ORGANIZATION_KEY, EVENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("GEN00401"));

        verifyNoInteractions(eventService);
    }

    @Test
    void updateEvent_invalidCoverImageUrl_returns400WithField() throws Exception {
        mockMvc.perform(put(EVENT_URL, ORGANIZATION_KEY, EVENT_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("https://cdn.example.com/cover.png", "not a url")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.extra_fields[0].field").value("cover_image_url"))
                .andExpect(jsonPath("$.extra_fields[0].error").value("INVALID_FORMAT"));

        verifyNoInteractions(eventService);
    }

    @Test
    void updateEvent_unknownEvent_returns404WithEvt00003() throws Exception {
        when(eventService.updateEvent(eq(AGENT_KEY), eq(ORGANIZATION_KEY), eq(EVENT_KEY), any(UpdateEventDTO.class)))
                .thenThrow(new EventNotFoundException());

        mockMvc.perform(put(EVENT_URL, ORGANIZATION_KEY, EVENT_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EVT00003"));
    }

    @Test
    void getEvent_existing_returns200WithEvent() throws Exception {
        when(eventService.getEvent(AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY)).thenReturn(event());

        mockMvc.perform(get(EVENT_URL, ORGANIZATION_KEY, EVENT_KEY).header(AGENT_HEADER, AGENT_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.event_key").value(EVENT_KEY))
                .andExpect(jsonPath("$.name").value("Rock Night"))
                .andExpect(jsonPath("$.gates_open_at").isEmpty())
                .andExpect(jsonPath("$.city.name").value("Porto Alegre"));
    }

    @Test
    void getEvent_missingSelectedAgentKey_returns401WithoutCallingService() throws Exception {
        mockMvc.perform(get(EVENT_URL, ORGANIZATION_KEY, EVENT_KEY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("GEN00401"));

        verifyNoInteractions(eventService);
    }

    @Test
    void getEvent_unknownEvent_returns404WithEvt00003() throws Exception {
        when(eventService.getEvent(AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY)).thenThrow(new EventNotFoundException());

        mockMvc.perform(get(EVENT_URL, ORGANIZATION_KEY, EVENT_KEY).header(AGENT_HEADER, AGENT_KEY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EVT00003"));
    }

    @Test
    void listEvents_filtersAndPage_returns200WithItemsAndPagination() throws Exception {
        when(eventService.listEvents(AGENT_KEY, ORGANIZATION_KEY, EventStatusEnum.DRAFT, "Rock", 2, 5))
                .thenReturn(List.of(event()));

        mockMvc.perform(get(EVENTS_URL, ORGANIZATION_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .param("event_status", "DRAFT")
                        .param("name", "Rock")
                        .param("page", "2")
                        .param("page_size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].event_key").value(EVENT_KEY))
                .andExpect(jsonPath("$.data[0].event_status").value("DRAFT"))
                .andExpect(jsonPath("$.data[0].city.state.acronym").value("RS"))
                .andExpect(jsonPath("$.pagination.page").value(2))
                .andExpect(jsonPath("$.pagination.page_size").value(5));
    }

    @Test
    void listEvents_noOptionalParameters_usesDefaultsAndNoFilters() throws Exception {
        when(eventService.listEvents(AGENT_KEY, ORGANIZATION_KEY, null, null, 1, 30)).thenReturn(List.of());

        mockMvc.perform(get(EVENTS_URL, ORGANIZATION_KEY).header(AGENT_HEADER, AGENT_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0))
                .andExpect(jsonPath("$.pagination.page").value(1))
                .andExpect(jsonPath("$.pagination.page_size").value(30));

        verify(eventService).listEvents(AGENT_KEY, ORGANIZATION_KEY, null, null, 1, 30);
    }

    @Test
    void listEvents_missingSelectedAgentKey_returns401WithoutCallingService() throws Exception {
        mockMvc.perform(get(EVENTS_URL, ORGANIZATION_KEY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("GEN00401"));

        verifyNoInteractions(eventService);
    }

    @Test
    void listEvents_unknownEventStatus_returns400WithParameterField() throws Exception {
        mockMvc.perform(get(EVENTS_URL, ORGANIZATION_KEY)
                        .header(AGENT_HEADER, AGENT_KEY)
                        .param("event_status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.extra_fields[0].field").value("event_status"))
                .andExpect(jsonPath("$.extra_fields[0].error").value("INVALID_FORMAT"));

        verifyNoInteractions(eventService);
    }

    @ParameterizedTest
    @CsvSource({
            "page,0", "page_size,0", "page_size,101"
    })
    void listEvents_outOfRangeParameter_returns400WithParameterField(String name, String value) throws Exception {
        mockMvc.perform(get(EVENTS_URL, ORGANIZATION_KEY).header(AGENT_HEADER, AGENT_KEY).param(name, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.extra_fields[0].field").value(name))
                .andExpect(jsonPath("$.extra_fields[0].error").value("SIZE"));

        verifyNoInteractions(eventService);
    }
}
