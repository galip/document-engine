package com.galippala.documentmanagement.infrastructure.adapter.in.file;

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
import tools.jackson.core.JacksonException;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns one line of the input file into a command. Field names without quotes and anything after the first JSON object
 * are accepted, so the example lines of the spec can be used as they are.
 */
public final class CommandReader {

    private final JsonMapper jsonMapper = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_UNQUOTED_PROPERTY_NAMES)
            .disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    public Command read(String line) {
        JsonNode root = parse(line);
        String command = string(root, "command");
        JsonNode payload = root.path("payload");
        return switch (command) {
            case "create" -> create(payload);
            case "list" -> new ListCommand(string(payload, "path"));
            case "get-content" -> new GetContentCommand(id(payload, "documentId"));
            case "set-content" -> new SetContentCommand(id(payload, "documentId"), string(payload, "content"));
            case "delete" -> new DeleteCommand(id(payload, "documentId"));
            case "set-policy" -> new SetPolicyCommand(id(payload, "documentId"), integer(payload, "policyId"));
            case "move" -> new MoveCommand(string(payload, "from"), string(payload, "to"));
            case "approve" -> new ApproveCommand(id(payload, "documentId"));
            case "reject" -> new RejectCommand(id(payload, "documentId"));
            case "make-draft" -> new MakeDraftCommand(id(payload, "documentId"));
            case "rename" -> new RenameCommand(id(payload, "documentId"), string(payload, "name"));
            default -> throw new InvalidCommandException("Unknown command: " + command);
        };
    }

    private JsonNode parse(String line) {
        JsonNode root;
        try {
            root = jsonMapper.readTree(line);
        } catch (JacksonException exception) {
            throw invalid("the line is not valid JSON");
        }
        if (!root.isObject()) {
            throw invalid("the line is not a JSON object");
        }
        return root;
    }

    private static CreateNodeCommand create(JsonNode payload) {
        JsonNode metadata = field(payload, "metadata");
        return new CreateNodeCommand(
                string(payload, "path"),
                id(metadata, "id"),
                string(metadata, "name"),
                type(metadata),
                integers(metadata, "policies"));
    }

    private static NodeType type(JsonNode metadata) {
        return switch (string(metadata, "type")) {
            case "DIRECTORY" -> NodeType.DIRECTORY;
            case "FILE" -> NodeType.FILE;
            default -> throw invalid("\"type\" must be DIRECTORY or FILE");
        };
    }

    private static JsonNode field(JsonNode node, String name) {
        JsonNode value = node.get(name);
        if (value == null || value.isNull()) {
            throw invalid("\"" + name + "\" is missing");
        }
        return value;
    }

    private static String string(JsonNode node, String name) {
        JsonNode value = field(node, name);
        try {
            return value.stringValue();
        } catch (JacksonException exception) {
            throw invalid("\"" + name + "\" must be a string");
        }
    }

    private static long id(JsonNode node, String name) {
        JsonNode value = field(node, name);
        try {
            return value.longValue();
        } catch (JacksonException exception) {
            throw invalid("\"" + name + "\" must be a whole number");
        }
    }

    private static int integer(JsonNode node, String name) {
        JsonNode value = field(node, name);
        try {
            return value.intValue();
        } catch (JacksonException exception) {
            throw invalid("\"" + name + "\" must be a whole number");
        }
    }

    private static List<Integer> integers(JsonNode node, String name) {
        List<Integer> numbers = new ArrayList<>();
        for (JsonNode element : field(node, name)) {
            numbers.add(element.intValue());
        }
        return numbers;
    }

    private static InvalidCommandException invalid(String reason) {
        return new InvalidCommandException("Invalid command: " + reason);
    }
}
