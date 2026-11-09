package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.Operation;

import java.util.ArrayList;
import java.util.List;

/**
 * Deleting or moving a directory also deletes or moves everything inside it. This class checks every node of the
 * subtree first, so the operation is done for all of them or for none.
 */
public final class SubtreeInspector {

    private final NodeTree tree;
    private final OperationGuard guard;

    public SubtreeInspector(NodeTree tree, OperationGuard guard) {
        this.tree = tree;
        this.guard = guard;
    }

    /**
     * Returns the node and every node inside it. A parent always comes before its children.
     */
    public List<Node> subtreeOf(Node node) {
        List<Node> nodes = new ArrayList<>();
        collect(node, nodes);
        return nodes;
    }

    public void checkCanBeDeleted(Node node) {
        for (Node each : subtreeOf(node)) {
            guard.check(each, Operation.DELETE);
            if (each instanceof Document document) {
                document.checkCanBeDeleted();
            }
        }
    }

    public void checkCanBeMoved(Node node, NodeId targetId) {
        List<Node> subtree = subtreeOf(node);
        if (subtree.stream().anyMatch(each -> each.id().equals(targetId))) {
            throw new OperationNotAllowedException(
                    "Directory " + node.id().value() + " can't be moved into itself or a directory inside it");
        }
        for (Node each : subtree) {
            guard.check(each, Operation.MOVE);
            if (each instanceof Document document) {
                document.checkCanBeMoved();
            }
        }
    }

    private void collect(Node node, List<Node> nodes) {
        nodes.add(node);
        if (node instanceof Directory) {
            for (Node child : tree.findChildren(node.id())) {
                collect(child, nodes);
            }
        }
    }
}
