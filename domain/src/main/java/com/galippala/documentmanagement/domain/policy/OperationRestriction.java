package com.galippala.documentmanagement.domain.policy;

import java.util.Optional;

/**
 * The capability of a policy to block operations on the node it is set on.
 */
public interface OperationRestriction {

    Optional<String> reasonToBlock(Operation operation);
}
