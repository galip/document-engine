package com.galippala.documentmanagement.domain.policy;

import com.galippala.documentmanagement.domain.shared.DomainException;

import java.io.Serial;

public final class UnknownPolicyException extends DomainException {

    @Serial
    private static final long serialVersionUID = 1L;

    UnknownPolicyException(String message) {
        super(message);
    }
}
