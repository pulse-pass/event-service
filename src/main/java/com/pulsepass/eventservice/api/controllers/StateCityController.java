package com.pulsepass.eventservice.api.controllers;

import com.pulsepass.eventservice.api.responses.ListStateCitiesResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginatedResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginationResponse;
import com.pulsepass.eventservice.application.services.StateCityService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StateCityController {

    private final StateCityService stateCityService;

    public StateCityController(StateCityService stateCityService) {
        this.stateCityService = stateCityService;
    }

    @GetMapping("/event/states/{state_key}/cities")
    public ResponseEntity<PaginatedResponse<ListStateCitiesResponse>> listStateCities(
            @PathVariable("state_key") String stateKey,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") @Min(1) Integer page,
            @RequestParam(name = "page_size", defaultValue = "30") @Min(1) @Max(100) Integer pageSize
    ) {
        var cities = stateCityService.listStateCities(stateKey, name, page, pageSize);
        var data = cities.stream().map(ListStateCitiesResponse::fromEntity).toList();
        return ResponseEntity.ok(new PaginatedResponse<>(data, new PaginationResponse(page, pageSize)));
    }
}
