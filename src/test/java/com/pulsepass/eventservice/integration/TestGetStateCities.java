package com.pulsepass.eventservice.integration;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import io.restassured.response.Response;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TestGetStateCities extends BaseIntegrationTest {

    private static final String GET_STATES = "/event/states";
    private static final String GET_STATE_CITIES = "/event/states/{state_key}/cities";

    @Test
    void listStateCities_nameFilter_returnsOnlyCitiesStartingWithTheName() {
        Response statesResponse = given()
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();
        String stateKey = statesResponse.jsonPath().getString("data.find { it.acronym == 'RS' }.state_key");

        Response response = given()
                    .queryParam("name", "Porto")
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();

        assertThat(statesResponse.statusCode()).isEqualTo(200);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data.name", String.class))
                .containsExactly("Porto Alegre", "Porto Lucena", "Porto Mauá", "Porto Vera Cruz", "Porto Xavier");
        assertThat(response.jsonPath().getList("data.city_key", String.class)).doesNotContainNull();
        assertThat(response.jsonPath().getInt("pagination.page")).isEqualTo(1);
        assertThat(response.jsonPath().getInt("pagination.page_size")).isEqualTo(30);
    }

    @Test
    void listStateCities_lowerCaseNameFilter_matchesIgnoringCase() {
        String stateKey = given().get(GET_STATES).jsonPath()
                .getString("data.find { it.acronym == 'RS' }.state_key");

        Response response = given()
                    .queryParam("name", "porto a")
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data.name", String.class)).containsExactly("Porto Alegre");
    }

    @Test
    void listStateCities_wildcardInName_isTreatedAsLiteralText() {
        String stateKey = given().get(GET_STATES).jsonPath()
                .getString("data.find { it.acronym == 'RS' }.state_key");

        Response response = given()
                    .queryParam("name", "%")
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).isEmpty();
    }

    @Test
    void listStateCities_noName_returnsFirstPageOfCitiesOrderedByName() {
        String stateKey = given().get(GET_STATES).jsonPath()
                .getString("data.find { it.acronym == 'RS' }.state_key");

        Response response = given()
                    .queryParam("page_size", 100)
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        List<String> names = response.jsonPath().getList("data.name", String.class);
        assertThat(names).hasSize(100).startsWith("Aceguá");
        assertThat(response.jsonPath().getInt("pagination.page_size")).isEqualTo(100);
    }

    @Test
    void listStateCities_pagination_returnsDifferentCitiesPerPage() {
        String stateKey = given().get(GET_STATES).jsonPath()
                .getString("data.find { it.acronym == 'RS' }.state_key");

        Response firstPage = given()
                    .queryParam("page", 1)
                    .queryParam("page_size", 3)
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();
        Response secondPage = given()
                    .queryParam("page", 2)
                    .queryParam("page_size", 3)
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();

        assertThat(secondPage.statusCode()).isEqualTo(200);
        assertThat(firstPage.jsonPath().getList("data")).hasSize(3);
        assertThat(secondPage.jsonPath().getList("data")).hasSize(3);
        assertThat(secondPage.jsonPath().getList("data.city_key", String.class))
                .doesNotContainAnyElementsOf(firstPage.jsonPath().getList("data.city_key", String.class));
        assertThat(secondPage.jsonPath().getInt("pagination.page")).isEqualTo(2);
        assertThat(secondPage.jsonPath().getInt("pagination.page_size")).isEqualTo(3);
    }

    @Test
    void listStateCities_cityOfAnotherState_isNotReturned() {
        String stateKey = given().get(GET_STATES).jsonPath()
                .getString("data.find { it.acronym == 'SC' }.state_key");

        Response response = given()
                    .queryParam("name", "Porto")
                .when()
                    .get(GET_STATE_CITIES, stateKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data.name", String.class))
                .contains("Porto Belo", "Porto União")
                .doesNotContain("Porto Alegre");
    }

    @Test
    void listStateCities_unknownState_returnsNotFound() {
        Response response = given()
                .when()
                    .get(GET_STATE_CITIES, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00001");
        assertThat(response.jsonPath().getList("extra_fields")).isEmpty();
    }

    @Test
    void listStateCities_stateKeyOutOfUuidFormat_returnsNotFound() {
        Response response = given()
                .when()
                    .get(GET_STATE_CITIES, "not-a-uuid")
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("EVT00001");
    }

    @Test
    void listStateCities_pageSizeAboveLimit_returnsBadRequest() {
        Response response = given()
                    .queryParam("page_size", 101)
                .when()
                    .get(GET_STATE_CITIES, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page_size", "error", "SIZE"));
    }

    @Test
    void listStateCities_pageSizeZero_returnsBadRequest() {
        Response response = given()
                    .queryParam("page_size", 0)
                .when()
                    .get(GET_STATE_CITIES, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page_size", "error", "SIZE"));
    }

    @Test
    void listStateCities_pageZero_returnsBadRequest() {
        Response response = given()
                    .queryParam("page", 0)
                .when()
                    .get(GET_STATE_CITIES, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page", "error", "SIZE"));
    }

    @Test
    void listStateCities_nonNumericPage_returnsBadRequest() {
        Response response = given()
                    .queryParam("page", "abc")
                .when()
                    .get(GET_STATE_CITIES, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page", "error", "INVALID_FORMAT"));
    }
}
