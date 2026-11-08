package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentTest {

    @Test
    void isCreatedWithTheGivenIdParentAndName() {
        Document document = Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes"));

        assertThat(document.id()).isEqualTo(new NodeId(132));
        assertThat(document.parentId()).isEqualTo(new NodeId(2));
        assertThat(document.name()).isEqualTo(new DocumentName("notes"));
    }

    @Test
    void startsInDraft() {
        assertThat(newDocument().status()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    @DisplayName("[SIZE-2] a new document starts with empty content")
    void startsWithEmptyContent() {
        assertThat(newDocument().content().value()).isEmpty();
    }

    @Test
    void startsWithoutPolicies() {
        assertThat(newDocument().policies()).isEmpty();
    }

    @Test
    @DisplayName("[ROOT-1] a document can't be created directly under root")
    void canNotBeCreatedDirectlyUnderRoot() {
        assertThatThrownBy(() -> Document.create(new NodeId(132), NodeId.ROOT, new DocumentName("notes")))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Documents can't be created directly under root");
    }

    @Test
    void documentsWithTheSameIdAreEqual() {
        Document document = Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes"));
        Document sameIdElsewhere = Document.create(new NodeId(132), new NodeId(3), new DocumentName("summary"));

        assertThat(document).isEqualTo(sameIdElsewhere).hasSameHashCodeAs(sameIdElsewhere);
    }

    @Test
    void documentsWithDifferentIdsAreNotEqual() {
        Document document = Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes"));
        Document otherDocument = Document.create(new NodeId(133), new NodeId(2), new DocumentName("notes"));

        assertThat(document).isNotEqualTo(otherDocument);
    }

    private static Document newDocument() {
        return Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes"));
    }
}
