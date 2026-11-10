package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.ApproveCommand;
import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.application.command.SetPolicyCommand;
import com.galippala.documentmanagement.domain.policy.BusinessHours;
import com.galippala.documentmanagement.domain.policy.CopyPolicy;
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

class SetPolicyTest {

    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final CommandBus bus = new CommandBus(
            new FakeNodeRepository(),
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(
                    new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock),
                    new UndeletablePolicy(),
                    new CopyPolicy())));

    @Test
    void setsAPolicyOnADocument() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));

        CommandResult result = bus.dispatch(new SetPolicyCommand(132, 222));

        assertThat(result).isEqualTo(new CommandResult.Message("Policy 222 set on document 132"));
        assertThat(bus.dispatch(new ListCommand("/HR"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(132, "notes", NodeType.FILE, List.of(222)))));
    }

    @Test
    void setsAPolicyOnADirectory() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new SetPolicyCommand(1, 222));

        assertThat(result).isEqualTo(new CommandResult.Message("Policy 222 set on directory 1"));
    }

    @Test
    @DisplayName("[CMD-POLICY-2] setting a policy that is already set changes nothing")
    void settingAPolicyTwiceChangesNothing() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of(222)));

        CommandResult result = bus.dispatch(new SetPolicyCommand(132, 222));

        assertThat(result).isEqualTo(new CommandResult.Message("Policy 222 set on document 132"));
        assertThat(bus.dispatch(new ListCommand("/HR"))).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(132, "notes", NodeType.FILE, List.of(222)))));
    }

    @Test
    @DisplayName("[CMD-POLICY-1] an unknown policy can't be set")
    void anUnknownPolicyCanNotBeSet() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new SetPolicyCommand(1, 444));

        assertThat(result).isEqualTo(new CommandResult.Failure("Unknown policy: 444"));
    }

    @Test
    @DisplayName("[CMD-POLICY-1] a policy for documents only can't be set on a directory")
    void aPolicyForDocumentsOnlyCanNotBeSetOnADirectory() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new SetPolicyCommand(1, 333));

        assertThat(result).isEqualTo(new CommandResult.Failure("Policy 333 can't be set on directories"));
    }

    @Test
    @DisplayName("[LC-3] a policy can't be set on a REVIEW document")
    void aPolicyCanNotBeSetOnAReviewDocument() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));
        bus.dispatch(new ApproveCommand(132));

        CommandResult result = bus.dispatch(new SetPolicyCommand(132, 222));

        assertThat(result)
                .isEqualTo(new CommandResult.Failure("Document 132 is in REVIEW and policies can't be set on it"));
    }

    @Test
    @DisplayName("[POL-111-1] outside business hours, a policy can't be set on a 111 document")
    void aPolicyCanNotBeSetOnATimeBasedDocumentOutsideBusinessHours() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of(111)));

        CommandResult result = bus.dispatch(new SetPolicyCommand(132, 222));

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
