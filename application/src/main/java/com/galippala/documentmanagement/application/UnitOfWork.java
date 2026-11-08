package com.galippala.documentmanagement.application;

import java.util.function.Supplier;

/**
 * Runs a piece of work as a whole. If the work throws an exception, every change it made to the stored nodes is undone
 * and the exception is thrown again, so a failed command leaves nothing behind.
 */
public interface UnitOfWork {

    <T> T execute(Supplier<T> work);
}
