package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.domain.node.Directory;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodePath;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.PathResolver;
import com.galippala.documentmanagement.domain.policy.PolicyId;

import java.util.List;

final class ListHandler {

    private final NodeRepository repository;
    private final PathResolver pathResolver;

    ListHandler(NodeRepository repository, PathResolver pathResolver) {
        this.repository = repository;
        this.pathResolver = pathResolver;
    }

    CommandResult handle(ListCommand command) {
        NodeId directoryId = pathResolver.resolveDirectory(NodePath.parse(command.path()));
        List<CommandResult.Child> children = repository.findChildren(directoryId).stream()
                .map(ListHandler::toChild)
                .toList();
        return new CommandResult.Children(children);
    }

    private static CommandResult.Child toChild(Node node) {
        NodeType type = node instanceof Directory ? NodeType.DIRECTORY : NodeType.FILE;
        List<Integer> policies = node.policies().stream().map(PolicyId::value).toList();
        return new CommandResult.Child(node.id().value(), node.name().value(), type, policies);
    }
}
