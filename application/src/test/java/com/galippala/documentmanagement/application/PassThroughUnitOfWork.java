package com.galippala.documentmanagement.application;

import java.util.function.Supplier;

/**
 * Runs the work without undoing anything. Undoing is tested with the real unit of work in the infrastructure module.
 */
final class PassThroughUnitOfWork implements UnitOfWork {

    @Override
    public <T> T execute(Supplier<T> work) {
        return work.get();
    }
}
