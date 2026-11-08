package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentStatusTest {

    @ParameterizedTest
    @CsvSource({"DRAFT, REVIEW", "REVIEW, PUBLISHED"})
    void approveMovesToTheNextStatus(DocumentStatus from, DocumentStatus to) {
        assertThat(from.afterApprove()).contains(to);
    }

    @Test
    @DisplayName("[LC-1] a PUBLISHED document can't be approved")
    void publishedCanNotBeApproved() {
        assertThat(DocumentStatus.PUBLISHED.afterApprove()).isEmpty();
    }

    @Test
    void rejectMovesReviewBackToDraft() {
        assertThat(DocumentStatus.REVIEW.afterReject()).contains(DocumentStatus.DRAFT);
    }

    @ParameterizedTest
    @DisplayName("[LC-1] DRAFT and PUBLISHED documents can't be rejected")
    @EnumSource(
            value = DocumentStatus.class,
            names = {"DRAFT", "PUBLISHED"})
    void draftAndPublishedCanNotBeRejected(DocumentStatus status) {
        assertThat(status.afterReject()).isEmpty();
    }

    @Test
    void makeDraftMovesPublishedBackToDraft() {
        assertThat(DocumentStatus.PUBLISHED.afterMakeDraft()).contains(DocumentStatus.DRAFT);
    }

    @ParameterizedTest
    @DisplayName("[LC-1] DRAFT and REVIEW documents can't be made draft")
    @EnumSource(
            value = DocumentStatus.class,
            names = {"DRAFT", "REVIEW"})
    void draftAndReviewCanNotBeMadeDraft(DocumentStatus status) {
        assertThat(status.afterMakeDraft()).isEmpty();
    }

    @ParameterizedTest
    @DisplayName("[LC-3] content can only be changed in DRAFT")
    @CsvSource({"DRAFT, true", "REVIEW, false", "PUBLISHED, false"})
    void contentCanOnlyBeChangedInDraft(DocumentStatus status, boolean allowed) {
        assertThat(status.allowsContentChange()).isEqualTo(allowed);
    }

    @ParameterizedTest
    @CsvSource({"DRAFT, false", "REVIEW, true", "PUBLISHED, false"})
    void onlyReviewIsLocked(DocumentStatus status, boolean locked) {
        assertThat(status.isLocked()).isEqualTo(locked);
    }
}
