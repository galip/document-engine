package com.galippala.documentmanagement.application;

import java.io.Serial;

/**
 * A command can't be done for a reason that is not a rule of a single node, for example an id that is already in use.
 */
public final class UseCaseException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    UseCaseException(String message) {
        super(message);
    }
}
