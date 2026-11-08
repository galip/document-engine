package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;
import com.galippala.documentmanagement.domain.shared.AggregateRoot;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class Directory implements AggregateRoot {

    private final NodeId id;
    private NodeId parentId;
    private DirectoryName name;
    private final Set<PolicyId> policies;

    private Directory(NodeId id, NodeId parentId, DirectoryName name, Set<PolicyId> policies) {
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.policies = policies;
    }

    public static Directory create(NodeId id, NodeId parentId, DirectoryName name) {
        return new Directory(id, parentId, name, new LinkedHashSet<>());
    }

    public void rename(DirectoryName newName) {
        name = newName;
    }

    public void moveTo(NodeId newParentId) {
        parentId = newParentId;
    }

    public void setPolicy(PolicyId policyId) {
        policies.add(policyId);
    }

    public NodeId id() {
        return id;
    }

    public NodeId parentId() {
        return parentId;
    }

    public DirectoryName name() {
        return name;
    }

    public Set<PolicyId> policies() {
        return Collections.unmodifiableSet(policies);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Directory directory && id.equals(directory.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
