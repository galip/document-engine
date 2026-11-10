package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.MoveCommand;
import com.galippala.documentmanagement.domain.node.Directory;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodePath;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.PathResolver;
import com.galippala.documentmanagement.domain.node.PlacementRules;
import com.galippala.documentmanagement.domain.node.SubtreeInspector;
import com.galippala.documentmanagement.domain.policy.CopyOnMove;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;

final class MoveHandler {

    private final NodeRepository repository;
    private final PathResolver pathResolver;
    private final PlacementRules placementRules;
    private final SubtreeInspector subtreeInspector;
    private final PolicyCatalog catalog;

    MoveHandler(
            NodeRepository repository,
            PathResolver pathResolver,
            PlacementRules placementRules,
            SubtreeInspector subtreeInspector,
            PolicyCatalog catalog) {
        this.repository = repository;
        this.pathResolver = pathResolver;
        this.placementRules = placementRules;
        this.subtreeInspector = subtreeInspector;
        this.catalog = catalog;
    }

    CommandResult handle(MoveCommand command) {
        Node node = pathResolver.resolveNode(command.from());
        NodePath targetPath = NodePath.parse(command.to());
        NodeId targetId = pathResolver.resolveDirectory(targetPath);
        if (node.parentId().equals(targetId)) {
            throw new UseCaseException(describe(node) + " is already in " + targetPath);
        }
        subtreeInspector.checkCanBeMoved(node, targetId);
        placementRules.checkCanAdd(targetId, node.name());
        if (node instanceof Document document && copiesOnMove(document)) {
            Document copy = document.copyAs(repository.nextId(), targetId);
            repository.save(copy);
            return new CommandResult.Message(
                    describe(document) + " copied to " + targetPath + " as document " + copy.id().value());
        }
        node.moveTo(targetId);
        repository.save(node);
        return new CommandResult.Message(describe(node) + " moved to " + targetPath);
    }

    private boolean copiesOnMove(Document document) {
        return document.policies().stream().map(catalog::find).anyMatch(CopyOnMove.class::isInstance);
    }

    private static String describe(Node node) {
        return (node instanceof Directory ? "Directory " : "Document ") + node.id().value();
    }
}
