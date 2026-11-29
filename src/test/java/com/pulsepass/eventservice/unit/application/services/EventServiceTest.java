package com.pulsepass.eventservice.unit.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.application.dtos.input.CreateEventDTO;
import com.pulsepass.eventservice.application.dtos.input.UpdateEventDTO;
import com.pulsepass.eventservice.application.services.EventService;
import com.pulsepass.eventservice.common.DateHandlers;
import com.pulsepass.eventservice.domain.UnitOfWork;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventHistory;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import com.pulsepass.eventservice.domain.entities.State;
import com.pulsepass.eventservice.domain.exceptions.CityNotFoundException;
import com.pulsepass.eventservice.domain.exceptions.EventNotEditableException;
import com.pulsepass.eventservice.domain.exceptions.EventNotFoundException;
import com.pulsepass.eventservice.domain.exceptions.ForbiddenOrganizationAccessException;
import com.pulsepass.eventservice.domain.exceptions.GatesOpeningAfterStartException;
import com.pulsepass.eventservice.domain.exceptions.OrganizationNotFoundException;
import com.pulsepass.eventservice.domain.exceptions.OrganizationRetrievalException;
import com.pulsepass.eventservice.domain.exceptions.SalesOpeningAfterStartException;
import com.pulsepass.eventservice.domain.exceptions.SalesOpeningNotInFutureException;
import com.pulsepass.eventservice.domain.gateways.organization.OrganizationGateway;
import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationInputDTO;
import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationOutputDTO;
import com.pulsepass.eventservice.domain.repositories.CityRepository;
import com.pulsepass.eventservice.domain.repositories.EventHistoryRepository;
import com.pulsepass.eventservice.domain.repositories.EventRepository;
import com.pulsepass.eventservice.domain.repositories.EventStatusRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    private static final String AGENT_KEY = "legal-person-key";
    private static final String ORGANIZATION_KEY = "organization-key";
    private static final String EVENT_KEY = "event-key";
    private static final String CITY_KEY = "city-key";
    private static final LocalDateTime NOW = DateHandlers.nowUtc();
    private static final LocalDateTime STARTS_AT = NOW.plusDays(60);
    private static final LocalDateTime GATES_OPEN_AT = NOW.plusDays(60).minusHours(2);
    private static final LocalDateTime SALES_OPEN_AT = NOW.plusDays(30);

    @Mock
    private UnitOfWork unitOfWork;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventStatusRepository eventStatusRepository;

    @Mock
    private EventHistoryRepository eventHistoryRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private OrganizationGateway organizationGateway;

    private EventService service;
    private City city;
    private EventStatus draftStatus;

    @BeforeEach
    void setUp() {
        service = new EventService(
                unitOfWork, eventRepository, eventStatusRepository, eventHistoryRepository, cityRepository,
                organizationGateway);
        var state = new State(1L, "state-key", 43, "RS", "Rio Grande do Sul", NOW, NOW);
        city = new City(10L, CITY_KEY, state, 4314902, "Porto Alegre", NOW, NOW);
        draftStatus = new EventStatus(1L, "DRAFT", NOW);
    }

    private static GetOrganizationOutputDTO organization(String legalPersonKey, String organizationStatus) {
        return new GetOrganizationOutputDTO(ORGANIZATION_KEY, legalPersonKey, organizationStatus);
    }

    private void approvedOrganization() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenReturn(organization(AGENT_KEY, "APPROVED"));
    }

    private static CreateEventDTO createDto(
            LocalDateTime startsAt, LocalDateTime gatesOpenAt, LocalDateTime salesOpenAt) {
        return new CreateEventDTO(
                "Rock Night", "A night of rock", "Arena", "Main Street 1", CITY_KEY,
                "https://cdn.example.com/cover.png", startsAt, gatesOpenAt, salesOpenAt);
    }

    private static UpdateEventDTO updateDto(
            LocalDateTime startsAt, LocalDateTime gatesOpenAt, LocalDateTime salesOpenAt) {
        return new UpdateEventDTO(
                "New Rock Night", "A new night of rock", "New Arena", "Side Street 2", CITY_KEY,
                "https://cdn.example.com/new-cover.png", startsAt, gatesOpenAt, salesOpenAt);
    }

    private Event storedEvent(String organizationKey, LocalDateTime salesOpenAt) {
        var oldCity = new City(11L, "old-city-key", city.getState(), 4304606, "Canoas", NOW, NOW);
        return new Event(
                5L, EVENT_KEY, organizationKey, oldCity, "Rock Night", "A night of rock", "Arena", "Main Street 1",
                "https://cdn.example.com/cover.png", STARTS_AT, null, salesOpenAt, draftStatus,
                NOW.minusDays(5), NOW.minusDays(5));
    }

    @Test
    void createEvent_validRequest_savesDraftEventWithHistoryInsideTransaction() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        when(eventStatusRepository.findByEnumerator("DRAFT")).thenReturn(Optional.of(draftStatus));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT));

        var order = inOrder(organizationGateway, cityRepository, eventStatusRepository, unitOfWork, eventRepository,
                eventHistoryRepository);
        order.verify(organizationGateway).getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY));
        order.verify(cityRepository).findByCityKey(CITY_KEY);
        order.verify(eventStatusRepository).findByEnumerator("DRAFT");
        order.verify(unitOfWork).begin();
        order.verify(eventRepository).save(any(Event.class));
        order.verify(eventHistoryRepository).save(any(EventHistory.class));
        order.verify(unitOfWork).commit();
        assertThat(result.getEventKey()).hasSize(36);
        assertThat(result.getOrganizationKey()).isEqualTo(ORGANIZATION_KEY);
        assertThat(result.getCity()).isSameAs(city);
        assertThat(result.getName()).isEqualTo("Rock Night");
        assertThat(result.getDescription()).isEqualTo("A night of rock");
        assertThat(result.getVenueName()).isEqualTo("Arena");
        assertThat(result.getAddress()).isEqualTo("Main Street 1");
        assertThat(result.getCoverImageUrl()).isEqualTo("https://cdn.example.com/cover.png");
        assertThat(result.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(result.getGatesOpenAt()).isEqualTo(GATES_OPEN_AT);
        assertThat(result.getSalesOpenAt()).isEqualTo(SALES_OPEN_AT);
        assertThat(result.getEventStatus()).isSameAs(draftStatus);
        assertThat(result.getCreatedAt()).isNull();
        assertThat(result.getUpdatedAt()).isNull();
        ArgumentCaptor<EventHistory> history = ArgumentCaptor.forClass(EventHistory.class);
        verify(eventHistoryRepository).save(history.capture());
        assertThat(history.getValue().getEvent()).isSameAs(result);
        assertThat(history.getValue().getOldStatus()).isNull();
        assertThat(history.getValue().getNewStatus()).isSameAs(draftStatus);
        assertThat(history.getValue().getHistoryData()).contains("\"event_key\":\"" + result.getEventKey() + "\"");
    }

    @Test
    void createEvent_withoutGatesAndSalesOpeningEqualToStart_savesEvent() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        when(eventStatusRepository.findByEnumerator("DRAFT")).thenReturn(Optional.of(draftStatus));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.createEvent(AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, null, STARTS_AT));

        assertThat(result.getGatesOpenAt()).isNull();
        assertThat(result.getSalesOpenAt()).isEqualTo(STARTS_AT);
        verify(unitOfWork).commit();
    }

    @Test
    void createEvent_gatesOpeningEqualToStart_savesEvent() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        when(eventStatusRepository.findByEnumerator("DRAFT")).thenReturn(Optional.of(draftStatus));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.createEvent(AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, STARTS_AT, SALES_OPEN_AT));

        assertThat(result.getGatesOpenAt()).isEqualTo(STARTS_AT);
        verify(unitOfWork).commit();
    }

    @Test
    void createEvent_organizationNotFound_throwsOrganizationNotFoundAndDoesNothingElse() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new OrganizationNotFoundException());

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(OrganizationNotFoundException.class);

        verifyNoInteractions(cityRepository, eventStatusRepository, eventRepository, eventHistoryRepository,
                unitOfWork);
    }

    @Test
    void createEvent_organizationOfAnotherLegalPerson_throwsForbidden() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenReturn(organization("another-legal-person-key", "APPROVED"));

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(ForbiddenOrganizationAccessException.class);

        verifyNoInteractions(cityRepository, eventRepository, unitOfWork);
    }

    @Test
    void createEvent_organizationNotApproved_throwsForbidden() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenReturn(organization(AGENT_KEY, "PENDING"));

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(ForbiddenOrganizationAccessException.class);

        verifyNoInteractions(cityRepository, eventRepository, unitOfWork);
    }

    @Test
    void createEvent_gatewayFailure_throwsOrganizationRetrievalException() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new OrganizationRetrievalException());

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(OrganizationRetrievalException.class);

        verifyNoInteractions(cityRepository, eventRepository, unitOfWork);
    }

    @Test
    void createEvent_unexpectedGatewayFailure_throwsOrganizationRetrievalException() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new IllegalArgumentException("boom"));

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(OrganizationRetrievalException.class);
    }

    @Test
    void createEvent_unknownCity_throwsCityNotFoundBeforeTransaction() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(CityNotFoundException.class);

        verifyNoInteractions(eventRepository, unitOfWork);
    }

    @Test
    void createEvent_salesOpeningEqualToNow_throwsSalesOpeningNotInFuture() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));

        assertThatThrownBy(() -> service.createEvent(AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, null, NOW)))
                .isInstanceOf(SalesOpeningNotInFutureException.class);

        verifyNoInteractions(eventRepository, unitOfWork);
    }

    @Test
    void createEvent_salesOpeningInThePast_throwsSalesOpeningNotInFuture() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, null, NOW.minusDays(1))))
                .isInstanceOf(SalesOpeningNotInFutureException.class);
    }

    @Test
    void createEvent_salesOpeningAfterStart_throwsSalesOpeningAfterStart() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, null, STARTS_AT.plusSeconds(1))))
                .isInstanceOf(SalesOpeningAfterStartException.class);

        verifyNoInteractions(eventRepository, unitOfWork);
    }

    @Test
    void createEvent_gatesOpeningAfterStart_throwsGatesOpeningAfterStart() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, STARTS_AT.plusSeconds(1), SALES_OPEN_AT)))
                .isInstanceOf(GatesOpeningAfterStartException.class);

        verifyNoInteractions(eventRepository, unitOfWork);
    }

    @Test
    void createEvent_missingDraftStatus_throwsIllegalStateBeforeTransaction() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        when(eventStatusRepository.findByEnumerator("DRAFT")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createEvent(
                AGENT_KEY, ORGANIZATION_KEY, createDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Event status DRAFT not found");

        verifyNoInteractions(eventRepository, unitOfWork);
    }

    @Test
    void updateEvent_validRequest_replacesFieldsWithoutWritingHistory() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        var stored = storedEvent(ORGANIZATION_KEY, SALES_OPEN_AT);
        when(eventRepository.findForUpdateByEventKey(EVENT_KEY)).thenReturn(Optional.of(stored));

        var result = service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT.plusDays(1), GATES_OPEN_AT, SALES_OPEN_AT));

        var order = inOrder(organizationGateway, cityRepository, unitOfWork, eventRepository);
        order.verify(organizationGateway).getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY));
        order.verify(cityRepository).findByCityKey(CITY_KEY);
        order.verify(unitOfWork).begin();
        order.verify(eventRepository).findForUpdateByEventKey(EVENT_KEY);
        order.verify(eventRepository).save(stored);
        order.verify(unitOfWork).commit();
        assertThat(result).isSameAs(stored);
        assertThat(result.getCity()).isSameAs(city);
        assertThat(result.getName()).isEqualTo("New Rock Night");
        assertThat(result.getDescription()).isEqualTo("A new night of rock");
        assertThat(result.getVenueName()).isEqualTo("New Arena");
        assertThat(result.getAddress()).isEqualTo("Side Street 2");
        assertThat(result.getCoverImageUrl()).isEqualTo("https://cdn.example.com/new-cover.png");
        assertThat(result.getStartsAt()).isEqualTo(STARTS_AT.plusDays(1));
        assertThat(result.getGatesOpenAt()).isEqualTo(GATES_OPEN_AT);
        assertThat(result.getSalesOpenAt()).isEqualTo(SALES_OPEN_AT);
        assertThat(result.getEventStatus()).isSameAs(draftStatus);
        verifyNoInteractions(eventHistoryRepository, eventStatusRepository);
    }

    @Test
    void updateEvent_organizationNotFound_throwsOrganizationNotFoundAndDoesNothingElse() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new OrganizationNotFoundException());

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(OrganizationNotFoundException.class);

        verifyNoInteractions(cityRepository, eventStatusRepository, eventRepository, eventHistoryRepository,
                unitOfWork);
    }

    @Test
    void updateEvent_gatewayFailure_throwsOrganizationRetrievalException() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new OrganizationRetrievalException());

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(OrganizationRetrievalException.class);

        verifyNoInteractions(cityRepository, eventRepository, unitOfWork);
    }

    @Test
    void updateEvent_organizationNotApproved_throwsForbiddenAndDoesNothingElse() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenReturn(organization(AGENT_KEY, "REJECTED"));

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(ForbiddenOrganizationAccessException.class);

        verifyNoInteractions(cityRepository, eventRepository, unitOfWork);
    }

    @Test
    void updateEvent_unknownCity_throwsCityNotFoundBeforeTransaction() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(CityNotFoundException.class);

        verifyNoInteractions(eventRepository, unitOfWork);
    }

    @Test
    void updateEvent_invalidDates_throwsDateExceptionsBeforeTransaction() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, null, NOW)))
                .isInstanceOf(SalesOpeningNotInFutureException.class);
        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, null, STARTS_AT.plusSeconds(1))))
                .isInstanceOf(SalesOpeningAfterStartException.class);
        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, STARTS_AT.plusSeconds(1), SALES_OPEN_AT)))
                .isInstanceOf(GatesOpeningAfterStartException.class);

        verifyNoInteractions(eventRepository, unitOfWork);
    }

    @Test
    void updateEvent_unknownEvent_throwsEventNotFoundWithoutSavingOrCommitting() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        when(eventRepository.findForUpdateByEventKey(EVENT_KEY)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(EventNotFoundException.class);

        verify(eventRepository, never()).save(any(Event.class));
        verify(unitOfWork, never()).commit();
    }

    @Test
    void updateEvent_eventOfAnotherOrganization_throwsEventNotFoundWithoutSavingOrCommitting() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        when(eventRepository.findForUpdateByEventKey(EVENT_KEY))
                .thenReturn(Optional.of(storedEvent("another-organization-key", SALES_OPEN_AT)));

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(EventNotFoundException.class);

        verify(eventRepository, never()).save(any(Event.class));
        verify(unitOfWork, never()).commit();
    }

    @Test
    void updateEvent_salesAlreadyOpened_throwsEventNotEditableWithoutSavingOrCommitting() {
        approvedOrganization();
        when(cityRepository.findByCityKey(CITY_KEY)).thenReturn(Optional.of(city));
        when(eventRepository.findForUpdateByEventKey(EVENT_KEY))
                .thenReturn(Optional.of(storedEvent(ORGANIZATION_KEY, NOW.minusMinutes(1))));

        assertThatThrownBy(() -> service.updateEvent(
                AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY, updateDto(STARTS_AT, GATES_OPEN_AT, SALES_OPEN_AT)))
                .isInstanceOf(EventNotEditableException.class);

        verify(eventRepository, never()).save(any(Event.class));
        verify(unitOfWork, never()).commit();
    }

    @Test
    void getEvent_ownEvent_returnsEvent() {
        approvedOrganization();
        var stored = storedEvent(ORGANIZATION_KEY, SALES_OPEN_AT);
        when(eventRepository.findByEventKey(EVENT_KEY)).thenReturn(Optional.of(stored));

        var result = service.getEvent(AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY);

        assertThat(result).isSameAs(stored);
        verifyNoInteractions(unitOfWork);
    }

    @Test
    void getEvent_organizationOfAnotherLegalPerson_throwsForbidden() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenReturn(organization("another-legal-person-key", "APPROVED"));

        assertThatThrownBy(() -> service.getEvent(AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY))
                .isInstanceOf(ForbiddenOrganizationAccessException.class);

        verifyNoInteractions(eventRepository);
    }

    @Test
    void getEvent_organizationNotFound_throwsOrganizationNotFound() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new OrganizationNotFoundException());

        assertThatThrownBy(() -> service.getEvent(AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY))
                .isInstanceOf(OrganizationNotFoundException.class);

        verifyNoInteractions(eventRepository);
    }

    @Test
    void getEvent_unknownEvent_throwsEventNotFound() {
        approvedOrganization();
        when(eventRepository.findByEventKey(EVENT_KEY)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getEvent(AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY))
                .isInstanceOf(EventNotFoundException.class);
    }

    @Test
    void getEvent_eventOfAnotherOrganization_throwsEventNotFound() {
        approvedOrganization();
        when(eventRepository.findByEventKey(EVENT_KEY))
                .thenReturn(Optional.of(storedEvent("another-organization-key", SALES_OPEN_AT)));

        assertThatThrownBy(() -> service.getEvent(AGENT_KEY, ORGANIZATION_KEY, EVENT_KEY))
                .isInstanceOf(EventNotFoundException.class);
    }

    @Test
    void listEvents_filters_returnsRepositoryPageFilteredByRouteOrganization() {
        approvedOrganization();
        var stored = storedEvent(ORGANIZATION_KEY, SALES_OPEN_AT);
        when(eventRepository.findAll(ORGANIZATION_KEY, EventStatusEnum.DRAFT, "Rock", 2, 5))
                .thenReturn(List.of(stored));

        var result = service.listEvents(AGENT_KEY, ORGANIZATION_KEY, EventStatusEnum.DRAFT, "Rock", 2, 5);

        assertThat(result).containsExactly(stored);
    }

    @Test
    void listEvents_organizationNotFound_throwsOrganizationNotFound() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new OrganizationNotFoundException());

        assertThatThrownBy(() -> service.listEvents(AGENT_KEY, ORGANIZATION_KEY, null, null, 1, 30))
                .isInstanceOf(OrganizationNotFoundException.class);

        verifyNoInteractions(eventRepository);
    }

    @Test
    void listEvents_gatewayFailure_throwsOrganizationRetrievalException() {
        when(organizationGateway.getOrganization(new GetOrganizationInputDTO(ORGANIZATION_KEY)))
                .thenThrow(new OrganizationRetrievalException());

        assertThatThrownBy(() -> service.listEvents(AGENT_KEY, ORGANIZATION_KEY, null, null, 1, 30))
                .isInstanceOf(OrganizationRetrievalException.class);

        verifyNoInteractions(eventRepository);
    }
}
