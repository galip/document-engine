package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.SetPolicyCommand;
import com.galippala.documentmanagement.domain.node.Directory;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.OperationGuard;
import com.galippala.documentmanagement.domain.policy.Operation;
import com.galippala.documentmanagement.domain.policy.PolicyId;

final class SetPolicyHandler {

    private final NodeRepository repository;
    private final NodeLookup lookup;
    private final OperationGuard guard;

    SetPolicyHandler(NodeRepository repository, NodeLookup lookup, OperationGuard guard) {
        this.repository = repository;
        this.lookup = lookup;
        this.guard = guard;
    }

    CommandResult handle(SetPolicyCommand command) {
        Node node = lookup.node(command.nodeId());
        PolicyId policyId = new PolicyId(command.policyId());
        guard.check(node, Operation.SET_POLICY);
        guard.checkCanBeSetOn(node, policyId);
        node.setPolicy(policyId);
        repository.save(node);
        String type = node instanceof Directory ? "directory " : "document ";
        return new CommandResult.Message("Policy " + command.policyId() + " set on " + type + command.nodeId());
    }
}
