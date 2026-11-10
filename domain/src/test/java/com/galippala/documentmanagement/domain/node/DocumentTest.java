package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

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
        NodeId id = new NodeId(132);
        DocumentName name = new DocumentName("notes");

        assertThatThrownBy(() -> Document.create(id, NodeId.ROOT, name))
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
        DocumentContent newContent = new DocumentContent("new content");

        assertThatThrownBy(() -> document.setContent(newContent))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and its content can't be changed");
        assertThat(document.content().value()).isEmpty();
    }

    @Test
    void contentOfAPublishedDocumentCanNotBeChanged() {
        Document document = publishedDocument();
        DocumentContent newContent = new DocumentContent("new content");

        assertThatThrownBy(() -> document.setContent(newContent))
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
        DocumentName newName = new DocumentName("summary");

        assertThatThrownBy(() -> document.rename(newName))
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
        NodeId newParentId = new NodeId(5);

        assertThatThrownBy(() -> document.moveTo(newParentId))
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
    void aCopyGetsTheNewIdAndParent() {
        Document document = publishedDocument();

        Document copy = document.copyAs(new NodeId(133), new NodeId(5));

        assertThat(copy.id()).isEqualTo(new NodeId(133));
        assertThat(copy.parentId()).isEqualTo(new NodeId(5));
    }

    @Test
    void theOriginalStaysWhereItIsAfterACopy() {
        Document document = publishedDocument();

        document.copyAs(new NodeId(133), new NodeId(5));

        assertThat(document.id()).isEqualTo(new NodeId(132));
        assertThat(document.parentId()).isEqualTo(new NodeId(2));
    }

    @Test
    @DisplayName("[POL-333-3] a copy has the same name, content, status and policies as the original")
    void aCopyHasTheSameStateAsTheOriginal() {
        Document document = newDocument();
        document.setContent(new DocumentContent("some content to copy"));
        document.setPolicy(new PolicyId(333));
        document.setPolicy(new PolicyId(222));
        document.approve();
        document.approve();

        Document copy = document.copyAs(new NodeId(133), new NodeId(5));

        assertThat(copy.name()).isEqualTo(new DocumentName("notes"));
        assertThat(copy.content()).isEqualTo(new DocumentContent("some content to copy"));
        assertThat(copy.status()).isEqualTo(DocumentStatus.PUBLISHED);
        assertThat(copy.policies()).containsExactly(new PolicyId(333), new PolicyId(222));
    }

    @Test
    void aCopyDoesNotShareItsPoliciesWithTheOriginal() {
        Document document = newDocument();
        document.setPolicy(new PolicyId(333));
        Document copy = document.copyAs(new NodeId(133), new NodeId(5));

        copy.setPolicy(new PolicyId(222));

        assertThat(document.policies()).containsExactly(new PolicyId(333));
    }

    @Test
    @DisplayName("[POL-333-1] a REVIEW can't be copied, because it can't be moved")
    void aReviewCanNotBeCopied() {
        Document document = documentInReview();
        NodeId newId = new NodeId(133);
        NodeId newParentId = new NodeId(5);

        assertThatThrownBy(() -> document.copyAs(newId, newParentId))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and can't be moved");
    }

    @Test
    @DisplayName("[POL-333-1] a DRAFT can't be copied to root, because it can't be moved there")
    void aDraftCanNotBeCopiedToRoot() {
        Document document = newDocument();
        NodeId newId = new NodeId(133);

        assertThatThrownBy(() -> document.copyAs(newId, NodeId.ROOT))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("A DRAFT document can't be moved to root");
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

    @Test
    void aDraftCanBeMovedWithItsDirectory() {
        assertThatCode(newDocument()::checkCanBeMoved).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[LC-5] a REVIEW document can't be moved with its directory")
    void aReviewCanNotBeMovedWithItsDirectory() {
        assertThatThrownBy(documentInReview()::checkCanBeMoved)
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and can't be moved");
    }

    @Test
    void aPolicyCanBeSetOnADraft() {
        Document document = newDocument();

        document.setPolicy(new PolicyId(222));

        assertThat(document.policies()).containsExactly(new PolicyId(222));
    }

    @Test
    void aPolicyCanBeSetOnAPublishedDocument() {
        Document document = publishedDocument();

        document.setPolicy(new PolicyId(222));

        assertThat(document.policies()).containsExactly(new PolicyId(222));
    }

    @Test
    void aPolicyCanNotBeSetOnAReview() {
        Document document = documentInReview();
        PolicyId policyId = new PolicyId(222);

        assertThatThrownBy(() -> document.setPolicy(policyId))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and policies can't be set on it");
        assertThat(document.policies()).isEmpty();
    }

    @Test
    @DisplayName("[CMD-POLICY-2] setting a policy that is already set changes nothing")
    void settingTheSamePolicyAgainChangesNothing() {
        Document document = newDocument();
        document.setPolicy(new PolicyId(222));

        document.setPolicy(new PolicyId(222));

        assertThat(document.policies()).containsExactly(new PolicyId(222));
    }

    @Test
    void policiesKeepTheOrderTheyWereSetIn() {
        Document document = newDocument();

        document.setPolicy(new PolicyId(333));
        document.setPolicy(new PolicyId(222));

        assertThat(document.policies()).containsExactly(new PolicyId(333), new PolicyId(222));
    }

    @Test
    @DisplayName("[LC-2] make-draft removes all policies")
    void makeDraftRemovesAllPolicies() {
        Document document = publishedDocument();
        document.setPolicy(new PolicyId(222));

        document.makeDraft();

        assertThat(document.policies()).isEmpty();
    }

    @Test
    @DisplayName("[LC-2] reject keeps the policies")
    void rejectKeepsThePolicies() {
        Document document = newDocument();
        document.setPolicy(new PolicyId(222));
        document.approve();

        document.reject();

        assertThat(document.policies()).containsExactly(new PolicyId(222));
    }

    @Test
    void policiesCanNotBeChangedFromOutside() {
        Set<PolicyId> policies = newDocument().policies();
        PolicyId policyId = new PolicyId(222);

        assertThatThrownBy(() -> policies.add(policyId)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void aRestoredDocumentHasTheSameStateAsTheOriginal() {
        Document document = newDocument();
        document.setContent(new DocumentContent("some content to save"));
        document.setPolicy(new PolicyId(333));
        document.setPolicy(new PolicyId(222));
        document.approve();
        DocumentSnapshot snapshot = document.snapshot();

        Document restored = Document.restore(snapshot);

        assertThat(restored.snapshot()).isEqualTo(snapshot);
    }

    @Test
    void aPublishedDocumentMovedToRootCanBeRestored() {
        Document document = publishedDocument();
        document.moveTo(NodeId.ROOT);

        Document restored = Document.restore(document.snapshot());

        assertThat(restored.parentId()).isEqualTo(NodeId.ROOT);
    }

    @Test
    void aSnapshotDoesNotChangeWhenTheDocumentChanges() {
        Document document = newDocument();
        DocumentSnapshot snapshot = document.snapshot();

        document.setContent(new DocumentContent("some content to save"));
        document.setPolicy(new PolicyId(222));

        assertThat(snapshot.content().value()).isEmpty();
        assertThat(snapshot.policies()).isEmpty();
    }

    @Test
    void aSnapshotDoesNotChangeWhenTheRestoredDocumentChanges() {
        DocumentSnapshot snapshot = newDocument().snapshot();
        Document restored = Document.restore(snapshot);

        restored.setPolicy(new PolicyId(222));

        assertThat(snapshot.policies()).isEmpty();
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
