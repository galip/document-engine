package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;

import java.util.List;

public record DocumentSnapshot(
        NodeId id,
        NodeId parentId,
        DocumentName name,
        DocumentStatus status,
        DocumentContent content,
        List<PolicyId> policies)
        implements NodeSnapshot {

    public DocumentSnapshot {
        policies = List.copyOf(policies);
    }
}
