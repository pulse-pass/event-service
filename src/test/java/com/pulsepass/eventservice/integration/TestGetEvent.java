package com.pulsepass.eventservice.integration;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.common.MockTools;
import com.pulsepass.eventservice.common.SetupTools;
import io.restassured.response.Response;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TestGetEvent extends BaseIntegrationTest {

    private static final String GET_EVENT = "/event/organizations/{organization_key}/events/{event_key}";

    @Test
    void getEvent_existingEvent_returns200WithEventAndNestedCity() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("event_key")).isEqualTo(eventKey);
        assertThat(response.jsonPath().getString("organization_key")).isEqualTo(organizationKey);
        assertThat(response.jsonPath().getString("name")).isEqualTo("Rock Night");
        assertThat(response.jsonPath().getString("description")).isEqualTo("A night of rock");
        assertThat(response.jsonPath().getString("venue_name")).isEqualTo("Arena");
        assertThat(response.jsonPath().getString("address")).isEqualTo("Main Street 1");
        assertThat(response.jsonPath().getString("cover_image_url")).isEqualTo("https://cdn.example.com/cover.png");
        assertThat(response.jsonPath().getString("event_status")).isEqualTo("DRAFT");
        assertThat(response.jsonPath().getString("starts_at")).endsWith("Z");
        assertThat(response.jsonPath().getString("gates_open_at")).endsWith("Z");
        assertThat(response.jsonPath().getString("sales_open_at")).endsWith("Z");
        assertThat(response.jsonPath().getString("city.city_key")).isEqualTo(cityKey);
        assertThat(response.jsonPath().getString("city.name")).isEqualTo("Porto Alegre");
        assertThat(response.jsonPath().getString("city.state.acronym")).isEqualTo("RS");
        assertThat(response.jsonPath().getString("city.state.name")).isEqualTo("Rio Grande do Sul");
        assertThat(response.jsonPath().getString("created_at")).endsWith("Z");
        assertThat(response.jsonPath().getString("updated_at")).endsWith("Z");
        assertThat(response.jsonPath().getMap("$")).doesNotContainKey("seating_chart_url");
    }

    @Test
    void getEvent_missingSelectedAgentKey_returnsUnauthorized() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Response response = given()
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00401");
    }

    @Test
    void getEvent_organizationOfAnotherLegalPerson_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", UUID.randomUUID().toString(),
                        "organization_status", "APPROVED")));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
    }

    @Test
    void getEvent_pendingOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "PENDING")));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
    }

    @Test
    void getEvent_unknownOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_not_found",
                Map.of("organization_key", organizationKey));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00009");
    }

    @Test
    void getEvent_organizationServiceFailure_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_server_error",
                Map.of("organization_key", organizationKey));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00008");
    }

    @Test
    void getEvent_unknownEvent_returnsNotFound() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, organizationKey, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00003");
        assertThat(response.jsonPath().getList("extra_fields")).isEmpty();
    }

    @Test
    void getEvent_eventOfAnotherOrganization_returnsNotFound() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String eventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Rock Night")
                .getString("event_key");
        String otherOrganizationKey = UUID.randomUUID().toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", otherOrganizationKey),
                Map.of("payload", Map.of(
                        "organization_key", otherOrganizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENT, otherOrganizationKey, eventKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00003");
    }
}
