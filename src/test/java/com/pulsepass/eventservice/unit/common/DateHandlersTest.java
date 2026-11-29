package com.pulsepass.eventservice.unit.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.eventservice.common.DateHandlers;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class DateHandlersTest {

    @Test
    void nowUtc_default_isCurrentTimeInUtc() {
        var before = LocalDateTime.now(ZoneOffset.UTC).minusSeconds(1);

        var result = DateHandlers.nowUtc();

        var after = LocalDateTime.now(ZoneOffset.UTC).plusSeconds(1);
        assertThat(result).isBetween(before, after);
        assertThat(Duration.between(result, LocalDateTime.now(ZoneOffset.UTC)).abs()).isLessThan(Duration.ofSeconds(5));
    }

    @Test
    void nowUtc_default_hasNoFractionBelowMilliseconds() {
        assertThat(DateHandlers.nowUtc().getNano() % 1_000_000).isZero();
    }
}
