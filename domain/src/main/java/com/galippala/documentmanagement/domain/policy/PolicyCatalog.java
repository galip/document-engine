package com.galippala.documentmanagement.domain.policy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The policies the system knows, found by their ids.
 */
public final class PolicyCatalog {

    private final Map<PolicyId, Policy> policies = new HashMap<>();

    public PolicyCatalog(List<Policy> policies) {
        for (Policy policy : policies) {
            if (this.policies.putIfAbsent(policy.id(), policy) != null) {
                throw new IllegalArgumentException("Policy " + policy.id().value() + " is registered more than once");
            }
        }
    }

    public Policy find(PolicyId id) {
        return Optional.ofNullable(policies.get(id))
                .orElseThrow(() -> new UnknownPolicyException("Unknown policy: " + id.value()));
    }
}
