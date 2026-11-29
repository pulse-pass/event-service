package com.pulsepass.eventservice.application.services;

import com.pulsepass.eventservice.application.dtos.input.CreateEventDTO;
import com.pulsepass.eventservice.application.dtos.input.UpdateEventDTO;
import com.pulsepass.eventservice.common.DateHandlers;
import com.pulsepass.eventservice.domain.UnitOfWork;
import com.pulsepass.eventservice.domain.entities.City;
import com.pulsepass.eventservice.domain.entities.Event;
import com.pulsepass.eventservice.domain.entities.EventHistory;
import com.pulsepass.eventservice.domain.entities.EventStatus;
import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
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
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    private static final String APPROVED_ORGANIZATION_STATUS = "APPROVED";

    private final UnitOfWork unitOfWork;
    private final EventRepository eventRepository;
    private final EventStatusRepository eventStatusRepository;
    private final EventHistoryRepository eventHistoryRepository;
    private final CityRepository cityRepository;
    private final OrganizationGateway organizationGateway;

    public EventService(
            UnitOfWork unitOfWork,
            EventRepository eventRepository,
            EventStatusRepository eventStatusRepository,
            EventHistoryRepository eventHistoryRepository,
            CityRepository cityRepository,
            OrganizationGateway organizationGateway
    ) {
        this.unitOfWork = unitOfWork;
        this.eventRepository = eventRepository;
        this.eventStatusRepository = eventStatusRepository;
        this.eventHistoryRepository = eventHistoryRepository;
        this.cityRepository = cityRepository;
        this.organizationGateway = organizationGateway;
    }

    private void validateOrganizationAccess(String selectedAgentKey, String organizationKey) {
        logger.info("EventService.validateOrganizationAccess - Validating the organization access");

        GetOrganizationOutputDTO organization;
        try {
            organization = organizationGateway.getOrganization(new GetOrganizationInputDTO(organizationKey));
        } catch (OrganizationNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("EventService.validateOrganizationAccess - Organization retrieval failed", ex);
            throw new OrganizationRetrievalException();
        }

        if (!organization.legalPersonKey().equals(selectedAgentKey)) {
            logger.warn(
                    "EventService.validateOrganizationAccess - Organization belongs to another legal person {}",
                    Map.of("organization_key", organization.organizationKey())
            );
            throw new ForbiddenOrganizationAccessException();
        }
        if (!APPROVED_ORGANIZATION_STATUS.equals(organization.organizationStatus())) {
            logger.warn(
                    "EventService.validateOrganizationAccess - Organization is not approved {}",
                    Map.of(
                            "organization_key", organization.organizationKey(),
                            "organization_status", organization.organizationStatus()
                    )
            );
            throw new ForbiddenOrganizationAccessException();
        }
    }

    private void validateEventDates(
            LocalDateTime now,
            LocalDateTime startsAt,
            LocalDateTime gatesOpenAt,
            LocalDateTime salesOpenAt) {
        if (!salesOpenAt.isAfter(now)) {
            logger.warn("EventService.validateEventDates - Sales opening is not in the future");
            throw new SalesOpeningNotInFutureException();
        }
        if (salesOpenAt.isAfter(startsAt)) {
            logger.warn("EventService.validateEventDates - Sales opening is after the event start");
            throw new SalesOpeningAfterStartException();
        }
        if (gatesOpenAt != null && gatesOpenAt.isAfter(startsAt)) {
            logger.warn("EventService.validateEventDates - Gates opening is after the event start");
            throw new GatesOpeningAfterStartException();
        }
    }

    public Event createEvent(String selectedAgentKey, String organizationKey, CreateEventDTO dto) {
        logger.info("EventService.createEvent - Starting");

        validateOrganizationAccess(selectedAgentKey, organizationKey);

        final City city = cityRepository.findByCityKey(dto.cityKey()).orElseThrow(() -> {
            logger.warn("EventService.createEvent - City not found");
            return new CityNotFoundException();
        });
        var now = DateHandlers.nowUtc();
        validateEventDates(now, dto.startsAt(), dto.gatesOpenAt(), dto.salesOpenAt());

        EventStatus draftStatus = eventStatusRepository
                .findByEnumerator(EventStatusEnum.DRAFT.name())
                .orElseThrow(() -> new IllegalStateException("Event status DRAFT not found"));

        unitOfWork.begin();

        var event = eventRepository.save(new Event(
                UUID.randomUUID().toString(),
                organizationKey,
                city,
                dto.name(),
                dto.description(),
                dto.venueName(),
                dto.address(),
                dto.coverImageUrl(),
                dto.startsAt(),
                dto.gatesOpenAt(),
                dto.salesOpenAt(),
                draftStatus
        ));

        eventHistoryRepository.save(EventHistory.fromEvent(event, null));

        unitOfWork.commit();

        logger.info(
                "EventService.createEvent - Successfully finished {}",
                Map.of("event_key", event.getEventKey())
        );
        return event;
    }

    public Event updateEvent(String selectedAgentKey, String organizationKey, String eventKey, UpdateEventDTO dto) {
        logger.info("EventService.updateEvent - Starting");

        validateOrganizationAccess(selectedAgentKey, organizationKey);

        final City city = cityRepository.findByCityKey(dto.cityKey()).orElseThrow(() -> {
            logger.warn("EventService.updateEvent - City not found");
            return new CityNotFoundException();
        });
        var now = DateHandlers.nowUtc();
        validateEventDates(now, dto.startsAt(), dto.gatesOpenAt(), dto.salesOpenAt());

        unitOfWork.begin();

        var event = eventRepository.findForUpdateByEventKey(eventKey).orElseThrow(() -> {
            logger.warn("EventService.updateEvent - Event not found");
            return new EventNotFoundException();
        });
        if (!event.getOrganizationKey().equals(organizationKey)) {
            logger.warn(
                    "EventService.updateEvent - Event belongs to another organization {}",
                    Map.of("event_key", event.getEventKey())
            );
            throw new EventNotFoundException();
        }
        if (!event.getSalesOpenAt().isAfter(now)) {
            logger.warn(
                    "EventService.updateEvent - Sales already opened {}",
                    Map.of("event_key", event.getEventKey())
            );
            throw new EventNotEditableException();
        }

        event.setCity(city);
        event.setName(dto.name());
        event.setDescription(dto.description());
        event.setVenueName(dto.venueName());
        event.setAddress(dto.address());
        event.setCoverImageUrl(dto.coverImageUrl());
        event.setStartsAt(dto.startsAt());
        event.setGatesOpenAt(dto.gatesOpenAt());
        event.setSalesOpenAt(dto.salesOpenAt());
        eventRepository.save(event);

        unitOfWork.commit();

        logger.info(
                "EventService.updateEvent - Successfully finished {}",
                Map.of("event_key", event.getEventKey())
        );
        return event;
    }

    public Event getEvent(String selectedAgentKey, String organizationKey, String eventKey) {
        logger.info("EventService.getEvent - Starting");

        validateOrganizationAccess(selectedAgentKey, organizationKey);

        var event = eventRepository.findByEventKey(eventKey).orElseThrow(() -> {
            logger.warn("EventService.getEvent - Event not found");
            return new EventNotFoundException();
        });
        if (!event.getOrganizationKey().equals(organizationKey)) {
            logger.warn(
                    "EventService.getEvent - Event belongs to another organization {}",
                    Map.of("event_key", event.getEventKey())
            );
            throw new EventNotFoundException();
        }

        logger.info("EventService.getEvent - Successfully finished");
        return event;
    }

    public List<Event> listEvents(
            String selectedAgentKey,
            String organizationKey,
            EventStatusEnum eventStatus,
            String name,
            int page,
            int pageSize) {
        logger.info("EventService.listEvents - Starting");

        validateOrganizationAccess(selectedAgentKey, organizationKey);

        var events = eventRepository.findAll(organizationKey, eventStatus, name, page, pageSize);

        logger.info("EventService.listEvents - Successfully finished");
        return events;
    }
}
