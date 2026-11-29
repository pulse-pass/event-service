package com.pulsepass.eventservice.infrastructure.gateways.organizationservice;

import com.pulsepass.eventservice.domain.exceptions.OrganizationNotFoundException;
import com.pulsepass.eventservice.domain.exceptions.OrganizationRetrievalException;
import com.pulsepass.eventservice.domain.gateways.organization.OrganizationGateway;
import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationInputDTO;
import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationOutputDTO;
import com.pulsepass.eventservice.infrastructure.gateways.organizationservice.dtos.OrganizationServiceGetOrganizationResponse;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OrganizationGatewayImpl implements OrganizationGateway {

    private static final Logger logger = LoggerFactory.getLogger(OrganizationGatewayImpl.class);

    private final RestClient restClient;
    private final String internalToken;

    public OrganizationGatewayImpl(
            @Value("${app.organization.url}") String url,
            @Value("${app.internal-token}") String internalToken,
            RestClient.Builder restClientBuilder
    ) {
        this.restClient = restClientBuilder
                .baseUrl(url)
                .build();
        this.internalToken = internalToken;
    }

    @Override
    public GetOrganizationOutputDTO getOrganization(GetOrganizationInputDTO input) {
        logger.info("OrganizationGatewayImpl.getOrganization - Fetching organization");

        ResponseEntity<OrganizationServiceGetOrganizationResponse> response;
        try {
            response = restClient.get()
                    .uri("/organization/internal/organizations/{organization_key}", input.organizationKey())
                    .header("internal-token", this.internalToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {})
                    .toEntity(OrganizationServiceGetOrganizationResponse.class);
        } catch (RestClientException ex) {
            logger.error("OrganizationGatewayImpl.getOrganization - Request failed", ex);
            throw new OrganizationRetrievalException();
        }

        if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
            logger.warn("OrganizationGatewayImpl.getOrganization - Organization not found");
            throw new OrganizationNotFoundException();
        }
        if (response.getStatusCode() != HttpStatus.OK) {
            logger.error(
                    "OrganizationGatewayImpl.getOrganization - Unexpected status {}",
                    Map.of("status", response.getStatusCode().value())
            );
            throw new OrganizationRetrievalException();
        }
        var body = response.getBody();
        if (body == null) {
            logger.error("OrganizationGatewayImpl.getOrganization - Response without body");
            throw new OrganizationRetrievalException();
        }

        return new GetOrganizationOutputDTO(
                body.organizationKey(),
                body.legalPersonKey(),
                body.organizationStatus()
        );
    }
}
