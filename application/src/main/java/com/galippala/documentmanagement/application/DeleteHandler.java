package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.DeleteCommand;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.SubtreeInspector;

final class DeleteHandler {

    private final NodeRepository repository;
    private final NodeLookup lookup;
    private final SubtreeInspector subtreeInspector;

    DeleteHandler(NodeRepository repository, NodeLookup lookup, SubtreeInspector subtreeInspector) {
        this.repository = repository;
        this.lookup = lookup;
        this.subtreeInspector = subtreeInspector;
    }

    CommandResult handle(DeleteCommand command) {
        Node node = lookup.node(command.nodeId());
        subtreeInspector.checkCanBeDeleted(node);
        for (Node each : subtreeInspector.subtreeOf(node)) {
            repository.delete(each.id());
        }
        String content = node instanceof Document document ? document.content().value() : "";
        return new CommandResult.Content(content);
    }
}
