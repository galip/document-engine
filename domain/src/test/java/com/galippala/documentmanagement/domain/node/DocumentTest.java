package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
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

    @Test
    void approveMovesADraftToReview() {
        Document document = newDocument();

        document.approve();

        assertThat(document.status()).isEqualTo(DocumentStatus.REVIEW);
    }

    @Test
    void approveMovesAReviewToPublished() {
        Document document = documentInReview();

        document.approve();

        assertThat(document.status()).isEqualTo(DocumentStatus.PUBLISHED);
    }

    @Test
    @DisplayName("[LC-1] a PUBLISHED document can't be approved and stays PUBLISHED")
    void publishedCanNotBeApproved() {
        Document document = publishedDocument();

        assertThatThrownBy(document::approve)
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in PUBLISHED and can't be approved");
        assertThat(document.status()).isEqualTo(DocumentStatus.PUBLISHED);
    }

    @Test
    void rejectMovesAReviewBackToDraft() {
        Document document = documentInReview();

        document.reject();

        assertThat(document.status()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    @DisplayName("[LC-1] a DRAFT document can't be rejected and stays DRAFT")
    void draftCanNotBeRejected() {
        Document document = newDocument();

        assertThatThrownBy(document::reject)
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in DRAFT and can't be rejected");
        assertThat(document.status()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    void makeDraftMovesAPublishedDocumentBackToDraft() {
        Document document = publishedDocument();

        document.makeDraft();

        assertThat(document.status()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    @DisplayName("[LC-1] a DRAFT document can't be made draft and stays DRAFT")
    void draftCanNotBeMadeDraft() {
        Document document = newDocument();

        assertThatThrownBy(document::makeDraft)
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in DRAFT and can't be made draft");
        assertThat(document.status()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    void contentOfADraftCanBeChanged() {
        Document document = newDocument();

        document.setContent(new DocumentContent("some content to save"));

        assertThat(document.content()).isEqualTo(new DocumentContent("some content to save"));
    }

    @Test
    @DisplayName("[LC-3] the content of a REVIEW document can't be changed")
    void contentOfAReviewCanNotBeChanged() {
        Document document = documentInReview();

        assertThatThrownBy(() -> document.setContent(new DocumentContent("new content")))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and its content can't be changed");
        assertThat(document.content().value()).isEmpty();
    }

    @Test
    void contentOfAPublishedDocumentCanNotBeChanged() {
        Document document = publishedDocument();

        assertThatThrownBy(() -> document.setContent(new DocumentContent("new content")))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in PUBLISHED and its content can't be changed");
        assertThat(document.content().value()).isEmpty();
    }

    @Test
    void aDraftCanBeRenamed() {
        Document document = newDocument();

        document.rename(new DocumentName("summary"));

        assertThat(document.name()).isEqualTo(new DocumentName("summary"));
    }

    @Test
    void aPublishedDocumentCanBeRenamed() {
        Document document = publishedDocument();

        document.rename(new DocumentName("summary"));

        assertThat(document.name()).isEqualTo(new DocumentName("summary"));
    }

    @Test
    void aReviewCanNotBeRenamed() {
        Document document = documentInReview();

        assertThatThrownBy(() -> document.rename(new DocumentName("summary")))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and can't be renamed");
        assertThat(document.name()).isEqualTo(new DocumentName("notes"));
    }

    @Test
    void aDraftCanBeMovedToAnotherDirectory() {
        Document document = newDocument();

        document.moveTo(new NodeId(5));

        assertThat(document.parentId()).isEqualTo(new NodeId(5));
    }

    @Test
    void aReviewCanNotBeMoved() {
        Document document = documentInReview();

        assertThatThrownBy(() -> document.moveTo(new NodeId(5)))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and can't be moved");
        assertThat(document.parentId()).isEqualTo(new NodeId(2));
    }

    @Test
    void aDraftCanNotBeMovedToRoot() {
        Document document = newDocument();

        assertThatThrownBy(() -> document.moveTo(NodeId.ROOT))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("A DRAFT document can't be moved to root");
        assertThat(document.parentId()).isEqualTo(new NodeId(2));
    }

    @Test
    void aPublishedDocumentCanBeMovedToRoot() {
        Document document = publishedDocument();

        document.moveTo(NodeId.ROOT);

        assertThat(document.parentId()).isEqualTo(NodeId.ROOT);
    }

    @Test
    @DisplayName("[ROOT-2] a PUBLISHED document directly under root can't be made draft")
    void aPublishedDocumentUnderRootCanNotBeMadeDraft() {
        Document document = publishedDocument();
        document.moveTo(NodeId.ROOT);

        assertThatThrownBy(document::makeDraft)
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is directly under root and can't be made draft");
        assertThat(document.status()).isEqualTo(DocumentStatus.PUBLISHED);
    }

    @Test
    void aDraftCanBeDeleted() {
        assertThatCode(newDocument()::checkCanBeDeleted).doesNotThrowAnyException();
    }

    @Test
    void aPublishedDocumentCanBeDeleted() {
        assertThatCode(publishedDocument()::checkCanBeDeleted).doesNotThrowAnyException();
    }

    @Test
    void aReviewCanNotBeDeleted() {
        assertThatThrownBy(documentInReview()::checkCanBeDeleted)
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and can't be deleted");
    }

    private static Document newDocument() {
        return Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes"));
    }

    private static Document documentInReview() {
        Document document = newDocument();
        document.approve();
        return document;
    }

    private static Document publishedDocument() {
        Document document = documentInReview();
        document.approve();
        return document;
    }
}
