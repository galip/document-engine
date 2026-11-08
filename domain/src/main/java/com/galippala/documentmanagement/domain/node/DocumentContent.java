package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.ValueObject;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public record DocumentContent(String value) implements ValueObject {

    private static final int MAX_BYTES = 2 * 1024 * 1024;

    public DocumentContent {
        Objects.requireNonNull(value, "value");
        int bytes = value.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > MAX_BYTES) {
            throw new InvalidDocumentContentException(
                    "Document content can't be larger than " + MAX_BYTES + " bytes: it has " + bytes + " bytes");
        }
    }

    @Override
    public String toString() {
        return "DocumentContent[" + value.getBytes(StandardCharsets.UTF_8).length + " bytes]";
    }
}
