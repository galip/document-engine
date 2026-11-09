package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.GetContentCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.application.command.SetContentCommand;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.NodeId;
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

class SetContentTest {

    private final FakeNodeRepository repository = new FakeNodeRepository();
    private final Clock eveningClock = Clock.fixed(Instant.parse("2026-11-09T20:00:00Z"), ZoneOffset.UTC);
    private final CommandBus bus = new CommandBus(
            repository,
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(new TimeBasedActionPolicy(BusinessHours.STANDARD, eveningClock))));

    @Test
    void setsTheContentOfADocument() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));

        CommandResult result = bus.dispatch(new SetContentCommand(132, "some content to save"));

        assertThat(result).isEqualTo(new CommandResult.Message("Content of document 132 updated"));
        assertThat(bus.dispatch(new GetContentCommand(132)))
                .isEqualTo(new CommandResult.Content("some content to save"));
    }

    @Test
    @DisplayName("[LC-3] the content of a REVIEW document can't be changed")
    void theContentOfAReviewDocumentCanNotBeChanged() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));
        Document document = (Document) repository.findById(new NodeId(132)).orElseThrow();
        document.approve();
        repository.save(document);

        CommandResult result = bus.dispatch(new SetContentCommand(132, "changed"));

        assertThat(result)
                .isEqualTo(new CommandResult.Failure("Document 132 is in REVIEW and its content can't be changed"));
        assertThat(bus.dispatch(new GetContentCommand(132))).isEqualTo(new CommandResult.Content(""));
    }

    @Test
    @DisplayName("[SIZE-1] content larger than 2,097,152 bytes is rejected")
    void contentLargerThan2MegabytesIsRejected() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of()));

        CommandResult result = bus.dispatch(new SetContentCommand(132, "a".repeat(2_097_153)));

        assertThat(result).isEqualTo(new CommandResult.Failure(
                "Document content can't be larger than 2097152 bytes: it has 2097153 bytes"));
    }

    @Test
    @DisplayName("[LC-4] a directory has no content to set")
    void theContentOfADirectoryCanNotBeSet() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new SetContentCommand(1, "some content to save"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Directory 1 is not a document"));
    }

    @Test
    @DisplayName("[POL-111-1] outside business hours, the content of a 111 document can't be set")
    void theContentOfATimeBasedDocumentCanNotBeSetOutsideBusinessHours() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(document("/HR", 132, "notes", List.of(111)));

        CommandResult result = bus.dispatch(new SetContentCommand(132, "some content to save"));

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
