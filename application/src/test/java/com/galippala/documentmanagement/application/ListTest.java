package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.domain.policy.CopyPolicy;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.testsupport.FakeNodeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ListTest {

    private final CommandBus bus = new CommandBus(
            new FakeNodeRepository(),
            new PassThroughUnitOfWork(),
            new PolicyCatalog(List.of(new UndeletablePolicy(), new CopyPolicy())));

    @Test
    @DisplayName("[CMD-LIST-2] children are listed in the order they were added")
    void listsTheChildrenOfADirectory() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(directory("/HR", 2, "education"));
        bus.dispatch(new CreateNodeCommand("/HR", 132, "notes", NodeType.FILE, List.of(333)));

        CommandResult result = bus.dispatch(new ListCommand("/HR"));

        assertThat(result).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(2, "education", NodeType.DIRECTORY, List.of()),
                new CommandResult.Child(132, "notes", NodeType.FILE, List.of(333)))));
    }

    @Test
    void listsTheChildrenOfRoot() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new ListCommand("/"));

        assertThat(result).isEqualTo(new CommandResult.Children(List.of(
                new CommandResult.Child(1, "HR", NodeType.DIRECTORY, List.of()))));
    }

    @Test
    void anEmptyDirectoryHasNoChildren() {
        bus.dispatch(directory("/", 1, "HR"));

        CommandResult result = bus.dispatch(new ListCommand("/HR"));

        assertThat(result).isEqualTo(new CommandResult.Children(List.of()));
    }

    @Test
    @DisplayName("[CMD-LIST-1] the path must be a directory")
    void aDocumentCanNotBeListed() {
        bus.dispatch(directory("/", 1, "HR"));
        bus.dispatch(new CreateNodeCommand("/HR", 132, "notes", NodeType.FILE, List.of()));

        CommandResult result = bus.dispatch(new ListCommand("/HR/notes"));

        assertThat(result).isEqualTo(new CommandResult.Failure("Path \"/HR/notes\" is not a directory"));
    }

    private static CreateNodeCommand directory(String path, long id, String name) {
        return new CreateNodeCommand(path, id, name, NodeType.DIRECTORY, List.of());
    }
}
