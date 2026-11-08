package com.galippala.documentmanagement.domain.policy;

/**
 * A rule that can be set on nodes.
 */
public interface Policy {

    PolicyId id();

    boolean canBeSetOnDirectories();
}
