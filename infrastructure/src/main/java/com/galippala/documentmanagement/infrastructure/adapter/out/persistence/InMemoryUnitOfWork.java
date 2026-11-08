package com.galippala.documentmanagement.infrastructure.adapter.out.persistence;

import com.galippala.documentmanagement.application.UnitOfWork;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodeSnapshot;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Undoes a failed piece of work by putting back the repository's state from before the work started. The snapshots are
 * immutable, so copying the map that holds them is enough.
 */
public final class InMemoryUnitOfWork implements UnitOfWork {

    private final InMemoryNodeRepository repository;

    public InMemoryUnitOfWork(InMemoryNodeRepository repository) {
        this.repository = repository;
    }

    @Override
    public <T> T execute(Supplier<T> work) {
        Map<NodeId, NodeSnapshot> stateBefore = repository.copyOfState();
        try {
            return work.get();
        } catch (RuntimeException exception) {
            repository.restoreState(stateBefore);
            throw exception;
        }
    }
}
