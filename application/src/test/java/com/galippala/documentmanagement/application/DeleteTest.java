package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.ApproveCommand;
import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.DeleteCommand;
import com.galippala.documentmanagement.application.command.GetContentCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.application.command.SetContentCommand;
import com.galippala.documentmanagement.domain.policy.BusinessHours;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.TimeBasedActionPolicy;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.testsupport.FakeNodeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DeleteTest {

    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final CommandBus bus = new CommandBus(
            new FakeNodeRepository(),
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(
                    new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock),
                    new UndeletablePolicy())));

    @Test
    @DisplayName("[CMD-DELETE-2] deleting a document returns its content")
    void deletesADocumentAndReturnsItsContent() {
        createTree(List.of());
        bus.dispatch(new SetContentCommand(132, "some content to save"));

        CommandResult result = bus.dispatch(new DeleteCommand(132));

        assertThat(result).isEqualTo(new CommandResult.Content("some content to save"));
        assertThat(bus.dispatch(new GetContentCommand(132)))
                .isEqualTo(new CommandResult.Failure("Node 132 doesn't exist"));
    }

    @Test
    @DisplayName("[CMD-DELETE-2] deleting a directory returns empty content")
    void deletingADirectoryReturnsEmptyContent() {
        createTree(List.of());

        CommandResult result = bus.dispatch(new DeleteCommand(1));

        assertThat(result).isEqualTo(new CommandResult.Content(""));
    }

    @Test
    @DisplayName("[CMD-DELETE-1] deleting a directory deletes everything inside it")
    void deletingADirectoryDeletesEverythingInsideIt() {
        createTree(List.of());

        bus.dispatch(new DeleteCommand(1));

        assertThat(bus.dispatch(new ListCommand("/"))).isEqualTo(new CommandResult.Children(List.of()));
        assertThat(bus.dispatch(new GetContentCommand(132)))
                .isEqualTo(new CommandResult.Failure("Node 132 doesn't exist"));
    }

    @Test
    void aDocumentWithPolicy222CanNotBeDeleted() {
        createTree(List.of(222));

        CommandResult result = bus.dispatch(new DeleteCommand(132));

        assertThat(result).isEqualTo(new CommandResult.Failure("Document 132 has policy 222 and can't be deleted"));
    }

    @Test
    @DisplayName("[LC-5] a directory with a REVIEW document inside can't be deleted, and nothing is deleted")
    void aDirectoryWithAReviewDocumentCanNotBeDeleted() {
        createTree(List.of());
        bus.dispatch(new ApproveCommand(132));

        CommandResult result = bus.dispatch(new DeleteCommand(1));

        assertThat(result).isEqualTo(new CommandResult.Failure("Document 132 is in REVIEW and can't be deleted"));
        assertThat(bus.dispatch(new ListCommand("/HR/education"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(132, "notes", NodeType.FILE, List.of()))));
    }

    @Test
    @DisplayName("[POL-222-2] a directory with a 222 node inside can't be deleted")
    void aDirectoryWithAnUndeletableNodeInsideCanNotBeDeleted() {
        createTree(List.of(222));

        CommandResult result = bus.dispatch(new DeleteCommand(1));

        assertThat(result).isEqualTo(new CommandResult.Failure("Document 132 has policy 222 and can't be deleted"));
    }

    @Test
    @DisplayName("[POL-111-3] outside business hours, a directory with a 111 document inside can't be deleted")
    void aDirectoryWithATimeBasedDocumentCanNotBeDeletedOutsideBusinessHours() {
        createTree(List.of(111));

        CommandResult result = bus.dispatch(new DeleteCommand(1));

        assertThat(result).isEqualTo(new CommandResult.Failure(
                "Document 132 has policy 111 and can only be listed outside business hours"));
    }

    private void createTree(List<Integer> documentPolicies) {
        bus.dispatch(new CreateNodeCommand("/", 1, "HR", NodeType.DIRECTORY, List.of()));
        bus.dispatch(new CreateNodeCommand("/HR", 2, "education", NodeType.DIRECTORY, List.of()));
        bus.dispatch(new CreateNodeCommand("/HR/education", 132, "notes", NodeType.FILE, documentPolicies));
    }
}
