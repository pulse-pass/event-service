package com.pulsepass.eventservice.application.dtos.input;

import java.time.LocalDateTime;

public record UpdateEventDTO(
        String name,
        String description,
        String venueName,
        String address,
        String cityKey,
        String coverImageUrl,
        LocalDateTime startsAt,
        LocalDateTime gatesOpenAt,
        LocalDateTime salesOpenAt
) {
}
