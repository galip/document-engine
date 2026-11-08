package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.ValueObject;

import java.util.Objects;
import java.util.regex.Pattern;

public record DocumentName(String value) implements ValueObject {

    private static final int MAX_LENGTH = 23;
    private static final Pattern ALLOWED_CHARACTERS = Pattern.compile("[A-Za-z0-9 .]+");

    public DocumentName {
        Objects.requireNonNull(value, "value");
        if (value.isEmpty()) {
            throw new InvalidNodeNameException("Document name can't be empty");
        }
        if (!ALLOWED_CHARACTERS.matcher(value).matches()) {
            throw new InvalidNodeNameException(
                    "Document name can only contain letters A-Z, a-z, digits 0-9, spaces and dots: \"" + value + "\"");
        }
        if (value.startsWith(" ") || value.endsWith(" ")) {
            throw new InvalidNodeNameException("Document name can't start or end with a space: \"" + value + "\"");
        }
        if (value.equals(".") || value.equals("..")) {
            throw new InvalidNodeNameException("Document name can't be \".\" or \"..\": \"" + value + "\"");
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidNodeNameException(
                    "Document name can't be longer than " + MAX_LENGTH + " characters: \"" + value + "\"");
        }
    }
}
