package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.BusinessHours;
import com.galippala.documentmanagement.domain.policy.CopyPolicy;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.PolicyId;
import com.galippala.documentmanagement.domain.policy.TimeBasedActionPolicy;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubtreeInspectorTest {

    private final Map<NodeId, List<Node>> children = new HashMap<>();
    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final PolicyCatalog catalog = new PolicyCatalog(List.of(
            new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock),
            new UndeletablePolicy(),
            new CopyPolicy()));
    private final SubtreeInspector inspector =
            new SubtreeInspector(parentId -> children.getOrDefault(parentId, List.of()), new OperationGuard(catalog));

    private final Directory hr = add(Directory.create(new NodeId(1), NodeId.ROOT, new DirectoryName("HR")));
    private final Directory education =
            add(Directory.create(new NodeId(2), new NodeId(1), new DirectoryName("education")));
    private final Document notes = add(Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes")));

    @Test
    void theSubtreeOfADocumentIsTheDocumentItself() {
        assertThat(inspector.subtreeOf(notes)).containsExactly(notes);
    }

    @Test
    void theSubtreeOfADirectoryContainsEveryNodeInsideIt() {
        Document summary = add(Document.create(new NodeId(133), new NodeId(1), new DocumentName("summary")));

        assertThat(inspector.subtreeOf(hr)).containsExactly(hr, education, notes, summary);
    }

    @Test
    void aDirectoryWithDraftDocumentsCanBeDeleted() {
        assertThatCode(() -> inspector.checkCanBeDeleted(hr)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[LC-5] a directory with a REVIEW document inside can't be deleted")
    void aDirectoryWithAReviewDocumentCanNotBeDeleted() {
        notes.approve();

        assertThatThrownBy(() -> inspector.checkCanBeDeleted(hr))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and can't be deleted");
    }

    @Test
    void aDirectoryWithPolicy222CanNotBeDeleted() {
        hr.setPolicy(new PolicyId(222));

        assertThatThrownBy(() -> inspector.checkCanBeDeleted(hr))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 1 has policy 222 and can't be deleted");
    }

    @Test
    @DisplayName("[POL-222-2] a directory with a 222 node inside can't be deleted")
    void aDirectoryWithAnUndeletableNodeInsideCanNotBeDeleted() {
        notes.setPolicy(new PolicyId(222));

        assertThatThrownBy(() -> inspector.checkCanBeDeleted(hr))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 has policy 222 and can't be deleted");
    }

    @Test
    @DisplayName("[POL-111-3] outside business hours, a directory with a 111 document inside can't be deleted")
    void aDirectoryWithATimeBasedDocumentCanNotBeDeletedOutsideBusinessHours() {
        notes.setPolicy(new PolicyId(111));

        assertThatThrownBy(() -> inspector.checkCanBeDeleted(hr))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 has policy 111 and can only be listed outside business hours");
    }

    @Test
    void aDirectoryWithDraftDocumentsCanBeMoved() {
        Directory it = add(Directory.create(new NodeId(3), NodeId.ROOT, new DirectoryName("IT")));

        assertThatCode(() -> inspector.checkCanBeMoved(education, it.id())).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[ROOT-3] a directory with DRAFT documents inside can be moved to root")
    void aDirectoryWithDraftDocumentsCanBeMovedToRoot() {
        assertThatCode(() -> inspector.checkCanBeMoved(education, NodeId.ROOT)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[LC-5] a directory with a REVIEW document inside can't be moved")
    void aDirectoryWithAReviewDocumentCanNotBeMoved() {
        notes.approve();

        assertThatThrownBy(() -> inspector.checkCanBeMoved(education, NodeId.ROOT))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 is in REVIEW and can't be moved");
    }

    @Test
    @DisplayName("[POL-222-3] a directory with a 222 node inside can be moved")
    void aDirectoryWithAnUndeletableNodeInsideCanBeMoved() {
        notes.setPolicy(new PolicyId(222));

        assertThatCode(() -> inspector.checkCanBeMoved(education, NodeId.ROOT)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[POL-111-3] outside business hours, a directory with a 111 document inside can't be moved")
    void aDirectoryWithATimeBasedDocumentCanNotBeMovedOutsideBusinessHours() {
        notes.setPolicy(new PolicyId(111));

        assertThatThrownBy(() -> inspector.checkCanBeMoved(education, NodeId.ROOT))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 has policy 111 and can only be listed outside business hours");
    }

    @Test
    @DisplayName("[CMD-MOVE-2] a directory can't be moved into itself")
    void aDirectoryCanNotBeMovedIntoItself() {
        NodeId newParentId = hr.id();

        assertThatThrownBy(() -> inspector.checkCanBeMoved(hr, newParentId))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 1 can't be moved into itself or a directory inside it");
    }

    @Test
    @DisplayName("[CMD-MOVE-2] a directory can't be moved into a directory inside it")
    void aDirectoryCanNotBeMovedIntoADirectoryInsideIt() {
        NodeId newParentId = education.id();

        assertThatThrownBy(() -> inspector.checkCanBeMoved(hr, newParentId))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 1 can't be moved into itself or a directory inside it");
    }

    private <T extends Node> T add(T node) {
        children.computeIfAbsent(node.parentId(), parentId -> new ArrayList<>()).add(node);
        return node;
    }
}
