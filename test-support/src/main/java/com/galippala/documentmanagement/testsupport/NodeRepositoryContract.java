package com.galippala.documentmanagement.testsupport;

import com.galippala.documentmanagement.domain.node.Directory;
import com.galippala.documentmanagement.domain.node.DirectoryName;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.DocumentContent;
import com.galippala.documentmanagement.domain.node.DocumentName;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The behaviour every {@link NodeRepository} must have. A test for an implementation extends this class and only says
 * how to create an empty repository, so every implementation is checked with the same tests.
 *
 * <p>The test methods are public because the test classes that extend this class are in other packages.
 */
public abstract class NodeRepositoryContract {

    private static final String EDUCATION = "education";
    private static final String TRAINING = "training";
    private static final String NOTES = "notes";
    private static final String CONTENT = "some content to save";

    private NodeRepository repository;

    protected abstract NodeRepository createEmptyRepository();

    @BeforeEach
    public void createRepository() {
        repository = createEmptyRepository();
    }

    @Test
    public void findsASavedDirectory() {
        Directory directory = directory(2, 1, EDUCATION);

        repository.save(directory);

        assertThat(repository.findById(new NodeId(2))).hasValueSatisfying(found -> assertThat(found.snapshot())
                .isEqualTo(directory.snapshot()));
    }

    @Test
    public void findsASavedDocument() {
        Document document = document(132, 2, NOTES);
        document.setContent(new DocumentContent(CONTENT));
        document.approve();

        repository.save(document);

        assertThat(repository.findById(new NodeId(132))).hasValueSatisfying(found -> assertThat(found.snapshot())
                .isEqualTo(document.snapshot()));
    }

    @Test
    public void findsNothingForAnUnknownId() {
        assertThat(repository.findById(new NodeId(132))).isEmpty();
    }

    @Test
    public void knowsWhetherAnIdIsInUse() {
        repository.save(directory(2, 1, EDUCATION));

        assertThat(repository.existsById(new NodeId(2))).isTrue();
        assertThat(repository.existsById(new NodeId(3))).isFalse();
    }

    @Test
    public void aChangeToAFoundNodeIsNotStoredUntilTheNodeIsSaved() {
        repository.save(document(132, 2, NOTES));
        Document found = (Document) repository.findById(new NodeId(132)).orElseThrow();

        found.setContent(new DocumentContent(CONTENT));

        Document foundAgain = (Document) repository.findById(new NodeId(132)).orElseThrow();
        assertThat(foundAgain.content().value()).isEmpty();
    }

    @Test
    public void savingAFoundNodeStoresItsChanges() {
        repository.save(document(132, 2, NOTES));
        Document found = (Document) repository.findById(new NodeId(132)).orElseThrow();
        found.setContent(new DocumentContent(CONTENT));

        repository.save(found);

        Document foundAgain = (Document) repository.findById(new NodeId(132)).orElseThrow();
        assertThat(foundAgain.content()).isEqualTo(new DocumentContent(CONTENT));
    }

    @Test
    public void deletesANode() {
        repository.save(directory(2, 1, EDUCATION));

        repository.delete(new NodeId(2));

        assertThat(repository.findById(new NodeId(2))).isEmpty();
        assertThat(repository.existsById(new NodeId(2))).isFalse();
    }

    @Test
    @DisplayName("[CMD-LIST-2] children are found in the order they were added")
    public void findsChildrenInTheOrderTheyWereAdded() {
        repository.save(directory(3, 1, TRAINING));
        repository.save(document(4, 1, NOTES));
        repository.save(directory(2, 1, EDUCATION));
        repository.save(directory(5, 9, "other"));
        repository.save(directory(6, 2, "grandchild"));

        assertThat(repository.findChildren(new NodeId(1))).extracting(Node::id)
                .containsExactly(new NodeId(3), new NodeId(4), new NodeId(2));
    }

    @Test
    @DisplayName("[CMD-LIST-2] a moved node goes to the end of its new parent's children")
    public void aMovedNodeGoesToTheEndOfItsNewParentsChildren() {
        repository.save(directory(2, 1, EDUCATION));
        repository.save(directory(3, 1, TRAINING));
        repository.save(directory(4, 9, "archive"));
        Node moved = repository.findById(new NodeId(2)).orElseThrow();
        moved.moveTo(new NodeId(9));

        repository.save(moved);

        assertThat(repository.findChildren(new NodeId(9))).extracting(Node::id)
                .containsExactly(new NodeId(4), new NodeId(2));
        assertThat(repository.findChildren(new NodeId(1))).extracting(Node::id).containsExactly(new NodeId(3));
    }

    @Test
    @DisplayName("[CMD-LIST-2] a renamed node keeps its place among its parent's children")
    public void aRenamedNodeKeepsItsPlace() {
        repository.save(directory(2, 1, EDUCATION));
        repository.save(directory(3, 1, TRAINING));
        Directory renamed = (Directory) repository.findById(new NodeId(2)).orElseThrow();
        renamed.rename(new DirectoryName("courses"));

        repository.save(renamed);

        assertThat(repository.findChildren(new NodeId(1))).extracting(Node::id)
                .containsExactly(new NodeId(2), new NodeId(3));
    }

    @Test
    public void theFirstNewIdIsOne() {
        assertThat(repository.nextId()).isEqualTo(new NodeId(1));
    }

    @Test
    @DisplayName("[POL-333-2] a new id is the biggest id in use plus one")
    public void aNewIdIsTheBiggestIdInUsePlusOne() {
        repository.save(directory(2, 1, EDUCATION));
        repository.save(document(132, 2, NOTES));
        repository.save(directory(7, 1, TRAINING));

        assertThat(repository.nextId()).isEqualTo(new NodeId(133));
    }

    private static Directory directory(long id, long parentId, String name) {
        return Directory.create(new NodeId(id), new NodeId(parentId), new DirectoryName(name));
    }

    private static Document document(long id, long parentId, String name) {
        return Document.create(new NodeId(id), new NodeId(parentId), new DocumentName(name));
    }
}
