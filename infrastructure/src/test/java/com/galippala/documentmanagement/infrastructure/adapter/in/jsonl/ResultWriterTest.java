package com.galippala.documentmanagement.infrastructure.adapter.in.jsonl;

import com.galippala.documentmanagement.application.CommandResult;
import com.galippala.documentmanagement.application.command.NodeType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResultWriterTest {

    private final ResultWriter writer = new ResultWriter();

    @Test
    void writesAMessage() {
        String line = writer.write(new CommandResult.Message("Directory HR created"));

        assertThat(line).isEqualTo("{\"result\":true,\"message\":\"Directory HR created\"}");
    }

    @Test
    @DisplayName("[IO-3] a failure has a result false and its message as a string")
    void writesAFailure() {
        String line = writer.write(new CommandResult.Failure("Documents can't be created directly under root"));

        assertThat(line).isEqualTo("{\"result\":false,\"message\":\"Documents can't be created directly under root\"}");
    }

    @Test
    void writesChildren() {
        CommandResult result = new CommandResult.Children(List.of(
                new CommandResult.Child(2, "education", NodeType.DIRECTORY, List.of()),
                new CommandResult.Child(133, "notes", NodeType.FILE, List.of(333))));

        String line = writer.write(result);

        assertThat(line)
                .isEqualTo("{\"result\":true,\"message\":{\"children\":["
                        + "{\"id\":2,\"name\":\"education\",\"type\":\"DIRECTORY\",\"policies\":[]},"
                        + "{\"id\":133,\"name\":\"notes\",\"type\":\"FILE\",\"policies\":[333]}]}}");
    }

    @Test
    void writesContent() {
        String line = writer.write(new CommandResult.Content("some content to save"));

        assertThat(line).isEqualTo("{\"result\":true,\"message\":{\"content\":\"some content to save\"}}");
    }
}
