package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;

import java.util.List;

public record DirectorySnapshot(NodeId id, NodeId parentId, DirectoryName name, List<PolicyId> policies)
        implements NodeSnapshot {

    public DirectorySnapshot {
        policies = List.copyOf(policies);
    }
}
