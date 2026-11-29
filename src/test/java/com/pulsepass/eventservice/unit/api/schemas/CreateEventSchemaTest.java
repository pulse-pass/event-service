package com.pulsepass.eventservice.unit.api.schemas;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.schemas.CreateEventSchema;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateEventSchemaTest {

    private static final String CITY_KEY = "7b0f5e6a-1c3d-4e8f-9a2b-0d1e2f3a4b5c";
    private static final OffsetDateTime STARTS_AT = OffsetDateTime.parse("2026-12-20T21:00:00-03:00");
    private static final OffsetDateTime GATES_OPEN_AT = OffsetDateTime.parse("2026-12-20T19:30:00-03:00");
    private static final OffsetDateTime SALES_OPEN_AT = OffsetDateTime.parse("2026-10-01T12:00:00Z");

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    private static CreateEventSchema schema(
            String name, String cityKey, String coverImageUrl, OffsetDateTime startsAt) {
        return new CreateEventSchema(
                name, "A night of rock", "Arena", "Main Street 1", cityKey, coverImageUrl, startsAt,
                GATES_OPEN_AT, SALES_OPEN_AT);
    }

    private static Set<String> invalidFields(CreateEventSchema schema) {
        return validator.validate(schema).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void toDTO_schemaWithOffsets_copiesFieldsAndConvertsDatesToUtc() {
        var schema = schema("Rock Night", CITY_KEY, "https://cdn.example.com/cover.png", STARTS_AT);

        var dto = schema.toDTO();

        assertThat(dto.name()).isEqualTo("Rock Night");
        assertThat(dto.description()).isEqualTo("A night of rock");
        assertThat(dto.venueName()).isEqualTo("Arena");
        assertThat(dto.address()).isEqualTo("Main Street 1");
        assertThat(dto.cityKey()).isEqualTo(CITY_KEY);
        assertThat(dto.coverImageUrl()).isEqualTo("https://cdn.example.com/cover.png");
        assertThat(dto.startsAt()).isEqualTo(LocalDateTime.of(2026, 12, 21, 0, 0));
        assertThat(dto.gatesOpenAt()).isEqualTo(LocalDateTime.of(2026, 12, 20, 22, 30));
        assertThat(dto.salesOpenAt()).isEqualTo(LocalDateTime.of(2026, 10, 1, 12, 0));
    }

    @Test
    void toDTO_datesWithSubMillisecondFraction_truncatesToMilliseconds() {
        var schema = new CreateEventSchema(
                "Rock Night", "A night of rock", "Arena", "Main Street 1", CITY_KEY,
                "https://cdn.example.com/cover.png", OffsetDateTime.parse("2026-12-20T21:00:00.123456789-03:00"),
                OffsetDateTime.parse("2026-12-20T19:30:00.987654321-03:00"),
                OffsetDateTime.parse("2026-10-01T12:00:00.555555555Z"));

        var dto = schema.toDTO();

        assertThat(dto.startsAt()).isEqualTo(LocalDateTime.of(2026, 12, 21, 0, 0, 0, 123_000_000));
        assertThat(dto.gatesOpenAt()).isEqualTo(LocalDateTime.of(2026, 12, 20, 22, 30, 0, 987_000_000));
        assertThat(dto.salesOpenAt()).isEqualTo(LocalDateTime.of(2026, 10, 1, 12, 0, 0, 555_000_000));
    }

    @Test
    void toDTO_schemaWithoutGates_keepsGatesOpenAtNull() {
        var schema = new CreateEventSchema(
                "Rock Night", "A night of rock", "Arena", "Main Street 1", CITY_KEY,
                "https://cdn.example.com/cover.png", STARTS_AT.withOffsetSameInstant(ZoneOffset.UTC), null,
                SALES_OPEN_AT);

        var dto = schema.toDTO();

        assertThat(dto.gatesOpenAt()).isNull();
    }

    @Test
    void validate_validSchema_hasNoViolations() {
        var schema = schema("Rock Night", CITY_KEY, "https://cdn.example.com/cover.png", STARTS_AT);

        assertThat(validator.validate(schema)).isEmpty();
    }

    @Test
    void validate_blankAndMissingFields_reportsRequiredFields() {
        var schema = new CreateEventSchema(" ", "", null, null, null, null, null, null, null);

        assertThat(invalidFields(schema)).containsExactlyInAnyOrder(
                "name", "description", "venueName", "address", "cityKey", "coverImageUrl", "startsAt",
                "salesOpenAt");
    }

    @Test
    void validate_tooLongFields_reportsSizeViolations() {
        var schema = new CreateEventSchema(
                "n".repeat(121), "d".repeat(601), "v".repeat(256), "a".repeat(256), CITY_KEY,
                "https://" + "c".repeat(2041), STARTS_AT, null, SALES_OPEN_AT);

        assertThat(invalidFields(schema)).containsExactlyInAnyOrder(
                "name", "description", "venueName", "address", "coverImageUrl");
    }

    @Test
    void validate_fieldsAtMaximumSize_hasNoViolations() {
        var schema = new CreateEventSchema(
                "n".repeat(120), "d".repeat(600), "v".repeat(255), "a".repeat(255), CITY_KEY,
                "https://" + "c".repeat(2040), STARTS_AT, null, SALES_OPEN_AT);

        assertThat(validator.validate(schema)).isEmpty();
    }

    @Test
    void validate_invalidCityKey_reportsCityKey() {
        var schema = schema("Rock Night", "not-a-uuid", "https://cdn.example.com/cover.png", STARTS_AT);

        assertThat(invalidFields(schema)).containsExactly("cityKey");
    }

    @Test
    void validate_nilCityKey_reportsCityKey() {
        var schema = schema(
                "Rock Night", "00000000-0000-0000-0000-000000000000", "https://cdn.example.com/cover.png", STARTS_AT);

        assertThat(invalidFields(schema)).containsExactly("cityKey");
    }

    @Test
    void validate_invalidCoverImageUrl_reportsCoverImageUrl() {
        assertThat(invalidFields(schema("Rock Night", CITY_KEY, "ftp://cdn.example.com/cover.png", STARTS_AT)))
                .containsExactly("coverImageUrl");
        assertThat(invalidFields(schema("Rock Night", CITY_KEY, "https://cdn example.com/cover.png", STARTS_AT)))
                .containsExactly("coverImageUrl");
        assertThat(invalidFields(schema("Rock Night", CITY_KEY, "not a url", STARTS_AT)))
                .containsExactly("coverImageUrl");
    }

    @Test
    void validate_httpCoverImageUrl_hasNoViolations() {
        assertThat(validator.validate(schema("Rock Night", CITY_KEY, "http://cdn.example.com/c.png", STARTS_AT)))
                .isEmpty();
    }
}
