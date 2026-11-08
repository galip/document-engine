package com.galippala.documentmanagement.domain.node;

import java.util.Objects;
import java.util.regex.Pattern;

record NameRule(String subject, Pattern allowedCharacters, String allowedCharactersDescription, int maxLength) {

    void check(String value) {
        Objects.requireNonNull(value, "value");
        if (value.isEmpty()) {
            throw new InvalidNodeNameException(subject + " can't be empty");
        }
        if (!allowedCharacters.matcher(value).matches()) {
            throw new InvalidNodeNameException(
                    subject + " can only contain " + allowedCharactersDescription + ": \"" + value + "\"");
        }
        if (value.length() > maxLength) {
            throw new InvalidNodeNameException(
                    subject + " can't be longer than " + maxLength + " characters: \"" + value + "\"");
        }
    }
}
