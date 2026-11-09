package com.galippala.documentmanagement.domain.policy;

import com.galippala.documentmanagement.domain.shared.ValueObject;

import java.time.LocalTime;

/**
 * The hours of a working day: the start is inside, the end is outside.
 */
public record BusinessHours(LocalTime start, LocalTime end) implements ValueObject {

    public static final BusinessHours STANDARD = new BusinessHours(LocalTime.of(9, 0), LocalTime.of(18, 0));

    public boolean contains(LocalTime time) {
        return !time.isBefore(start) && time.isBefore(end);
    }
}
