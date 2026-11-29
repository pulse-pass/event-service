package com.pulsepass.eventservice.integration;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.common.MockTools;
import com.pulsepass.eventservice.common.SetupTools;
import io.restassured.response.Response;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TestGetEvents extends BaseIntegrationTest {

    private static final String GET_EVENTS = "/event/organizations/{organization_key}/events";

    @Test
    void listEvents_organizationWithEvents_returnsOnlyItsEventsNewestFirst() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String otherOrganizationKey = UUID.randomUUID().toString();
        final String firstEventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "First Event")
                .getString("event_key");
        final String secondEventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Second Event")
                .getString("event_key");
        SetupTools.createEvent(legalPersonKey, otherOrganizationKey, cityKey, "Other Organization Event");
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
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).hasSize(2);
        assertThat(response.jsonPath().getList("data.event_key", String.class))
                .containsExactly(secondEventKey, firstEventKey);
        assertThat(response.jsonPath().getString("data[0].name")).isEqualTo("Second Event");
        assertThat(response.jsonPath().getString("data[0].venue_name")).isEqualTo("Arena");
        assertThat(response.jsonPath().getString("data[0].cover_image_url"))
                .isEqualTo("https://cdn.example.com/cover.png");
        assertThat(response.jsonPath().getString("data[0].event_status")).isEqualTo("DRAFT");
        assertThat(response.jsonPath().getString("data[0].starts_at")).endsWith("Z");
        assertThat(response.jsonPath().getString("data[0].sales_open_at")).endsWith("Z");
        assertThat(response.jsonPath().getString("data[0].city.name")).isEqualTo("Porto Alegre");
        assertThat(response.jsonPath().getString("data[0].city.state.acronym")).isEqualTo("RS");
        assertThat(response.jsonPath().getString("data[0].created_at")).endsWith("Z");
        assertThat(response.jsonPath().getString("data[0].updated_at")).endsWith("Z");
        assertThat(response.jsonPath().getInt("pagination.page")).isEqualTo(1);
        assertThat(response.jsonPath().getInt("pagination.page_size")).isEqualTo(30);
    }

    @Test
    void listEvents_organizationWithoutEvents_returnsEmptyList() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String otherLegalPersonKey = UUID.randomUUID().toString();
        String otherOrganizationKey = UUID.randomUUID().toString();
        SetupTools.createEvent(otherLegalPersonKey, otherOrganizationKey, cityKey, "Other Organization Event");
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
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).isEmpty();
        assertThat(response.jsonPath().getInt("pagination.page")).isEqualTo(1);
    }

    @Test
    void listEvents_nameFilter_returnsOnlyEventsStartingWithTheName() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String prefix = "x" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        SetupTools.createEvent(legalPersonKey, organizationKey, cityKey, prefix + "-alpha");
        SetupTools.createEvent(legalPersonKey, organizationKey, cityKey, prefix + "-beta");
        SetupTools.createEvent(legalPersonKey, organizationKey, cityKey, "y" + prefix + "-alpha");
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
                    .queryParam("name", prefix + "-al")
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).hasSize(1);
        assertThat(response.jsonPath().getString("data[0].name")).isEqualTo(prefix + "-alpha");
    }

    @Test
    void listEvents_wildcardInName_isTreatedAsLiteralText() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        String prefix = "x" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        SetupTools.createEvent(legalPersonKey, organizationKey, cityKey, prefix + "-alpha");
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
                    .queryParam("name", "%")
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).isEmpty();
    }

    @Test
    void listEvents_publishedFilterWithOnlyDrafts_returnsEmptyList() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        SetupTools.createEvent(legalPersonKey, organizationKey, cityKey, "First Event");
        SetupTools.createEvent(legalPersonKey, organizationKey, cityKey, "Second Event");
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
                    .queryParam("event_status", "PUBLISHED")
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).hasSize(0);
    }

    @Test
    void listEvents_unknownEventStatus_returnsBadRequest() {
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
                    .queryParam("event_status", "UNKNOWN")
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "event_status", "error", "INVALID_FORMAT"));
    }

    @Test
    void listEvents_pagination_returnsOneEventPerPage() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        String cityKey = SetupTools.listStateCities("RS", "Porto Alegre").getString("data[0].city_key");
        final String firstEventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "First Event")
                .getString("event_key");
        final String secondEventKey = SetupTools
                .createEvent(legalPersonKey, organizationKey, cityKey, "Second Event")
                .getString("event_key");
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));
        Response firstPage = given()
                    .header("selected-agent-key", legalPersonKey)
                    .queryParam("page", 1)
                    .queryParam("page_size", 1)
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();
        Response secondPage = given()
                    .header("selected-agent-key", legalPersonKey)
                    .queryParam("page", 2)
                    .queryParam("page_size", 1)
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();
        Response thirdPage = given()
                    .header("selected-agent-key", legalPersonKey)
                    .queryParam("page", 3)
                    .queryParam("page_size", 1)
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(firstPage.statusCode()).isEqualTo(200);
        assertThat(firstPage.jsonPath().getList("data.event_key", String.class)).containsExactly(secondEventKey);
        assertThat(firstPage.jsonPath().getInt("pagination.page")).isEqualTo(1);
        assertThat(firstPage.jsonPath().getInt("pagination.page_size")).isEqualTo(1);
        assertThat(secondPage.statusCode()).isEqualTo(200);
        assertThat(secondPage.jsonPath().getList("data.event_key", String.class)).containsExactly(firstEventKey);
        assertThat(secondPage.jsonPath().getInt("pagination.page")).isEqualTo(2);
        assertThat(thirdPage.statusCode()).isEqualTo(200);
        assertThat(thirdPage.jsonPath().getList("data")).isEmpty();
    }

    @Test
    void listEvents_pageSizeAboveLimit_returnsBadRequest() {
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
                    .queryParam("page_size", 101)
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page_size", "error", "SIZE"));
    }

    @Test
    void listEvents_missingSelectedAgentKey_returnsUnauthorized() {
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
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00401");
    }

    @Test
    void listEvents_organizationOfAnotherLegalPerson_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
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
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
    }

    @Test
    void listEvents_pendingOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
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
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00403");
    }

    @Test
    void listEvents_unknownOrganization_returnsForbidden() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_not_found",
                Map.of("organization_key", organizationKey));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00009");
    }

    @Test
    void listEvents_organizationServiceFailure_returnsUnprocessableContent() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = UUID.randomUUID().toString();
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations_server_error",
                Map.of("organization_key", organizationKey));
        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                .when()
                    .get(GET_EVENTS, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00008");
    }
}
