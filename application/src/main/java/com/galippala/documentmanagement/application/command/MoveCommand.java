package com.galippala.documentmanagement.application.command;

public record MoveCommand(String from, String to) implements Command {}
