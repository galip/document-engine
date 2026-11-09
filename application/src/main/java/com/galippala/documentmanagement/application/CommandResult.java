package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.NodeType;

import java.util.List;

/**
 * The result of a command. The adapter that received the command turns it into its own output format.
 */
public sealed interface CommandResult {

    record Message(String text) implements CommandResult {}

    record Failure(String message) implements CommandResult {}

    record Content(String content) implements CommandResult {}

    record Children(List<Child> children) implements CommandResult {

        public Children {
            children = List.copyOf(children);
        }
    }

    /**
     * One line of a {@link Children} result.
     */
    record Child(long id, String name, NodeType type, List<Integer> policies) {

        public Child {
            policies = List.copyOf(policies);
        }
    }
}
