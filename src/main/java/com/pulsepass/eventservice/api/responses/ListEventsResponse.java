package com.pulsepass.eventservice.api.responses;

import com.pulsepass.eventservice.api.responses.definitions.CityResponse;
import com.pulsepass.eventservice.domain.entities.Event;
import java.time.Instant;
import java.time.ZoneOffset;

public record ListEventsResponse(
        String eventKey,
        String name,
        String venueName,
        String coverImageUrl,
        Instant startsAt,
        Instant salesOpenAt,
        String eventStatus,
        CityResponse city,
        Instant createdAt,
        Instant updatedAt
) {

    public static ListEventsResponse fromEntity(Event event) {
        return new ListEventsResponse(
                event.getEventKey(),
                event.getName(),
                event.getVenueName(),
                event.getCoverImageUrl(),
                event.getStartsAt().toInstant(ZoneOffset.UTC),
                event.getSalesOpenAt().toInstant(ZoneOffset.UTC),
                event.getEventStatus().getEnumerator(),
                CityResponse.fromEntity(event.getCity()),
                event.getCreatedAt().toInstant(ZoneOffset.UTC),
                event.getUpdatedAt().toInstant(ZoneOffset.UTC)
        );
    }
}
