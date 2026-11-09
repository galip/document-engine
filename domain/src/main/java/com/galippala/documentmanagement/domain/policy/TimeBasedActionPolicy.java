package com.galippala.documentmanagement.domain.policy;

import java.time.Clock;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Policy 111: outside business hours, the document it is set on can only be listed. The current time comes from the
 * given clock.
 */
public final class TimeBasedActionPolicy implements Policy, OperationRestriction {

    private final BusinessHours businessHours;
    private final Clock clock;

    public TimeBasedActionPolicy(BusinessHours businessHours, Clock clock) {
        this.businessHours = businessHours;
        this.clock = clock;
    }

    @Override
    public PolicyId id() {
        return new PolicyId(111);
    }

    @Override
    public boolean canBeSetOnDirectories() {
        return false;
    }

    @Override
    public Optional<String> reasonToBlock(Operation operation) {
        if (businessHours.contains(LocalTime.now(clock))) {
            return Optional.empty();
        }
        return Optional.of("can only be listed outside business hours");
    }
}
