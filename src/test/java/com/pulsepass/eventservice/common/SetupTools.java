package com.pulsepass.eventservice.common;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public final class SetupTools {

    private static final String POST_EVENT = "/event/organizations/{organization_key}/events";
    private static final String GET_STATES = "/event/states";
    private static final String GET_STATE_CITIES = "/event/states/{state_key}/cities";

    private SetupTools() {
    }

    public static JsonPath listStateCities(String stateAcronym, String cityName) {
        Response statesResponse = given()
                    .queryParam("page_size", 100)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();
        assertThat(statesResponse.statusCode()).isEqualTo(200);
        String stateKey = statesResponse.jsonPath()
                .getString("data.find { it.acronym == '" + stateAcronym + "' }.state_key");

        Response response = given()
                    .queryParam("name", cityName)
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        return response.jsonPath();
    }

    public static JsonPath createEvent(String legalPersonKey, String organizationKey, String cityKey, String name) {
        MockTools.clearMocker();
        MockTools.addExpectation(
                "organization-service/get-organizations",
                Map.of("organization_key", organizationKey),
                Map.of("payload", Map.of(
                        "organization_key", organizationKey,
                        "legal_person_key", legalPersonKey,
                        "organization_status", "APPROVED")));

        Map<String, Object> payload = Map.of(
                "name", name,
                "description", "A night of rock",
                "venue_name", "Arena",
                "address", "Main Street 1",
                "city_key", cityKey,
                "cover_image_url", "https://cdn.example.com/cover.png",
                "starts_at", Instant.now().plus(60, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString(),
                "gates_open_at", Instant.now().plus(60, ChronoUnit.DAYS).minus(2, ChronoUnit.HOURS)
                        .truncatedTo(ChronoUnit.SECONDS).toString(),
                "sales_open_at", Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString());

        Response response = given()
                    .header("selected-agent-key", legalPersonKey)
                    .contentType(ContentType.JSON)
                    .body(payload)
                .when()
                    .post(POST_EVENT, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(201);
        return response.jsonPath();
    }
}
