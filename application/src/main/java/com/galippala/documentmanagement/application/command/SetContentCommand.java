package com.galippala.documentmanagement.application.command;

public record SetContentCommand(long documentId, String content) implements Command {}
