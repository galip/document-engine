package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.SetContentCommand;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.DocumentContent;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.OperationGuard;
import com.galippala.documentmanagement.domain.policy.Operation;

final class SetContentHandler {

    private final NodeRepository repository;
    private final NodeLookup lookup;
    private final OperationGuard guard;

    SetContentHandler(NodeRepository repository, NodeLookup lookup, OperationGuard guard) {
        this.repository = repository;
        this.lookup = lookup;
        this.guard = guard;
    }

    CommandResult handle(SetContentCommand command) {
        Document document = lookup.document(command.documentId());
        guard.check(document, Operation.SET_CONTENT);
        document.setContent(new DocumentContent(command.content()));
        repository.save(document);
        return new CommandResult.Message("Content of document " + command.documentId() + " updated");
    }
}
