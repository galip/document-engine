package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.RenameCommand;
import com.galippala.documentmanagement.domain.node.Directory;
import com.galippala.documentmanagement.domain.node.DirectoryName;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.DocumentName;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.OperationGuard;
import com.galippala.documentmanagement.domain.node.PlacementRules;
import com.galippala.documentmanagement.domain.policy.Operation;

final class RenameHandler {

    private final NodeRepository repository;
    private final NodeLookup lookup;
    private final PlacementRules placementRules;
    private final OperationGuard guard;

    RenameHandler(NodeRepository repository, NodeLookup lookup, PlacementRules placementRules, OperationGuard guard) {
        this.repository = repository;
        this.lookup = lookup;
        this.placementRules = placementRules;
        this.guard = guard;
    }

    CommandResult handle(RenameCommand command) {
        Node node = lookup.node(command.nodeId());
        guard.check(node, Operation.RENAME);
        switch (node) {
            case Directory directory -> {
                DirectoryName name = new DirectoryName(command.name());
                placementRules.checkCanRename(directory, name);
                directory.rename(name);
            }
            case Document document -> {
                DocumentName name = new DocumentName(command.name());
                placementRules.checkCanRename(document, name);
                document.rename(name);
            }
        }
        repository.save(node);
        String type = node instanceof Directory ? "Directory " : "Document ";
        return new CommandResult.Message(type + command.nodeId() + " renamed to " + command.name());
    }
}
