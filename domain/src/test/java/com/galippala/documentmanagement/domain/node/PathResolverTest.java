package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PathResolverTest {

    private final Map<NodeId, List<Node>> children = new HashMap<>();
    private final PathResolver resolver = new PathResolver(parentId -> children.getOrDefault(parentId, List.of()));

    @Test
    void resolvesRootToTheRootId() {
        assertThat(resolver.resolveDirectory(NodePath.parse("/"))).isEqualTo(NodeId.ROOT);
    }

    @Test
    void resolvesADirectoryUnderRoot() {
        add(directory(1, NodeId.ROOT, "HR"));

        assertThat(resolver.resolveDirectory(NodePath.parse("/HR"))).isEqualTo(new NodeId(1));
    }

    @Test
    void resolvesADirectoryAmongItsSiblings() {
        add(directory(1, NodeId.ROOT, "HR"));
        add(directory(3, NodeId.ROOT, "IT"));

        assertThat(resolver.resolveDirectory(NodePath.parse("/IT"))).isEqualTo(new NodeId(3));
    }

    @Test
    void resolvesANestedDirectory() {
        add(directory(1, NodeId.ROOT, "HR"));
        add(directory(2, new NodeId(1), "education"));

        assertThat(resolver.resolveDirectory(NodePath.parse("/HR/education"))).isEqualTo(new NodeId(2));
    }

    @Test
    void aMissingDirectoryCanNotBeResolved() {
        add(directory(1, NodeId.ROOT, "HR"));
        NodePath path = NodePath.parse("/HR/education");

        assertThatThrownBy(() -> resolver.resolveDirectory(path))
                .isInstanceOf(NodeNotFoundException.class)
                .hasMessage("Path \"/HR/education\" doesn't exist");
    }

    @Test
    @DisplayName("[PATH-2] names in a path are case-sensitive")
    void namesAreCaseSensitive() {
        add(directory(1, NodeId.ROOT, "HR"));
        NodePath path = NodePath.parse("/hr");

        assertThatThrownBy(() -> resolver.resolveDirectory(path))
                .isInstanceOf(NodeNotFoundException.class)
                .hasMessage("Path \"/hr\" doesn't exist");
    }

    @Test
    @DisplayName("[CMD-CREATE-1] a path that points to a document is not a directory")
    void aDocumentIsNotADirectory() {
        add(directory(1, NodeId.ROOT, "HR"));
        add(Document.create(new NodeId(132), new NodeId(1), new DocumentName("notes")));
        NodePath path = NodePath.parse("/HR/notes");

        assertThatThrownBy(() -> resolver.resolveDirectory(path))
                .isInstanceOf(InvalidNodePathException.class)
                .hasMessage("Path \"/HR/notes\" is not a directory");
    }

    @Test
    void resolvesADocument() {
        add(directory(1, NodeId.ROOT, "HR"));
        add(directory(2, new NodeId(1), "education"));
        add(Document.create(new NodeId(132), new NodeId(2), new DocumentName("Education notes.txt")));

        Node node = resolver.resolveNode("/HR/education/Education notes.txt");

        assertThat(node.id()).isEqualTo(new NodeId(132));
    }

    @Test
    void resolvesADirectoryAsANode() {
        add(directory(1, NodeId.ROOT, "HR"));
        add(directory(2, new NodeId(1), "education"));

        Node node = resolver.resolveNode("/HR/education");

        assertThat(node.id()).isEqualTo(new NodeId(2));
    }

    @Test
    @DisplayName("[PATH-1] a trailing \"/\" is ignored")
    void ignoresATrailingSlash() {
        add(directory(1, NodeId.ROOT, "HR"));

        Node node = resolver.resolveNode("/HR/");

        assertThat(node.id()).isEqualTo(new NodeId(1));
    }

    @Test
    void aMissingNodeCanNotBeResolved() {
        add(directory(1, NodeId.ROOT, "HR"));

        assertThatThrownBy(() -> resolver.resolveNode("/HR/notes"))
                .isInstanceOf(NodeNotFoundException.class)
                .hasMessage("Path \"/HR/notes\" doesn't exist");
    }

    @Test
    @DisplayName("[ID-2] root is not a node, so it can't be resolved as one")
    void rootIsNotANode() {
        assertThatThrownBy(() -> resolver.resolveNode("/"))
                .isInstanceOf(InvalidNodePathException.class)
                .hasMessage("Path \"/\" is root, not a node");
    }

    @Test
    @DisplayName("[PATH-1] a node path must start with \"/\"")
    void aNodePathMustStartWithASlash() {
        assertThatThrownBy(() -> resolver.resolveNode("HR/notes"))
                .isInstanceOf(InvalidNodePathException.class)
                .hasMessage("Path must start with \"/\": \"HR/notes\"");
    }

    private void add(Node node) {
        children.computeIfAbsent(node.parentId(), parentId -> new ArrayList<>()).add(node);
    }

    private static Directory directory(int id, NodeId parentId, String name) {
        return Directory.create(new NodeId(id), parentId, new DirectoryName(name));
    }
}
