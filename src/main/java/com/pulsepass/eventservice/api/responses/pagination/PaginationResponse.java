package com.pulsepass.eventservice.api.responses.pagination;

public record PaginationResponse(
        Integer page,
        Integer pageSize
) {
}
