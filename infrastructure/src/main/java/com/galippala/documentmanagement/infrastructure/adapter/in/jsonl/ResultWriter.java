package com.galippala.documentmanagement.infrastructure.adapter.in.jsonl;

import com.galippala.documentmanagement.application.CommandResult;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;

final class ResultWriter {

    private static final String RESULT = "result";
    private static final String MESSAGE = "message";

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    String write(CommandResult result) {
        ObjectNode line = jsonMapper.createObjectNode();
        switch (result) {
            case CommandResult.Message(String text) -> {
                line.put(RESULT, true);
                line.put(MESSAGE, text);
            }
            case CommandResult.Failure(String message) -> {
                line.put(RESULT, false);
                line.put(MESSAGE, message);
            }
            case CommandResult.Content(String content) -> {
                line.put(RESULT, true);
                line.putObject(MESSAGE).put("content", content);
            }
            case CommandResult.Children(List<CommandResult.Child> children) -> {
                line.put(RESULT, true);
                ArrayNode array = line.putObject(MESSAGE).putArray("children");
                for (CommandResult.Child child : children) {
                    ObjectNode item = array.addObject();
                    item.put("id", child.id());
                    item.put("name", child.name());
                    item.put("type", child.type().name());
                    ArrayNode policies = item.putArray("policies");
                    for (int policy : child.policies()) {
                        policies.add(policy);
                    }
                }
            }
        }
        return jsonMapper.writeValueAsString(line);
    }
}
