package com.galippala.documentmanagement.infrastructure.adapter.in.jsonl;

import java.io.Serial;

final class InvalidCommandException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    InvalidCommandException(String message) {
        super(message);
    }
}
