package com.galippala.documentmanagement.infrastructure.adapter.in.jsonl;

import com.galippala.documentmanagement.application.command.ApproveCommand;
import com.galippala.documentmanagement.application.command.Command;
import com.galippala.documentmanagement.application.command.CreateNodeCommand;
import com.galippala.documentmanagement.application.command.DeleteCommand;
import com.galippala.documentmanagement.application.command.GetContentCommand;
import com.galippala.documentmanagement.application.command.ListCommand;
import com.galippala.documentmanagement.application.command.MakeDraftCommand;
import com.galippala.documentmanagement.application.command.MoveCommand;
import com.galippala.documentmanagement.application.command.NodeType;
import com.galippala.documentmanagement.application.command.RejectCommand;
import com.galippala.documentmanagement.application.command.RenameCommand;
import com.galippala.documentmanagement.application.command.SetContentCommand;
import com.galippala.documentmanagement.application.command.SetPolicyCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandReaderTest {

    private final CommandReader reader = new CommandReader();

    @Test
    void readsAListCommand() {
        Command command = reader.read("{\"command\":\"list\",\"payload\":{\"path\":\"/HR\"}}");

        assertThat(command).isEqualTo(new ListCommand("/HR"));
    }

    @Test
    void readsAGetContentCommand() {
        Command command = reader.read("{\"command\":\"get-content\",\"payload\":{\"documentId\":132}}");

        assertThat(command).isEqualTo(new GetContentCommand(132));
    }

    @Test
    void readsACreateCommand() {
        String line = "{\"command\":\"create\",\"payload\":{\"path\":\"/HR\",\"metadata\":"
                + "{\"id\":132,\"name\":\"notes\",\"type\":\"FILE\",\"policies\":[333,222]}}}";

        Command command = reader.read(line);

        assertThat(command).isEqualTo(new CreateNodeCommand("/HR", 132, "notes", NodeType.FILE, List.of(333, 222)));
    }

    @Test
    @DisplayName("[SPEC-1] field names without quotes are accepted")
    void readsFieldNamesWithoutQuotes() {
        String line = "{\"command\":\"create\",\"payload\":{\"path\":\"/HR/education\", metadata: "
                + "{\"id\": 132, \"name\": \"notes\", \"type\":\"FILE\", policies:[333]}}}";

        Command command = reader.read(line);

        assertThat(command)
                .isEqualTo(new CreateNodeCommand("/HR/education", 132, "notes", NodeType.FILE, List.of(333)));
    }

    @Test
    @DisplayName("[SPEC-1] anything after the first JSON object is ignored")
    void ignoresAnythingAfterTheFirstJsonObject() {
        Command command = reader.read("{\"command\":\"get-content\",\"payload\":{\"documentId\":132}}}");

        assertThat(command).isEqualTo(new GetContentCommand(132));
    }

    @Test
    @DisplayName("[SPEC-2] a line that is not valid JSON is rejected")
    void rejectsALineThatIsNotValidJson() {
        String line = "{\"command\":\"set-content\",\"payload\":{\"documentId\":int, \"content\": \"some content to"
                + " save\"}}}";

        assertThatThrownBy(() -> reader.read(line))
                .isInstanceOf(InvalidCommandException.class)
                .hasMessage("Invalid command: the line is not valid JSON");
    }

    @Test
    void rejectsALineThatIsNotAJsonObject() {
        assertThatThrownBy(() -> reader.read("[1, 2]"))
                .isInstanceOf(InvalidCommandException.class)
                .hasMessage("Invalid command: the line is not a JSON object");
    }

    @ParameterizedTest(name = "[IO-3] the unknown command \"{0}\" is rejected")
    @ValueSource(strings = {"archive", "copy", "LIST"})
    @DisplayName("[IO-3] an unknown command is rejected")
    void rejectsAnUnknownCommand(String name) {
        String line = "{\"command\":\"" + name + "\",\"payload\":{\"documentId\":133}}";

        assertThatThrownBy(() -> reader.read(line))
                .isInstanceOf(InvalidCommandException.class)
                .hasMessage("Unknown command: " + name);
    }

    @Test
    @DisplayName("[IO-3] a missing field is rejected")
    void rejectsAMissingField() {
        assertThatThrownBy(() -> reader.read("{\"command\":\"delete\",\"payload\":{}}"))
                .isInstanceOf(InvalidCommandException.class)
                .hasMessage("Invalid command: \"documentId\" is missing");
    }

    @ParameterizedTest
    @DisplayName("[IO-3] a field with the wrong type is rejected")
    @CsvSource(
            delimiter = '|',
            value = {
                "{\"command\":\"delete\",\"payload\":{\"documentId\":\"132\"}}  | \"documentId\" must be a whole"
                        + " number",
                "{\"command\":\"list\",\"payload\":{\"path\":5}}                 | \"path\" must be a string"
            })
    void rejectsAFieldWithTheWrongType(String line, String reason) {
        assertThatThrownBy(() -> reader.read(line))
                .isInstanceOf(InvalidCommandException.class)
                .hasMessage("Invalid command: " + reason);
    }

    @Test
    void rejectsAnUnknownNodeType() {
        String line = "{\"command\":\"create\",\"payload\":{\"path\":\"/\",\"metadata\":"
                + "{\"id\":1,\"name\":\"HR\",\"type\":\"FOLDER\",\"policies\":[]}}}";

        assertThatThrownBy(() -> reader.read(line))
                .isInstanceOf(InvalidCommandException.class)
                .hasMessage("Invalid command: \"type\" must be DIRECTORY or FILE");
    }

    @ParameterizedTest
    @MethodSource("linesAndCommands")
    void readsTheOtherCommands(String line, Command expected) {
        assertThat(reader.read(line)).isEqualTo(expected);
    }

    static Stream<Arguments> linesAndCommands() {
        return Stream.of(
                Arguments.of(
                        "{\"command\":\"set-content\",\"payload\":{\"documentId\":132,\"content\":\"text\"}}",
                        new SetContentCommand(132, "text")),
                Arguments.of("{\"command\":\"delete\",\"payload\":{\"documentId\":132}}", new DeleteCommand(132)),
                Arguments.of(
                        "{\"command\":\"set-policy\",\"payload\":{\"documentId\":132,\"policyId\":222}}",
                        new SetPolicyCommand(132, 222)),
                Arguments.of(
                        "{\"command\":\"move\",\"payload\":{\"from\":\"/HR/notes\",\"to\":\"/IT\"}}",
                        new MoveCommand("/HR/notes", "/IT")),
                Arguments.of("{\"command\":\"approve\",\"payload\":{\"documentId\":132}}", new ApproveCommand(132)),
                Arguments.of("{\"command\":\"reject\",\"payload\":{\"documentId\":132}}", new RejectCommand(132)),
                Arguments.of(
                        "{\"command\":\"make-draft\",\"payload\":{\"documentId\":132}}", new MakeDraftCommand(132)),
                Arguments.of(
                        "{\"command\":\"rename\",\"payload\":{\"documentId\":132,\"name\":\"summary\"}}",
                        new RenameCommand(132, "summary")));
    }
}
