package com.pulsepass.eventservice.integration;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.common.MockTools;
import com.pulsepass.eventservice.common.SetupTools;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;

class TestPostCreateEvent extends BaseIntegrationTest {

    private static final String POST_EVENT = "/event/organizations/{organization_key}/events";
    private static final String GET_EVENT = "/event/organizations/{organization_key}/events/{event_key}";

    @Test
    void createEvent_validRequest_returns201WithDraftEventAndNestedCity() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.jsonPath().getString("event_key")).hasSize(36);
        assertThat(response.jsonPath().getString("organization_key")).isEqualTo(organizationKey);
        assertThat(response.jsonPath().getString("name")).isEqualTo("Rock Night");
        assertThat(response.jsonPath().getString("description")).isEqualTo("A night of rock");
        assertThat(response.jsonPath().getString("venue_name")).isEqualTo("Arena");
        assertThat(response.jsonPath().getString("address")).isEqualTo("Main Street 1");
        assertThat(response.jsonPath().getString("cover_image_url")).isEqualTo("https://cdn.example.com/cover.png");
        assertThat(response.jsonPath().getString("event_status")).isEqualTo("DRAFT");
        assertThat(response.jsonPath().getString("starts_at")).isEqualTo(startsAt).endsWith("Z");
        assertThat(response.jsonPath().getString("gates_open_at")).isEqualTo(gatesOpenAt).endsWith("Z");
        assertThat(response.jsonPath().getString("sales_open_at")).isEqualTo(salesOpenAt).endsWith("Z");
        assertThat(response.jsonPath().getString("city.city_key")).isEqualTo(cityKey);
        assertThat(response.jsonPath().getString("city.name")).isEqualTo("Porto Alegre");
        assertThat(response.jsonPath().getString("city.state.state_key")).isNotBlank();
        assertThat(response.jsonPath().getString("city.state.acronym")).isEqualTo("RS");
        assertThat(response.jsonPath().getString("city.state.name")).isEqualTo("Rio Grande do Sul");
        assertThat(response.jsonPath().getMap("$"))
                .doesNotContainKeys("created_at", "updated_at", "seating_chart_url");
    }

    @Test
    void createEvent_validRequest_persistsEventAndCallsOrganizationWithInternalToken() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();
        String eventKey = response.jsonPath().getString("event_key");

        Response getResponse = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();
        List<Map<String, Object>> organizationRequests = MockTools.retrieveRequests(
                "GET", "/organization/internal/organizations/" + organizationKey);

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(getResponse.statusCode()).isEqualTo(200);
        assertThat(getResponse.jsonPath().getString("event_key")).isEqualTo(eventKey);
        assertThat(getResponse.jsonPath().getString("name")).isEqualTo("Rock Night");
        assertThat(getResponse.jsonPath().getString("event_status")).isEqualTo("DRAFT");
        assertThat(getResponse.jsonPath().getString("created_at")).endsWith("Z");
        assertThat(getResponse.jsonPath().getString("updated_at")).endsWith("Z");
        assertThat(organizationRequests).isNotEmpty();
        assertThat(organizationRequests).allSatisfy(request -> assertThat(request.get("headers"))
                .asInstanceOf(InstanceOfAssertFactories.MAP)
                .containsEntry("internal-token", List.of(internalToken)));
    }

    @Test
    void createEvent_datesWithOffset_returnsUtcInstants() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        OffsetDateTime startsAtOffset = OffsetDateTime.now(ZoneOffset.ofHours(-3)).plusDays(60)
                .truncatedTo(ChronoUnit.SECONDS);
        OffsetDateTime gatesOpenAtOffset = startsAtOffset.minusHours(2);
        OffsetDateTime salesOpenAtOffset = startsAtOffset.minusDays(50);
        String startsAt = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(startsAtOffset);
        String gatesOpenAt = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(gatesOpenAtOffset);
        String salesOpenAt = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(salesOpenAtOffset);
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(startsAt).endsWith("-03:00");
        assertThat(response.jsonPath().getString("starts_at")).isEqualTo(startsAtOffset.toInstant().toString());
        assertThat(response.jsonPath().getString("gates_open_at"))
                .isEqualTo(gatesOpenAtOffset.toInstant().toString());
        assertThat(response.jsonPath().getString("sales_open_at"))
                .isEqualTo(salesOpenAtOffset.toInstant().toString());
    }

    @Test
    void createEvent_startsAtAfter2038_returns201AndPersistsSameDate() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", "2040-01-01T00:00:00Z",
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();
        String eventKey = response.jsonPath().getString("event_key");

        Response getResponse = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.jsonPath().getString("starts_at")).isEqualTo("2040-01-01T00:00:00Z");
        assertThat(getResponse.statusCode()).isEqualTo(200);
        assertThat(getResponse.jsonPath().getString("starts_at")).isEqualTo("2040-01-01T00:00:00Z");
    }

    @Test
    void createEvent_datesWithSubMillisecondFraction_truncatesToMillisecondsInPostAndGet() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Instant startsAtInstant = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS)
                .plusNanos(123_456_789);
        Instant gatesOpenAtInstant = startsAtInstant.minus(2, ChronoUnit.HOURS).plusNanos(1_000);
        Instant salesOpenAtInstant = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS)
                .plusNanos(987_654_321);
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAtInstant.toString(),
                "gates_open_at", gatesOpenAtInstant.toString(),
                "sales_open_at", salesOpenAtInstant.toString());
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();
        String eventKey = response.jsonPath().getString("event_key");

        Response getResponse = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.jsonPath().getString("starts_at"))
                .isEqualTo(startsAtInstant.truncatedTo(ChronoUnit.MILLIS).toString());
        assertThat(response.jsonPath().getString("gates_open_at"))
                .isEqualTo(gatesOpenAtInstant.truncatedTo(ChronoUnit.MILLIS).toString());
        assertThat(response.jsonPath().getString("sales_open_at"))
                .isEqualTo(salesOpenAtInstant.truncatedTo(ChronoUnit.MILLIS).toString());
        assertThat(getResponse.jsonPath().getString("starts_at")).isEqualTo(response.jsonPath().getString("starts_at"));
        assertThat(getResponse.jsonPath().getString("gates_open_at"))
                .isEqualTo(response.jsonPath().getString("gates_open_at"));
        assertThat(getResponse.jsonPath().getString("sales_open_at"))
                .isEqualTo(response.jsonPath().getString("sales_open_at"));
    }

    @Test
    void createEvent_coverImageUrlWithFtpScheme_returnsBadRequestWithInvalidFormat() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "ftp://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "cover_image_url", "error", "INVALID_FORMAT"));
    }

    @Test
    void createEvent_withoutGatesOpenAt_returns201WithNullGates() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.jsonPath().getString("gates_open_at")).isNull();
        assertThat(response.jsonPath().getString("event_status")).isEqualTo("DRAFT");
    }

    @Test
    void createEvent_missingSelectedAgentKey_returnsUnauthorized() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00401");
    }

    @Test
    void createEvent_organizationOfAnotherLegalPerson_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", UUID.randomUUID().toString(),
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
        assertThat(response.jsonPath().getList("extra_fields")).isEmpty();
    }

    @Test
    void createEvent_pendingOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "PENDING")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
    }

    @Test
    void createEvent_unknownOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_not_found",
                Map.of("organization_key", organizationKey));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00009");
    }

    @Test
    void createEvent_organizationServiceFailure_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_server_error",
                Map.of("organization_key", organizationKey));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00008");
    }

    @Test
    void createEvent_missingName_returnsBadRequestWithRequiredField() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "name", "error", "REQUIRED"));
    }

    @Test
    void createEvent_missingNameAndInvalidCoverImageUrl_returnsBadRequestWithAllFields() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "not a url",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class)).containsExactlyInAnyOrder(
                Map.of("field", "name", "error", "REQUIRED"),
                Map.of("field", "cover_image_url", "error", "INVALID_FORMAT"));
    }

    @Test
    void createEvent_nameAboveLimit_returnsBadRequestWithSizeError() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "n".repeat(121),
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "name", "error", "SIZE"));
    }

    @Test
    void createEvent_startsAtWithoutOffset_returnsBadRequestWithBodyError() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", "2027-12-20T21:00:00",
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "body", "error", "INVALID_FORMAT"));
    }

    @Test
    void createEvent_cityKeyOutOfUuidFormat_returnsBadRequest() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", "not-a-uuid",
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "city_key", "error", "INVALID_FORMAT"));
    }

    @Test
    void createEvent_unknownCity_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", UUID.randomUUID().toString(),
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00002");
    }

    @Test
    void createEvent_salesOpeningInThePast_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", Instant.now().minus(1, ChronoUnit.DAYS).toString());
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00004");
    }

    @Test
    void createEvent_salesOpeningAfterStart_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", Instant.now().plus(61, ChronoUnit.DAYS).toString());
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00005");
    }

    @Test
    void createEvent_gatesOpeningAfterStart_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night",
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", startsAt,
                "gates_open_at", Instant.now().plus(61, ChronoUnit.DAYS).toString(),
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00006");
    }
}
