package com.galippala.documentmanagement.domain.node;

import java.util.Optional;

/**
 * Finds the directory a path points to, starting from root.
 */
public final class PathResolver {

    private final NodeTree tree;

    public PathResolver(NodeTree tree) {
        this.tree = tree;
    }

    public NodeId resolveDirectory(NodePath path) {
        NodeId current = NodeId.ROOT;
        for (DirectoryName segment : path.segments()) {
            Node child = findChild(current, segment)
                    .orElseThrow(() -> new NodeNotFoundException("Path \"" + path + "\" doesn't exist"));
            if (!(child instanceof Directory)) {
                throw new InvalidNodePathException("Path \"" + path + "\" is not a directory");
            }
            current = child.id();
        }
        return current;
    }

    private Optional<Node> findChild(NodeId parentId, DirectoryName name) {
        return tree.findChildren(parentId).stream()
                .filter(child -> child.name().value().equals(name.value()))
                .findFirst();
    }
}
