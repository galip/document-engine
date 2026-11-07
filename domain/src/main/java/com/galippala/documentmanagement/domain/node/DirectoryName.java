package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.ValueObject;

import java.util.Objects;
import java.util.regex.Pattern;

public record DirectoryName(String value) implements ValueObject {

    private static final int MAX_LENGTH = 20;
    private static final Pattern ALLOWED_CHARACTERS = Pattern.compile("[A-Za-z0-9]+");

    public DirectoryName {
        Objects.requireNonNull(value, "value");
        if (value.isEmpty()) {
            throw new InvalidNodeNameException("Directory name can't be empty");
        }
        if (!ALLOWED_CHARACTERS.matcher(value).matches()) {
            throw new InvalidNodeNameException(
                    "Directory name can only contain letters A-Z, a-z and digits 0-9: \"" + value + "\"");
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidNodeNameException(
                    "Directory name can't be longer than " + MAX_LENGTH + " characters: \"" + value + "\"");
        }
    }
}
