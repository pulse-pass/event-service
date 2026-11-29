package com.pulsepass.eventservice.domain.gateways.organization;

import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationInputDTO;
import com.pulsepass.eventservice.domain.gateways.organization.dtos.GetOrganizationOutputDTO;

public interface OrganizationGateway {

    GetOrganizationOutputDTO getOrganization(GetOrganizationInputDTO input);
}
