package com.pulsepass.eventservice.unit.infrastructure.gateways.organizationservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pulsepass.eventservice.domain.exceptions.OrganizationNotFoundException;
import com.pulsepass.eventservice.domain.exceptions.OrganizationRetrievalException;
import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationInputDTO;
import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationOutputDTO;
import com.pulsepass.eventservice.infrastructure.gateways.organizationservice.OrganizationGatewayImpl;
import com.pulsepass.eventservice.unit.infrastructure.gateways.StubHttpServer;
import com.pulsepass.eventservice.unit.infrastructure.gateways.StubHttpServer.Response;
import java.net.http.HttpClient;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

class OrganizationGatewayImplTest {

    private static final String ORGANIZATION_KEY = "7b0f5e6a-1c3d-4e8f-9a2b-0d1e2f3a4b5c";
    private static final String PATH = "/organization/internal/organizations/" + ORGANIZATION_KEY;
    private static final String TOKEN = "internal-secret";
    private static final GetOrganizationInputDTO INPUT = new GetOrganizationInputDTO(ORGANIZATION_KEY);
    private static final String BODY = """
            {
              "organization_key": "7b0f5e6a-1c3d-4e8f-9a2b-0d1e2f3a4b5c",
              "legal_person_key": "9a8b7c6d-0000-4000-8000-000000000002",
              "document_number": "12345678000195",
              "name": "Producoes Exemplo Ltda",
              "organization_status": "APPROVED"
            }
            """;

    private StubHttpServer server;
    private OrganizationGatewayImpl gateway;

    @BeforeEach
    void setUp() throws Exception {
        server = new StubHttpServer();
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(300));
        gateway = new OrganizationGatewayImpl(
                server.url(), TOKEN, RestClient.builder().requestFactory(requestFactory));
    }

    @AfterEach
    void tearDown() {
        server.close();
    }

    @Test
    void getOrganization_ok_returnsOrganizationData() {
        server.on("GET", PATH, Response.of(200, BODY));

        var output = gateway.getOrganization(INPUT);

        assertThat(output).isEqualTo(new GetOrganizationOutputDTO(
                ORGANIZATION_KEY, "9a8b7c6d-0000-4000-8000-000000000002", "APPROVED"));
    }

    @Test
    void getOrganization_ok_sendsGetWithInternalToken() {
        server.on("GET", PATH, Response.of(200, BODY));

        gateway.getOrganization(INPUT);

        assertThat(server.received()).hasSize(1);
        var request = server.received().get(0);
        assertThat(request.method()).isEqualTo("GET");
        assertThat(request.path()).isEqualTo(PATH);
        assertThat(request.headers().get("internal-token")).isEqualTo(TOKEN);
    }

    @Test
    void getOrganization_notFoundWithBody_throwsOrganizationNotFoundException() {
        server.on("GET", PATH, Response.of(404, "{\"code\":\"ORG00001\"}"));

        assertThatThrownBy(() -> gateway.getOrganization(INPUT))
                .isInstanceOf(OrganizationNotFoundException.class);
    }

    @Test
    void getOrganization_notFoundWithoutBody_throwsOrganizationNotFoundException() {
        server.on("GET", PATH, Response.empty(404));

        assertThatThrownBy(() -> gateway.getOrganization(INPUT))
                .isInstanceOf(OrganizationNotFoundException.class);
    }

    @Test
    void getOrganization_serverError_throwsOrganizationRetrievalException() {
        server.on("GET", PATH, Response.of(500, "{\"code\":\"GEN00500\"}"));

        assertThatThrownBy(() -> gateway.getOrganization(INPUT))
                .isInstanceOf(OrganizationRetrievalException.class);
    }

    @Test
    void getOrganization_statusNoContent_throwsOrganizationRetrievalException() {
        server.on("GET", PATH, Response.empty(204));

        assertThatThrownBy(() -> gateway.getOrganization(INPUT))
                .isInstanceOf(OrganizationRetrievalException.class);
    }

    @Test
    void getOrganization_okWithEmptyBody_throwsOrganizationRetrievalException() {
        server.on("GET", PATH, Response.empty(200));

        assertThatThrownBy(() -> gateway.getOrganization(INPUT))
                .isInstanceOf(OrganizationRetrievalException.class);
    }

    @Test
    void getOrganization_readTimeoutExceeded_throwsOrganizationRetrievalException() {
        server.on("GET", PATH, Response.of(200, BODY));
        server.delay("GET", PATH, 1500);

        assertThatThrownBy(() -> gateway.getOrganization(INPUT))
                .isInstanceOf(OrganizationRetrievalException.class);
    }

    @Test
    void getOrganization_serverDown_throwsOrganizationRetrievalException() {
        server.close();

        assertThatThrownBy(() -> gateway.getOrganization(INPUT))
                .isInstanceOf(OrganizationRetrievalException.class);
    }
}
