package com.galippala.documentmanagement.domain.policy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class TimeBasedActionPolicyTest {

    @Test
    void hasTheId111() {
        assertThat(policyAt("2026-11-09T10:00:00Z").id()).isEqualTo(new PolicyId(111));
    }

    @Test
    void canNotBeSetOnDirectories() {
        assertThat(policyAt("2026-11-09T10:00:00Z").canBeSetOnDirectories()).isFalse();
    }

    @ParameterizedTest
    @EnumSource(Operation.class)
    void blocksNothingDuringBusinessHours(Operation operation) {
        assertThat(policyAt("2026-11-09T10:00:00Z").reasonToBlock(operation)).isEmpty();
    }

    @ParameterizedTest
    @DisplayName("[POL-111-1] every operation is blocked outside business hours, reading the content too")
    @EnumSource(Operation.class)
    void blocksEveryOperationOutsideBusinessHours(Operation operation) {
        assertThat(policyAt("2026-11-09T18:00:00Z").reasonToBlock(operation))
                .contains("can only be listed outside business hours");
    }

    @Test
    @DisplayName("[POL-111-2] business hours are the same at weekends")
    void businessHoursAreTheSameAtWeekends() {
        assertThat(policyAt("2026-11-07T10:00:00Z").reasonToBlock(Operation.GET_CONTENT))
                .isEmpty();
    }

    private static TimeBasedActionPolicy policyAt(String instant) {
        Clock clock = Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
        return new TimeBasedActionPolicy(BusinessHours.STANDARD, clock);
    }
}
