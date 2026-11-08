package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.DomainException;

import java.io.Serial;

public final class OperationNotAllowedException extends DomainException {

    @Serial
    private static final long serialVersionUID = 1L;

    OperationNotAllowedException(String message) {
        super(message);
    }
}
