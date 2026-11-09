package com.galippala.documentmanagement.application.command;

import java.util.List;

public record CreateNodeCommand(String path, long id, String name, NodeType type, List<Integer> policies)
        implements Command {

    public CreateNodeCommand {
        policies = List.copyOf(policies);
    }
}
