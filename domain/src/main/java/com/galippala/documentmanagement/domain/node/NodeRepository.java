package com.galippala.documentmanagement.domain.node;

import java.util.Optional;

/**
 * Stores the nodes of the tree. Every method works on copies: a node that is found can be changed freely, and the
 * change is only stored when the node is saved.
 */
public interface NodeRepository extends NodeTree {

    Optional<Node> findById(NodeId id);

    boolean existsById(NodeId id);

    void save(Node node);

    void delete(NodeId id);

    /**
     * Returns a new id for a node the system creates by itself: the biggest id in use plus one.
     */
    NodeId nextId();
}
