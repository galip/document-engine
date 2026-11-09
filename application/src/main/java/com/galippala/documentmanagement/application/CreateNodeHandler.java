package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.domain.node.Directory;
import com.galippala.documentmanagement.domain.node.DirectoryName;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.DocumentName;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodePath;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.OperationGuard;
import com.galippala.documentmanagement.domain.node.PathResolver;
import com.galippala.documentmanagement.domain.node.PlacementRules;
import com.galippala.documentmanagement.domain.policy.PolicyId;

final class CreateNodeHandler {

    private final NodeRepository repository;
    private final PathResolver pathResolver;
    private final PlacementRules placementRules;
    private final OperationGuard guard;

    CreateNodeHandler(
            NodeRepository repository,
            PathResolver pathResolver,
            PlacementRules placementRules,
            OperationGuard guard) {
        this.repository = repository;
        this.pathResolver = pathResolver;
        this.placementRules = placementRules;
        this.guard = guard;
    }

    CommandResult handle(CreateNodeCommand command) {
        NodeId parentId = pathResolver.resolveDirectory(NodePath.parse(command.path()));
        NodeId id = new NodeId(command.id());

        if (NodeId.ROOT.equals(id) || repository.existsById(id)) {
            throw new UseCaseException("Id " + id.value() + " is already in use");
        }

        Node node = switch (command.type()) {
            case DIRECTORY -> Directory.create(id, parentId, new DirectoryName(command.name()));
            case FILE -> Document.create(id, parentId, new DocumentName(command.name()));
        };
        placementRules.checkCanAdd(parentId, node.name());
        for (Integer value : command.policies()) {
            PolicyId policyId = new PolicyId(value);
            guard.checkCanBeSetOn(node, policyId);
            node.setPolicy(policyId);
        }
        repository.save(node);
        String type = node instanceof Directory ? "Directory " : "Document ";
        return new CommandResult.Message(type + command.name() + " created");
    }
}
