package com.galippala.documentmanagement.domain.policy;

/**
 * Policy 333: when the document it is set on is moved, the original stays where it is and a copy is created at the new
 * place.
 */
public final class CopyPolicy implements Policy, CopyOnMove {

    @Override
    public PolicyId id() {
        return new PolicyId(333);
    }

    @Override
    public boolean canBeSetOnDirectories() {
        return false;
    }
}
