package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.DocumentStatus;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.policy.CopyPolicy;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.PolicyId;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.testsupport.FakeNodeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CreateNodeTest {

    private final FakeNodeRepository repository = new FakeNodeRepository();
    private final CommandBus bus = new CommandBus(
            repository,
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(new UndeletablePolicy(), new CopyPolicy())));

    @Test
    void createsADirectoryUnderRoot() {
        CommandResult result = bus.dispatch(directory("/", 1, "HR"));

        assertThat(result).isEqualTo(new CommandResult.Message("Directory HR created"));
        Node node = repository.findById(new NodeId(1)).orElseThrow();
        assertThat(node.parentId()).isEqualTo(NodeId.ROOT);
        assertThat(node.name().value()).isEqualTo("HR");
    }

    @Test
    void createsADraftDocumentInADirectory() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(document("/HR", 132, "notes"));

        assertThat(result).isEqualTo(new CommandResult.Message("Document notes created"));
        Document document = (Document) repository.findById(new NodeId(132)).orElseThrow();
        assertThat(document.parentId()).isEqualTo(new NodeId(1));
        assertThat(document.status()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    void setsThePoliciesOfTheNewNode() {
        bus.dispatch(directory("/", 1, "HR"));

        bus.dispatch(new CreateNodeCommand("/HR", 132, "notes", NodeType.FILE, List.of(333, 222)));

        Node node = repository.findById(new NodeId(132)).orElseThrow();
        assertThat(node.policies()).containsExactly(new PolicyId(333), new PolicyId(222));
    }

    @Test
    @DisplayName("[CMD-CREATE-1] the parent directory must exist")
    void theParentMustExist() {
        CommandResult result = bus.dispatch(document("/HR", 132, "notes"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Path \"/HR\" doesn't exist"));
    }

    @Test
    @DisplayName("[ROOT-1] a document can't be created directly under root")
    void aDocumentCanNotBeCreatedUnderRoot() {
        CommandResult result = bus.dispatch(document("/", 3, "readme"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Documents can't be created directly under root"));
        assertThat(repository.existsById(new NodeId(3))).isFalse();
    }

    @Test
    void anInvalidNameIsRejected() {
        CommandResult result = bus.dispatch(directory("/", 1, "H R"));

        assertThat(result)
                .isEqualTo(new CommandResult.Failure(
                        "Directory name can only contain letters A-Z, a-z and digits 0-9: \"H R\""));
        assertThat(repository.existsById(new NodeId(1))).isFalse();
    }

    @Test
    @DisplayName("[ID-1] an id that is already in use can't be used again")
    void anIdCanBeUsedOnlyOnce() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(directory("/", 1, "IT"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Id 1 is already in use"));
        assertThat(repository.findById(new NodeId(1)).orElseThrow().name().value())
                .isEqualTo("HR");
    }

    @Test
    @DisplayName("[ID-2] the id of root can't be used")
    void theIdOfRootCanNotBeUsed() {
        CommandResult result = bus.dispatch(directory("/", 0, "HR"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Id 0 is already in use"));
    }

    @Test
    @DisplayName("[NAME-1] a name can be used only once in a directory")
    void aNameCanBeUsedOnlyOnceInADirectory() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(directory("/", 2, "HR"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Root already has a node named \"HR\""));
        assertThat(repository.existsById(new NodeId(2))).isFalse();
    }

    @Test
    @DisplayName("[CMD-CREATE-2] a node with an invalid policy is not created")
    void aNodeWithAnInvalidPolicyIsNotCreated() {
        CommandResult result =
                bus.dispatch(new CreateNodeCommand("/", 1, "HR", NodeType.DIRECTORY, List.of(222, 333)));

        assertThat(result).isEqualTo(new CommandResult.Failure("Policy 333 can't be set on directories"));
        assertThat(repository.existsById(new NodeId(1))).isFalse();
    }

    private static CreateNodeCommand directory(String path, long id, String name) {
        return new CreateNodeCommand(path, id, name, NodeType.DIRECTORY, List.of());
    }

    private static CreateNodeCommand document(String path, long id, String name) {
        return new CreateNodeCommand(path, id, name, NodeType.FILE, List.of());
    }
}
