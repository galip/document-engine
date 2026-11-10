package com.galippala.documentmanagement.infrastructure.adapter.in.file;

import com.galippala.documentmanagement.application.CommandResult;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

final class ResultWriter {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    String write(CommandResult result) {
        ObjectNode line = jsonMapper.createObjectNode();
        switch (result) {
            case CommandResult.Message message -> {
                line.put("result", true);
                line.put("message", message.text());
            }
            case CommandResult.Failure failure -> {
                line.put("result", false);
                line.put("message", failure.message());
            }
            case CommandResult.Content content -> {
                line.put("result", true);
                line.putObject("message").put("content", content.content());
            }
            case CommandResult.Children children -> {
                line.put("result", true);
                ArrayNode array = line.putObject("message").putArray("children");
                for (CommandResult.Child child : children.children()) {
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
