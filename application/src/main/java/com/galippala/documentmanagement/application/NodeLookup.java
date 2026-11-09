package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodeRepository;

/**
 * Finds the node a command refers to by its id.
 */
final class NodeLookup {

    private final NodeRepository repository;

    NodeLookup(NodeRepository repository) {
        this.repository = repository;
    }

    Node node(long id) {
        return repository.findById(new NodeId(id))
                .orElseThrow(() -> new UseCaseException("Node " + id + " doesn't exist"));
    }

    Document document(long id) {
        if (node(id) instanceof Document document) {
            return document;
        }
        throw new UseCaseException("Directory " + id + " is not a document");
    }
}
