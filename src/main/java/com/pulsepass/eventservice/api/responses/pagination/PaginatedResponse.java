package com.pulsepass.eventservice.api.responses.pagination;

import java.util.List;

public record PaginatedResponse<T>(
        List<T> data,
        PaginationResponse pagination
) {
}
