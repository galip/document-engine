package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.DomainException;

import java.io.Serial;

public final class InvalidNodeIdException extends DomainException {

    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidNodeIdException(long value) {
        super("Id can't be negative: " + value);
    }
}
