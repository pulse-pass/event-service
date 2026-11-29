package com.pulsepass.eventservice.api.controllers;

import com.pulsepass.eventservice.api.responses.CreateEventResponse;
import com.pulsepass.eventservice.api.responses.GetEventResponse;
import com.pulsepass.eventservice.api.responses.ListEventsResponse;
import com.pulsepass.eventservice.api.responses.UpdateEventResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginatedResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginationResponse;
import com.pulsepass.eventservice.api.schemas.CreateEventSchema;
import com.pulsepass.eventservice.api.schemas.UpdateEventSchema;
import com.pulsepass.eventservice.api.validators.InternalRequestValidator;
import com.pulsepass.eventservice.application.services.EventService;
import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventController {

    private final EventService eventService;
    private final InternalRequestValidator internalRequestValidator;

    public EventController(EventService eventService, InternalRequestValidator internalRequestValidator) {
        this.eventService = eventService;
        this.internalRequestValidator = internalRequestValidator;
    }

    @PostMapping("/event/organizations/{organization_key}/events")
    public ResponseEntity<CreateEventResponse> createEvent(
            @RequestHeader(value = "selected-agent-key", required = false) String selectedAgentKey,
            @PathVariable("organization_key") String organizationKey,
            @Valid @RequestBody CreateEventSchema request
    ) {
        internalRequestValidator.validateSelectedAgentKey(selectedAgentKey);
        var event = eventService.createEvent(selectedAgentKey, organizationKey, request.toDTO());
        return ResponseEntity.status(201).body(CreateEventResponse.fromEntity(event));
    }

    @PutMapping("/event/organizations/{organization_key}/events/{event_key}")
    public ResponseEntity<UpdateEventResponse> updateEvent(
            @RequestHeader(value = "selected-agent-key", required = false) String selectedAgentKey,
            @PathVariable("organization_key") String organizationKey,
            @PathVariable("event_key") String eventKey,
            @Valid @RequestBody UpdateEventSchema request
    ) {
        internalRequestValidator.validateSelectedAgentKey(selectedAgentKey);
        var event = eventService.updateEvent(selectedAgentKey, organizationKey, eventKey, request.toDTO());
        return ResponseEntity.ok(UpdateEventResponse.fromEntity(event));
    }

    @GetMapping("/event/organizations/{organization_key}/events/{event_key}")
    public ResponseEntity<GetEventResponse> getEvent(
            @RequestHeader(value = "selected-agent-key", required = false) String selectedAgentKey,
            @PathVariable("organization_key") String organizationKey,
            @PathVariable("event_key") String eventKey
    ) {
        internalRequestValidator.validateSelectedAgentKey(selectedAgentKey);
        var event = eventService.getEvent(selectedAgentKey, organizationKey, eventKey);
        return ResponseEntity.ok(GetEventResponse.fromEntity(event));
    }

    @GetMapping("/event/organizations/{organization_key}/events")
    public ResponseEntity<PaginatedResponse<ListEventsResponse>> listEvents(
            @RequestHeader(value = "selected-agent-key", required = false) String selectedAgentKey,
            @PathVariable("organization_key") String organizationKey,
            @RequestParam(name = "event_status", required = false) EventStatusEnum eventStatus,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") @Min(1) Integer page,
            @RequestParam(name = "page_size", defaultValue = "30") @Min(1) @Max(100) Integer pageSize
    ) {
        internalRequestValidator.validateSelectedAgentKey(selectedAgentKey);
        var events = eventService.listEvents(selectedAgentKey, organizationKey, eventStatus, name, page, pageSize);
        var data = events.stream().map(ListEventsResponse::fromEntity).toList();
        return ResponseEntity.ok(new PaginatedResponse<>(data, new PaginationResponse(page, pageSize)));
    }
}
