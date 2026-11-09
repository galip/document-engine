package com.galippala.documentmanagement.domain.node;

import java.util.List;

/**
 * Checks if a node can be placed in a directory: names must be unique in a directory and a directory can't have more
 * than 10 children.
 */
public final class PlacementRules {

    private static final int MAX_CHILDREN = 10;

    private final NodeTree tree;

    public PlacementRules(NodeTree tree) {
        this.tree = tree;
    }

    public void checkCanAdd(NodeId parentId, NodeName name) {
        List<Node> children = tree.findChildren(parentId);
        if (children.size() >= MAX_CHILDREN) {
            throw new OperationNotAllowedException(describe(parentId) + " already has " + MAX_CHILDREN + " children");
        }
        checkNameIsFree(parentId, children, name);
    }

    public void checkCanRename(Node node, NodeName newName) {
        List<Node> siblings = tree.findChildren(node.parentId()).stream()
                .filter(sibling -> !sibling.id().equals(node.id()))
                .toList();
        checkNameIsFree(node.parentId(), siblings, newName);
    }

    private static void checkNameIsFree(NodeId parentId, List<Node> children, NodeName name) {
        boolean taken = children.stream().anyMatch(child -> child.name().value().equals(name.value()));
        if (taken) {
            throw new OperationNotAllowedException(
                    describe(parentId) + " already has a node named \"" + name.value() + "\"");
        }
    }

    private static String describe(NodeId directoryId) {
        return NodeId.ROOT.equals(directoryId) ? "Root" : "Directory " + directoryId.value();
    }
}
