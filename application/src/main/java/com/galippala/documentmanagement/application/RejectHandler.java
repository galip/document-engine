package com.galippala.documentmanagement.application;

import com.galippala.documentmanagement.application.command.RejectCommand;
import com.galippala.documentmanagement.domain.node.Document;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.OperationGuard;
import com.galippala.documentmanagement.domain.policy.Operation;

final class RejectHandler {

    private final NodeRepository repository;
    private final NodeLookup lookup;
    private final OperationGuard guard;

    RejectHandler(NodeRepository repository, NodeLookup lookup, OperationGuard guard) {
        this.repository = repository;
        this.lookup = lookup;
        this.guard = guard;
    }

    CommandResult handle(RejectCommand command) {
        Document document = lookup.document(command.documentId());
        guard.check(document, Operation.REJECT);
        document.reject();
        repository.save(document);
        return new CommandResult.Message("Document " + command.documentId() + " is now in " + document.status());
    }
}
