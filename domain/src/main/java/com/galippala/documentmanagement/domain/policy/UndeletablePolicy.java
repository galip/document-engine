package com.galippala.documentmanagement.domain.policy;

import java.util.Optional;

/**
 * Policy 222: a node with this policy can't be deleted.
 */
public final class UndeletablePolicy implements Policy, OperationRestriction {

    @Override
    public PolicyId id() {
        return new PolicyId(222);
    }

    @Override
    public boolean canBeSetOnDirectories() {
        return true;
    }

    @Override
    public Optional<String> reasonToBlock(Operation operation) {
        return operation == Operation.DELETE ? Optional.of("can't be deleted") : Optional.empty();
    }
}
