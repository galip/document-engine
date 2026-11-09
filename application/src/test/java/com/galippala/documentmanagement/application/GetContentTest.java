package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.GetContentCommand;
import com.galippala.documentmanagement.application.command.NodeType;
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

class GetContentTest {

    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final CommandBus bus = new CommandBus(
            new FakeNodeRepository(),
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock))));

    @Test
    @DisplayName("[SIZE-2] a new document starts with empty content")
    void aNewDocumentHasEmptyContent() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));

        CommandResult result = bus.dispatch(new GetContentCommand(132));

        assertThat(result).isEqualTo(new CommandResult.Content(""));
    }

    @Test
    void aMissingDocumentHasNoContent() {
        CommandResult result = bus.dispatch(new GetContentCommand(132));

        assertThat(result).isEqualTo(new CommandResult.Failure("Node 132 doesn't exist"));
    }

    @Test
    @DisplayName("[LC-4] a directory has no content")
    void aDirectoryHasNoContent() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new GetContentCommand(1));

        assertThat(result).isEqualTo(new CommandResult.Failure("Directory 1 is not a document"));
    }

    @Test
    @DisplayName("[POL-111-1] outside business hours, the content of a 111 document can't be read")
    void theContentOfATimeBasedDocumentCanNotBeReadOutsideBusinessHours() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of(111)));

        CommandResult result = bus.dispatch(new GetContentCommand(132));

        assertThat(result)
                .isEqualTo(new CommandResult.Failure(
                        "Document 132 has policy 111 and can only be listed outside business hours"));
    }

    private static CreateNodeCommand directory(String path, long id, String name) {
        return new CreateNodeCommand(path, id, name, NodeType.DIRECTORY, List.of());
    }

    private static CreateNodeCommand document(String path, long id, String name, List<Integer> policies) {
        return new CreateNodeCommand(path, id, name, NodeType.FILE, policies);
    }
}
