package com.galippala.documentmanagement.application;

/**
 * The result of a command. The adapter that received the command turns it into its own output format.
 */
public sealed interface CommandResult {

    record Message(String text) implements CommandResult {}

    record Failure(String message) implements CommandResult {}
}
