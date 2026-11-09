package com.galippala.documentmanagement.domain.node;

import java.util.Optional;

/**
 * Finds the node or directory a path points to, starting from root.
 */
public final class PathResolver {

    private final NodeTree tree;

    public PathResolver(NodeTree tree) {
        this.tree = tree;
    }

    public NodeId resolveDirectory(NodePath path) {
        NodeId current = NodeId.ROOT;
        for (DirectoryName segment : path.segments()) {
            Node child = findChild(current, segment.value())
                    .orElseThrow(() -> new NodeNotFoundException("Path \"" + path + "\" doesn't exist"));
            if (!(child instanceof Directory)) {
                throw new InvalidNodePathException("Path \"" + path + "\" is not a directory");
            }
            current = child.id();
        }
        return current;
    }

    /**
     * Finds the node a path points to. Unlike a directory path, the last part can be a document name.
     */
    public Node resolveNode(String path) {
        NodePath.requireAbsolute(path);
        String withoutTrailingSlash =
                path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        if (withoutTrailingSlash.equals("/")) {
            throw new InvalidNodePathException("Path \"/\" is root, not a node");
        }
        int lastSlash = withoutTrailingSlash.lastIndexOf('/');
        NodeId parentId = resolveDirectory(NodePath.parse(withoutTrailingSlash.substring(0, lastSlash + 1)));
        String name = withoutTrailingSlash.substring(lastSlash + 1);
        return findChild(parentId, name)
                .orElseThrow(() -> new NodeNotFoundException("Path \"" + path + "\" doesn't exist"));
    }

    private Optional<Node> findChild(NodeId parentId, String name) {
        return tree.findChildren(parentId).stream()
                .filter(child -> child.name().value().equals(name))
                .findFirst();
    }
}
