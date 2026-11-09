package com.galippala.documentmanagement.domain.policy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessHoursTest {

    @ParameterizedTest
    @DisplayName("[POL-111-2] business hours start at 09:00 and end before 18:00")
    @CsvSource({
        "00:00, false",
        "08:59:59, false",
        "09:00, true",
        "12:00, true",
        "17:59:59, true",
        "18:00, false",
        "23:59, false"
    })
    void containsTheTimesFromNineToSix(LocalTime time, boolean inside) {
        assertThat(BusinessHours.STANDARD.contains(time)).isEqualTo(inside);
    }
}
