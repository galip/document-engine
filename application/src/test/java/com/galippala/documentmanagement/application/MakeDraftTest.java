package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.ApproveCommand;
import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.MakeDraftCommand;
import com.galippala.documentmanagement.application.command.NodeType;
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

class MakeDraftTest {

    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final CommandBus bus = new CommandBus(
            new FakeNodeRepository(),
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(
                    new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock),
                    new UndeletablePolicy())));

    @Test
    void makeDraftMovesAPublishedDocumentBackToDraft() {
        createPublishedDocument(List.of());

        CommandResult result = bus.dispatch(new MakeDraftCommand(132));

        assertThat(result).isEqualTo(new CommandResult.Message("Document 132 is now in DRAFT"));
    }

    @Test
    @DisplayName("[LC-2] make-draft removes the policies of the document")
    void makeDraftRemovesThePolicies() {
        createPublishedDocument(List.of(222));

        bus.dispatch(new MakeDraftCommand(132));

        assertThat(bus.dispatch(new ListCommand("/HR"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(132, "notes", NodeType.FILE, List.of()))));
    }

    @Test
    @DisplayName("[LC-1] a DRAFT document can't be made draft")
    void aDraftDocumentCanNotBeMadeDraft() {
        createDocument(List.of());

        CommandResult result = bus.dispatch(new MakeDraftCommand(132));

        assertThat(result).isEqualTo(new CommandResult.Failure("Document 132 is in DRAFT and can't be made draft"));
    }

    @Test
    @DisplayName("[LC-4] a directory can't be made draft")
    void aDirectoryCanNotBeMadeDraft() {
        bus.dispatch(new CreateNodeCommand("/", 1, "HR", NodeType.DIRECTORY, List.of()));

        CommandResult result = bus.dispatch(new MakeDraftCommand(1));

        assertThat(result).isEqualTo(new CommandResult.Failure("Directory 1 is not a document"));
    }

    @Test
    @DisplayName("[POL-111-1] outside business hours, a 111 document can't be made draft")
    void aTimeBasedDocumentCanNotBeMadeDraftOutsideBusinessHours() {
        createDocument(List.of(111));

        CommandResult result = bus.dispatch(new MakeDraftCommand(132));

        assertThat(result).isEqualTo(new CommandResult.Failure(
                "Document 132 has policy 111 and can only be listed outside business hours"));
    }

    private void createDocument(List<Integer> policies) {
        bus.dispatch(new CreateNodeCommand("/", 1, "HR", NodeType.DIRECTORY, List.of()));
        bus.dispatch(new CreateNodeCommand("/HR", 132, "notes", NodeType.FILE, policies));
    }

    private void createPublishedDocument(List<Integer> policies) {
        createDocument(policies);
        bus.dispatch(new ApproveCommand(132));
        bus.dispatch(new ApproveCommand(132));
    }
}
