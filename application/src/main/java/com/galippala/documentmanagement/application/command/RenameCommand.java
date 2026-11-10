package com.galippala.documentmanagement.application.command;

public record RenameCommand(long nodeId, String name) implements Command {}
