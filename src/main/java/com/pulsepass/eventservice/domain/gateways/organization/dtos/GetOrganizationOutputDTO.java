package com.pulsepass.eventservice.domain.gateways.organization.dtos;

public record GetOrganizationOutputDTO(
        String organizationKey,
        String legalPersonKey,
        String organizationStatus
) {
}
