package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.DomainException;

import java.io.Serial;

public final class NodeNotFoundException extends DomainException {

    @Serial
    private static final long serialVersionUID = 1L;

    NodeNotFoundException(String message) {
        super(message);
    }
}
