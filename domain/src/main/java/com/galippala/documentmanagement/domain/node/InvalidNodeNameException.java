package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.DomainException;

import java.io.Serial;

public final class InvalidNodeNameException extends DomainException {

    @Serial
    private static final long serialVersionUID = 1L;

    InvalidNodeNameException(String message) {
        super(message);
    }
}
