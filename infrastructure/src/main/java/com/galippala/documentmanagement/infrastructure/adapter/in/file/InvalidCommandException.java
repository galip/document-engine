package com.galippala.documentmanagement.infrastructure.adapter.in.file;

import java.io.Serial;

final class InvalidCommandException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    InvalidCommandException(String message) {
        super(message);
    }
}
