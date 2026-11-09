package com.galippala.documentmanagement.application.command;

public record GetContentCommand(long documentId) implements Command {}
