package com.pulsepass.eventservice.api.schemas;

import com.pulsepass.eventservice.application.dtos.input.CreateEventDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import org.hibernate.validator.constraints.UUID;

public record CreateEventSchema(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 600) String description,
        @NotBlank @Size(max = 255) String venueName,
        @NotBlank @Size(max = 255) String address,
        @NotBlank @UUID(allowNil = false, letterCase = UUID.LetterCase.INSENSITIVE) String cityKey,
        @NotBlank @Size(max = 2048) @Pattern(regexp = "^https?://\\S+$") String coverImageUrl,
        @NotNull OffsetDateTime startsAt,
        OffsetDateTime gatesOpenAt,
        @NotNull OffsetDateTime salesOpenAt
) {

    public CreateEventDTO toDTO() {
        return new CreateEventDTO(
                name,
                description,
                venueName,
                address,
                cityKey,
                coverImageUrl,
                startsAt.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime().truncatedTo(ChronoUnit.MILLIS),
                gatesOpenAt == null
                        ? null
                        : gatesOpenAt.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime()
                                .truncatedTo(ChronoUnit.MILLIS),
                salesOpenAt.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime().truncatedTo(ChronoUnit.MILLIS)
        );
    }
}
