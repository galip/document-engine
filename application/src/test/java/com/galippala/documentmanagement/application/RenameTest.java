package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.ApproveCommand;
import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.application.command.RenameCommand;
import com.galippala.documentmanagement.domain.policy.BusinessHours;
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

class RenameTest {

    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final CommandBus bus = new CommandBus(
            new FakeNodeRepository(),
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock))));

    @Test
    @DisplayName("[CMD-RENAME-1] a document can be renamed")
    void renamesADocument() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));

        CommandResult result = bus.dispatch(new RenameCommand(132, "summary"));

        assertThat(result).isEqualTo(new CommandResult.Message("Document 132 renamed to summary"));
        assertThat(bus.dispatch(new ListCommand("/HR"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(132, "summary", NodeType.FILE, List.of()))));
    }

    @Test
    @DisplayName("[CMD-RENAME-1] a directory can be renamed")
    void renamesADirectory() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new RenameCommand(1, "IT"));

        assertThat(result).isEqualTo(new CommandResult.Message("Directory 1 renamed to IT"));
    }

    @Test
    @DisplayName("[NAME-1] a node can't be renamed to the name of a sibling")
    void aNodeCanNotBeRenamedToTheNameOfASibling() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));
        bus.dispatch(document("/HR", 133, "summary", List.of()));

        CommandResult result = bus.dispatch(new RenameCommand(132, "summary"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Directory 1 already has a node named \"summary\""));
    }

    @Test
    void aReviewDocumentCanNotBeRenamed() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));
        bus.dispatch(new ApproveCommand(132));

        CommandResult result = bus.dispatch(new RenameCommand(132, "summary"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Document 132 is in REVIEW and can't be renamed"));
    }

    @Test
    void aDirectoryNameFollowsTheDirectoryNameRules() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new RenameCommand(1, "notes.txt"));

        assertThat(result).isEqualTo(new CommandResult.Failure(
                "Directory name can only contain letters A-Z, a-z and digits 0-9: \"notes.txt\""));
    }

    @Test
    @DisplayName("[POL-111-1] outside business hours, a 111 document can't be renamed")
    void aTimeBasedDocumentCanNotBeRenamedOutsideBusinessHours() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of(111)));

        CommandResult result = bus.dispatch(new RenameCommand(132, "summary"));

        assertThat(result).isEqualTo(new CommandResult.Failure(
                "Document 132 has policy 111 and can only be listed outside business hours"));
    }

    private static CreateNodeCommand directory(String path, long id, String name) {
        return new CreateNodeCommand(path, id, name, NodeType.DIRECTORY, List.of());
    }

    private static CreateNodeCommand document(String path, long id, String name, List<Integer> policies) {
        return new CreateNodeCommand(path, id, name, NodeType.FILE, policies);
    }
}
