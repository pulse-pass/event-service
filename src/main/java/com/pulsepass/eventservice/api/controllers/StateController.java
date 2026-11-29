package com.pulsepass.eventservice.api.controllers;

import com.pulsepass.eventservice.api.responses.ListStatesResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginatedResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginationResponse;
import com.pulsepass.eventservice.application.services.StateService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StateController {

    private final StateService stateService;

    public StateController(StateService stateService) {
        this.stateService = stateService;
    }

    @GetMapping("/event/states")
    public ResponseEntity<PaginatedResponse<ListStatesResponse>> listStates(
            @RequestParam(name = "page", defaultValue = "1") @Min(1) Integer page,
            @RequestParam(name = "page_size", defaultValue = "30") @Min(1) @Max(100) Integer pageSize
    ) {
        var states = stateService.listStates(page, pageSize);
        var data = states.stream().map(ListStatesResponse::fromEntity).toList();
        return ResponseEntity.ok(new PaginatedResponse<>(data, new PaginationResponse(page, pageSize)));
    }
}
