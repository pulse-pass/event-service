package com.pulsepass.eventservice.unit.api.responses.pagination;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.api.responses.ListStatesResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginatedResponse;
import com.pulsepass.eventservice.api.responses.pagination.PaginationResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaginatedResponseTest {

    @Test
    void constructor_dataAndPagination_exposesBothValues() {
        ListStatesResponse item = new ListStatesResponse("state-key", "RS", "Rio Grande do Sul");
        PaginationResponse pagination = new PaginationResponse(1, 30);

        PaginatedResponse<ListStatesResponse> response = new PaginatedResponse<>(List.of(item), pagination);

        assertThat(response.data()).containsExactly(item);
        assertThat(response.pagination()).isSameAs(pagination);
    }
}
