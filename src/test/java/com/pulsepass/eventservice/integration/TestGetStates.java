package com.pulsepass.eventservice.integration;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import io.restassured.response.Response;
import java.text.Collator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TestGetStates extends BaseIntegrationTest {

    private static final String GET_STATES = "/event/states";

    @Test
    void listStates_maxPageSize_returnsAllStatesOrderedByName() {
        Response response = given()
                    .queryParam("page_size", 100)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        List<String> names = response.jsonPath().getList("data.name", String.class);
        assertThat(names)
                .hasSize(27)
                .contains("Rio Grande do Sul")
                .isSortedAccordingTo(Collator.getInstance(Locale.of("pt", "BR")));
        assertThat(response.jsonPath().getList("data.acronym", String.class)).contains("RS", "SP", "DF");
        assertThat(response.jsonPath().getList("data.state_key", String.class))
                .doesNotContainNull()
                .doesNotHaveDuplicates();
        assertThat(response.jsonPath().getInt("pagination.page")).isEqualTo(1);
        assertThat(response.jsonPath().getInt("pagination.page_size")).isEqualTo(100);
    }

    @Test
    void listStates_noParameters_returnsAllStatesWithDefaultPagination() {
        Response response = given()
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).hasSize(27);
        assertThat(response.jsonPath().getString("data[0].name")).isEqualTo("Acre");
        assertThat(response.jsonPath().getString("data[0].acronym")).isEqualTo("AC");
        assertThat(response.jsonPath().getInt("pagination.page")).isEqualTo(1);
        assertThat(response.jsonPath().getInt("pagination.page_size")).isEqualTo(30);
    }

    @Test
    void listStates_secondPageOfTen_returnsTenStatesAfterTheFirstPage() {
        Response firstPage = given()
                    .queryParam("page", 1)
                    .queryParam("page_size", 10)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();
        Response secondPage = given()
                    .queryParam("page", 2)
                    .queryParam("page_size", 10)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(secondPage.statusCode()).isEqualTo(200);
        assertThat(secondPage.jsonPath().getList("data")).hasSize(10);
        assertThat(secondPage.jsonPath().getList("data.state_key", String.class))
                .doesNotContainAnyElementsOf(firstPage.jsonPath().getList("data.state_key", String.class));
        assertThat(secondPage.jsonPath().getInt("pagination.page")).isEqualTo(2);
        assertThat(secondPage.jsonPath().getInt("pagination.page_size")).isEqualTo(10);
    }

    @Test
    void listStates_pageBeyondLast_returnsEmptyList() {
        Response response = given()
                    .queryParam("page", 4)
                    .queryParam("page_size", 10)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("data")).isEmpty();
    }

    @Test
    void listStates_pageSizeAboveLimit_returnsBadRequest() {
        Response response = given()
                    .queryParam("page_size", 101)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00400");
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page_size", "error", "SIZE"));
    }

    @Test
    void listStates_pageSizeZero_returnsBadRequest() {
        Response response = given()
                    .queryParam("page_size", 0)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page_size", "error", "SIZE"));
    }

    @Test
    void listStates_pageZero_returnsBadRequest() {
        Response response = given()
                    .queryParam("page", 0)
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page", "error", "SIZE"));
    }

    @Test
    void listStates_nonNumericPage_returnsBadRequest() {
        Response response = given()
                    .queryParam("page", "abc")
                .when()
                    .get(GET_STATES)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getList("extra_fields", Map.class))
                .containsExactly(Map.of("field", "page", "error", "INVALID_FORMAT"));
    }
}
