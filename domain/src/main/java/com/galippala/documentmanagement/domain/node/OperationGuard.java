package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.Operation;
import com.galippala.documentmanagement.domain.policy.OperationRestriction;
import com.galippala.documentmanagement.domain.policy.Policy;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.PolicyId;

import java.util.Optional;

/**
 * Checks the policies of a node before an operation on it, and checks if a policy can be set on a node.
 */
public final class OperationGuard {

    private final PolicyCatalog catalog;

    public OperationGuard(PolicyCatalog catalog) {
        this.catalog = catalog;
    }

    public void check(Node node, Operation operation) {
        for (PolicyId policyId : node.policies()) {
            Optional<String> reason = reasonToBlock(policyId, operation);
            if (reason.isPresent()) {
                throw new OperationNotAllowedException(
                        describe(node) + " has policy " + policyId.value() + " and " + reason.get());
            }
        }
    }

    public void checkCanBeSetOn(Node node, PolicyId policyId) {
        Policy policy = catalog.find(policyId);
        if (node instanceof Directory && !policy.canBeSetOnDirectories()) {
            throw new OperationNotAllowedException("Policy " + policyId.value() + " can't be set on directories");
        }
    }

    private Optional<String> reasonToBlock(PolicyId policyId, Operation operation) {
        return catalog.find(policyId) instanceof OperationRestriction restriction
                ? restriction.reasonToBlock(operation)
                : Optional.empty();
    }

    private static String describe(Node node) {
        return switch (node) {
            case Directory directory -> "Directory " + directory.id().value();
            case Document document -> "Document " + document.id().value();
        };
    }
}
