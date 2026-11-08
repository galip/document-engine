package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;
import com.galippala.documentmanagement.domain.shared.AggregateRoot;

import java.util.Set;

public sealed interface Node extends AggregateRoot permits Directory, Document {

    NodeId id();

    NodeId parentId();

    NodeName name();

    Set<PolicyId> policies();

    void moveTo(NodeId newParentId);

    void setPolicy(PolicyId policyId);

    NodeSnapshot snapshot();

    static Node restore(NodeSnapshot snapshot) {
        return switch (snapshot) {
            case DirectorySnapshot directory -> Directory.restore(directory);
            case DocumentSnapshot document -> Document.restore(document);
        };
    }
}
