package com.pulsepass.eventservice.api.responses;

import com.pulsepass.eventservice.api.responses.definitions.CityResponse;
import com.pulsepass.eventservice.domain.entities.Event;
import java.time.Instant;
import java.time.ZoneOffset;

public record GetEventResponse(
        String eventKey,
        String organizationKey,
        String name,
        String description,
        String venueName,
        String address,
        String coverImageUrl,
        Instant startsAt,
        Instant gatesOpenAt,
        Instant salesOpenAt,
        String eventStatus,
        CityResponse city,
        Instant createdAt,
        Instant updatedAt
) {

    public static GetEventResponse fromEntity(Event event) {
        var gatesOpenAt = event.getGatesOpenAt();
        return new GetEventResponse(
                event.getEventKey(),
                event.getOrganizationKey(),
                event.getName(),
                event.getDescription(),
                event.getVenueName(),
                event.getAddress(),
                event.getCoverImageUrl(),
                event.getStartsAt().toInstant(ZoneOffset.UTC),
                gatesOpenAt == null ? null : gatesOpenAt.toInstant(ZoneOffset.UTC),
                event.getSalesOpenAt().toInstant(ZoneOffset.UTC),
                event.getEventStatus().getEnumerator(),
                CityResponse.fromEntity(event.getCity()),
                event.getCreatedAt().toInstant(ZoneOffset.UTC),
                event.getUpdatedAt().toInstant(ZoneOffset.UTC)
        );
    }
}
