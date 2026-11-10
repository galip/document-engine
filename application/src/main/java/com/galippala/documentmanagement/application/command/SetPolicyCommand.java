package com.galippala.documentmanagement.application.command;

public record SetPolicyCommand(long nodeId, int policyId) implements Command {}
