package com.galippala.documentmanagement.domain.node;

import java.util.List;

/**
 * Read-only access to the tree. Domain services that check rules about the tree only need this, not the whole
 * {@link NodeRepository}, so they can't change any node.
 */
@FunctionalInterface
public interface NodeTree {

    /**
     * Returns the direct children of a directory in the order they were added. A node that is moved to another parent
     * goes to the end of that parent's children.
     */
    List<Node> findChildren(NodeId parentId);
}
