package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.ValueObject;

public record NodeId(long value) implements ValueObject {

    public static final NodeId ROOT = new NodeId(0);

    public NodeId {
        if (value < 0) {
            throw new InvalidNodeIdException(value);
        }
    }
}
