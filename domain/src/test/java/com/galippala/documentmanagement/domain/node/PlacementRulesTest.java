package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlacementRulesTest {

    private final Map<NodeId, List<Node>> children = new HashMap<>();
    private final PlacementRules rules = new PlacementRules(parentId -> children.getOrDefault(parentId, List.of()));

    @Test
    void aNodeCanBeAddedToAnEmptyDirectory() {
        assertThatCode(() -> rules.checkCanAdd(new NodeId(1), new DocumentName("notes")))
                .doesNotThrowAnyException();
    }

    @Test
    void aDirectoryCanHave10Children() {
        addDirectories(new NodeId(1), 9);

        assertThatCode(() -> rules.checkCanAdd(new NodeId(1), new DocumentName("notes")))
                .doesNotThrowAnyException();
    }

    @Test
    void aDirectoryCanNotHaveMoreThan10Children() {
        addDirectories(new NodeId(1), 10);
        NodeId parentId = new NodeId(1);
        DocumentName name = new DocumentName("notes");

        assertThatThrownBy(() -> rules.checkCanAdd(parentId, name))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 1 already has 10 children");
    }

    @Test
    @DisplayName("[CAP-1] root can't have more than 10 children either")
    void rootCanNotHaveMoreThan10Children() {
        addDirectories(NodeId.ROOT, 10);
        DirectoryName name = new DirectoryName("IT");

        assertThatThrownBy(() -> rules.checkCanAdd(NodeId.ROOT, name))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Root already has 10 children");
    }

    @Test
    @DisplayName("[CAP-1] only direct children are counted")
    void onlyDirectChildrenAreCounted() {
        addDirectories(new NodeId(1), 9);
        addDirectories(new NodeId(100), 10);

        assertThatCode(() -> rules.checkCanAdd(new NodeId(1), new DocumentName("notes")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[NAME-1] two nodes in the same directory can't have the same name")
    void aNameCanBeUsedOnlyOnceInADirectory() {
        add(document(132, 1, "notes"));
        NodeId parentId = new NodeId(1);
        DocumentName name = new DocumentName("notes");

        assertThatThrownBy(() -> rules.checkCanAdd(parentId, name))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 1 already has a node named \"notes\"");
    }

    @Test
    @DisplayName("[NAME-1] a directory and a document in the same directory can't have the same name")
    void aDirectoryAndADocumentCanNotHaveTheSameName() {
        add(document(132, 1, "notes"));
        NodeId parentId = new NodeId(1);
        DirectoryName name = new DirectoryName("notes");

        assertThatThrownBy(() -> rules.checkCanAdd(parentId, name))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 1 already has a node named \"notes\"");
    }

    @Test
    void theSameNameCanBeUsedInAnotherDirectory() {
        add(document(132, 1, "notes"));

        assertThatCode(() -> rules.checkCanAdd(new NodeId(2), new DocumentName("notes")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[PATH-2] names are case-sensitive, so \"Notes\" and \"notes\" are different")
    void namesAreCaseSensitive() {
        add(document(132, 1, "notes"));

        assertThatCode(() -> rules.checkCanAdd(new NodeId(1), new DocumentName("Notes")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[NAME-1] a node can't be renamed to the name of a sibling")
    void aNodeCanNotBeRenamedToTheNameOfASibling() {
        Document document = document(132, 1, "notes");
        add(document);
        add(document(133, 1, "summary"));
        DocumentName newName = new DocumentName("summary");

        assertThatThrownBy(() -> rules.checkCanRename(document, newName))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 1 already has a node named \"summary\"");
    }

    @Test
    void aNodeCanBeRenamedToItsOwnName() {
        Document document = document(132, 1, "notes");
        add(document);

        assertThatCode(() -> rules.checkCanRename(document, new DocumentName("notes")))
                .doesNotThrowAnyException();
    }

    @Test
    void aRenameDoesNotCheckTheNumberOfChildren() {
        addDirectories(new NodeId(1), 9);
        Document document = document(132, 1, "notes");
        add(document);

        assertThatCode(() -> rules.checkCanRename(document, new DocumentName("summary")))
                .doesNotThrowAnyException();
    }

    private void add(Node node) {
        children.computeIfAbsent(node.parentId(), parentId -> new ArrayList<>()).add(node);
    }

    private void addDirectories(NodeId parentId, int count) {
        for (int i = 1; i <= count; i++) {
            add(Directory.create(new NodeId(parentId.value() * 1000 + i), parentId, new DirectoryName("dir" + i)));
        }
    }

    private static Document document(int id, int parentId, String name) {
        return Document.create(new NodeId(id), new NodeId(parentId), new DocumentName(name));
    }
}
