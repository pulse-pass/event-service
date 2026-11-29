package com.pulsepass.eventservice.unit.domain.entities;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import org.junit.jupiter.api.Test;

class EventStatusEnumTest {

    @Test
    void values_all_matchSeededEnumerators() {
        assertThat(EventStatusEnum.values()).extracting(Enum::name).containsExactly("DRAFT", "PUBLISHED");
    }
}
