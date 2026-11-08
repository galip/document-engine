package com.galippala.documentmanagement.domain.node;

import java.util.List;
import java.util.Optional;

/**
 * Stores the nodes of the tree. Every method works on copies: a node that is found can be changed freely, and the
 * change is only stored when the node is saved.
 */
public interface NodeRepository {

    Optional<Node> findById(NodeId id);

    /**
     * Returns the direct children of a directory in the order they were added. A node that is moved to another parent
     * goes to the end of that parent's children.
     */
    List<Node> findChildren(NodeId parentId);

    boolean existsById(NodeId id);

    void save(Node node);

    void delete(NodeId id);

    /**
     * Returns a new id for a node the system creates by itself: the biggest id in use plus one.
     */
    NodeId nextId();
}
