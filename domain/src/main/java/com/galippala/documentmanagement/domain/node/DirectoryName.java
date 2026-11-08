package com.galippala.documentmanagement.domain.node;

import java.util.regex.Pattern;

public record DirectoryName(String value) implements NodeName {

    private static final int MAX_LENGTH = 20;
    private static final Pattern ALLOWED_CHARACTERS = Pattern.compile("[A-Za-z0-9]+");
    private static final NameRule RULE =
            new NameRule("Directory name", ALLOWED_CHARACTERS, "letters A-Z, a-z and digits 0-9", MAX_LENGTH);

    public DirectoryName {
        RULE.check(value);
    }
}
