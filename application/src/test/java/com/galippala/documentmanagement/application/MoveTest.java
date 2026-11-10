package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.ApproveCommand;
import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.MoveCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.domain.policy.BusinessHours;
import com.galippala.documentmanagement.domain.policy.CopyPolicy;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.TimeBasedActionPolicy;
import com.galippala.documentmanagement.testsupport.FakeNodeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MoveTest {

    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final CommandBus bus = new CommandBus(
            new FakeNodeRepository(),
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(
                    new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock),
                    new CopyPolicy())));

    @Test
    @DisplayName("[CMD-MOVE-1] a document moves to the target directory and keeps its name")
    void movesADocumentToAnotherDirectory() {
        createTree(List.of());

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education/Education notes.txt", "/HR"));

        assertThat(result).isEqualTo(new CommandResult.Message("Document 10 moved to /HR"));
        assertThat(bus.dispatch(new ListCommand("/HR/education"))).isEqualTo(new CommandResult.Children(List.of()));
    }

    @Test
    @DisplayName("[CMD-LIST-2] a moved node goes to the end of its new parent's children")
    void aMovedNodeGoesToTheEnd() {
        createTree(List.of());
        bus.dispatch(directory("/HR", 3, "archive"));

        bus.dispatch(new MoveCommand("/HR/education/Education notes.txt", "/HR"));

        assertThat(bus.dispatch(new ListCommand("/HR"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(2, "education", NodeType.DIRECTORY, List.of()),
                new CommandResult.Child(3, "archive", NodeType.DIRECTORY, List.of()),
                new CommandResult.Child(10, "Education notes.txt", NodeType.FILE, List.of()))));
    }

    @Test
    @DisplayName("[ROOT-3] a directory moves with everything inside it, also to root")
    void movesADirectoryWithEverythingInsideIt() {
        createTree(List.of());

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education", "/"));

        assertThat(result).isEqualTo(new CommandResult.Message("Directory 2 moved to /"));
        assertThat(bus.dispatch(new ListCommand("/education"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(10, "Education notes.txt", NodeType.FILE, List.of()))));
    }

    @Test
    void aDraftDocumentCanNotBeMovedToRoot() {
        createTree(List.of());

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education/Education notes.txt", "/"));

        assertThat(result).isEqualTo(new CommandResult.Failure("A DRAFT document can't be moved to root"));
    }

    @Test
    @DisplayName("[CMD-MOVE-2] a node can't be moved to the directory it is already in")
    void aNodeCanNotBeMovedToItsOwnDirectory() {
        createTree(List.of());

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education/Education notes.txt", "/HR/education"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Document 10 is already in /HR/education"));
    }

    @Test
    @DisplayName("[CMD-MOVE-2] a directory can't be moved into a directory inside it")
    void aDirectoryCanNotBeMovedIntoItself() {
        createTree(List.of());

        CommandResult result = bus.dispatch(new MoveCommand("/HR", "/HR/education"));

        assertThat(result).isEqualTo(
                new CommandResult.Failure("Directory 1 can't be moved into itself or a directory inside it"));
    }

    @Test
    @DisplayName("[CMD-MOVE-2] the target directory must exist")
    void theTargetMustExist() {
        createTree(List.of());

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education", "/IT"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Path \"/IT\" doesn't exist"));
    }

    @Test
    @DisplayName("[CMD-MOVE-2] a node can't be moved next to a node with the same name")
    void aNodeCanNotBeMovedNextToANodeWithTheSameName() {
        createTree(List.of());
        bus.dispatch(directory("/", 4, "education"));

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education", "/"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Root already has a node named \"education\""));
    }

    @Test
    @DisplayName("[LC-5] a directory with a REVIEW document inside can't be moved")
    void aDirectoryWithAReviewDocumentCanNotBeMoved() {
        createTree(List.of());
        bus.dispatch(new ApproveCommand(10));

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education", "/"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Document 10 is in REVIEW and can't be moved"));
    }

    @Test
    @DisplayName("[POL-111-3] outside business hours, a directory with a 111 document inside can't be moved")
    void aDirectoryWithATimeBasedDocumentCanNotBeMovedOutsideBusinessHours() {
        createTree(List.of(111));

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education", "/"));

        assertThat(result).isEqualTo(new CommandResult.Failure(
                "Document 10 has policy 111 and can only be listed outside business hours"));
    }

    @Test
    @DisplayName("[ID-2] root can't be moved")
    void rootCanNotBeMoved() {
        CommandResult result = bus.dispatch(new MoveCommand("/", "/"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Path \"/\" is root, not a node"));
    }

    @Test
    @DisplayName("[POL-333-2] [POL-333-3] a 333 document is copied with a new id and the original stays")
    void aDocumentWithPolicy333IsCopied() {
        createTree(List.of(333));

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education/Education notes.txt", "/HR"));

        assertThat(result).isEqualTo(new CommandResult.Message("Document 10 copied to /HR as document 11"));
        assertThat(bus.dispatch(new ListCommand("/HR/education"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(10, "Education notes.txt", NodeType.FILE, List.of(333)))));
        assertThat(bus.dispatch(new ListCommand("/HR"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(2, "education", NodeType.DIRECTORY, List.of()),
                new CommandResult.Child(11, "Education notes.txt", NodeType.FILE, List.of(333)))));
    }

    @Test
    @DisplayName("[POL-333-1] a copy goes through the same checks as a move")
    void aDraftCopyCanNotBeMadeAtRoot() {
        createTree(List.of(333));

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education/Education notes.txt", "/"));

        assertThat(result).isEqualTo(new CommandResult.Failure("A DRAFT document can't be moved to root"));
    }

    @Test
    @DisplayName("[POL-333-4] a 333 document moves with its directory and is not copied")
    void aDocumentWithPolicy333MovesWithItsDirectory() {
        createTree(List.of(333));

        CommandResult result = bus.dispatch(new MoveCommand("/HR/education", "/"));

        assertThat(result).isEqualTo(new CommandResult.Message("Directory 2 moved to /"));
        assertThat(bus.dispatch(new ListCommand("/education"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(10, "Education notes.txt", NodeType.FILE, List.of(333)))));
    }

    private void createTree(List<Integer> documentPolicies) {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(directory("/HR", 2, "education"));
        bus.dispatch(new CreateNodeCommand(
                "/HR/education", 10, "Education notes.txt", NodeType.FILE, documentPolicies));
    }

    private static CreateNodeCommand directory(String path, long id, String name) {
        return new CreateNodeCommand(path, id, name, NodeType.DIRECTORY, List.of());
    }
}
