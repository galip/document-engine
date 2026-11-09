package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.GetContentCommand;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.OperationGuard;
import com.galippala.documentmanagement.domain.policy.Operation;

final class GetContentHandler {

    private final NodeLookup lookup;
    private final OperationGuard guard;

    GetContentHandler(NodeLookup lookup, OperationGuard guard) {
        this.lookup = lookup;
        this.guard = guard;
    }

    CommandResult handle(GetContentCommand command) {
        Document document = lookup.document(command.documentId());
        guard.check(document, Operation.GET_CONTENT);
        return new CommandResult.Content(document.content().value());
    }
}
