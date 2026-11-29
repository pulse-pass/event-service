package com.pulsepass.eventservice.integration;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.common.MockTools;
import com.pulsepass.eventservice.common.SetupTools;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TestPutUpdateEvent extends BaseIntegrationTest {

    private static final String PUT_EVENT = "/event/organizations/{organization_key}/events/{event_key}";
    private static final String GET_EVENT = "/event/organizations/{organization_key}/events/{event_key}";

    @Test
    void updateEvent_validRequest_returns200WithReplacedFields() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String otherCityKey = SetupTools.listStateCities("SP", "Campinas").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", otherCityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("event_key")).isEqualTo(eventKey);
        assertThat(response.jsonPath().getString("organization_key")).isEqualTo(organizationKey);
        assertThat(response.jsonPath().getString("name")).isEqualTo("Rock Night 2");
        assertThat(response.jsonPath().getString("description")).isEqualTo("A new night of rock");
        assertThat(response.jsonPath().getString("venue_name")).isEqualTo("New Arena");
        assertThat(response.jsonPath().getString("address")).isEqualTo("Side Street 2");
        assertThat(response.jsonPath().getString("cover_image_url"))
                .isEqualTo("https://cdn.example.com/new-cover.png");
        assertThat(response.jsonPath().getString("starts_at")).isEqualTo(startsAt).endsWith("Z");
        assertThat(response.jsonPath().getString("gates_open_at")).isEqualTo(gatesOpenAt).endsWith("Z");
        assertThat(response.jsonPath().getString("sales_open_at")).isEqualTo(salesOpenAt).endsWith("Z");
        assertThat(response.jsonPath().getString("event_status")).isEqualTo("DRAFT");
        assertThat(response.jsonPath().getString("city.city_key")).isEqualTo(otherCityKey);
        assertThat(response.jsonPath().getString("city.name")).isEqualTo("Campinas");
        assertThat(response.jsonPath().getString("city.state.acronym")).isEqualTo("SP");
        assertThat(response.jsonPath().getMap("$")).doesNotContainKeys("created_at", "updated_at");
    }

    @Test
    void updateEvent_validRequest_persistsChangesAndKeepsCreatedAt() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String otherCityKey = SetupTools.listStateCities("SP", "Campinas").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", otherCityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response beforeResponse = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();
        Response getResponse = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(getResponse.statusCode()).isEqualTo(200);
        assertThat(getResponse.jsonPath().getString("name")).isEqualTo("Rock Night 2");
        assertThat(getResponse.jsonPath().getString("city.name")).isEqualTo("Campinas");
        assertThat(getResponse.jsonPath().getString("starts_at")).isEqualTo(startsAt);
        assertThat(getResponse.jsonPath().getString("gates_open_at")).isEqualTo(gatesOpenAt);
        assertThat(getResponse.jsonPath().getString("sales_open_at")).isEqualTo(salesOpenAt);
        assertThat(getResponse.jsonPath().getString("created_at"))
                .isEqualTo(beforeResponse.jsonPath().getString("created_at"));
        assertThat(Instant.parse(getResponse.jsonPath().getString("updated_at")))
                .isAfterOrEqualTo(Instant.parse(beforeResponse.jsonPath().getString("updated_at")));
    }

    @Test
    void updateEvent_withoutGatesOpenAt_clearsGatesOpenAt() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("gates_open_at")).isNull();
    }

    @Test
    void updateEvent_missingSelectedAgentKey_returnsUnauthorized() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00401");
    }

    @Test
    void updateEvent_organizationOfAnotherLegalPerson_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", UUID.randomUUID().toString(),
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
    }

    @Test
    void updateEvent_pendingOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "PENDING")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
    }

    @Test
    void updateEvent_unknownOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_not_found",
                Map.of("organization_key", organizationKey));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00009");
    }

    @Test
    void updateEvent_organizationServiceFailure_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_server_error",
                Map.of("organization_key", organizationKey));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00008");
    }

    @Test
    void updateEvent_eventOfAnotherOrganization_returnsNotFound() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String otherOrganizationKey = UUID.randomUUID().toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", otherOrganizationKey),
                Map.of("payload", Map.of(
                        "organization_key", otherOrganizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, otherOrganizationKey, eventKey)
                .then()
                    .extract().response();

        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Response getResponse = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00003");
        assertThat(getResponse.statusCode()).isEqualTo(200);
        assertThat(getResponse.jsonPath().getString("name")).isEqualTo("Rock Night");
    }

    @Test
    void updateEvent_unknownEvent_returnsNotFound() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00003");
    }

    @Test
    void updateEvent_missingName_returnsBadRequestWithRequiredField() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "name", "error", "REQUIRED"));
    }

    @Test
    void updateEvent_invalidCoverImageUrl_returnsBadRequestWithInvalidFormat() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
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
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "cover_image_url", "error", "INVALID_FORMAT"));
    }

    @Test
    void updateEvent_unknownCity_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", UUID.randomUUID().toString(),
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00002");
    }

    @Test
    void updateEvent_salesOpeningInThePast_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", Instant.now().minus(1, ChronoUnit.DAYS).toString());
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00004");
    }

    @Test
    void updateEvent_salesOpeningAfterStart_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", gatesOpenAt,
                "sales_open_at", Instant.now().plus(71, ChronoUnit.DAYS).toString());
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00005");
    }

    @Test
    void updateEvent_gatesOpeningAfterStart_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String startsAt = Instant.now().plus(70, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        String gatesOpenAt = Instant.now().plus(70, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.SECONDS).toString();
        String salesOpenAt = Instant.now().plus(20, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Map<String, Object> payload = Map.of(
                "name", "Rock Night 2",
                "description", "A new night of rock",
                "venue_name", "New Arena",
                "address", "Side Street 2",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/new-cover.png",
                "starts_at", startsAt,
                "gates_open_at", Instant.now().plus(71, ChronoUnit.DAYS).toString(),
                "sales_open_at", salesOpenAt);
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .put(PUT_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00006");
    }
}
