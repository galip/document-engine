package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Directory implements Node {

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

    public static Directory restore(DirectorySnapshot snapshot) {
        return new Directory(
                snapshot.id(), snapshot.parentId(), snapshot.name(), new LinkedHashSet<>(snapshot.policies()));
    }

    public void rename(DirectoryName newName) {
        name = newName;
    }

    @Override
    public void moveTo(NodeId newParentId) {
        parentId = newParentId;
    }

    @Override
    public void setPolicy(PolicyId policyId) {
        policies.add(policyId);
    }

    @Override
    public DirectorySnapshot snapshot() {
        return new DirectorySnapshot(id, parentId, name, List.copyOf(policies));
    }

    @Override
    public NodeId id() {
        return id;
    }

    @Override
    public NodeId parentId() {
        return parentId;
    }

    @Override
    public DirectoryName name() {
        return name;
    }

    @Override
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
