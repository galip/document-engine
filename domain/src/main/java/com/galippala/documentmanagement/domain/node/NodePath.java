package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.ValueObject;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public record NodePath(List<DirectoryName> segments) implements ValueObject {

    public NodePath {
        segments = List.copyOf(segments);
    }

    public static NodePath parse(String value) {
        requireAbsolute(value);
        if (value.equals("/")) {
            return new NodePath(List.of());
        }
        String withoutTrailingSlash = value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
        String[] parts = withoutTrailingSlash.substring(1).split("/", -1);
        if (Arrays.asList(parts).contains("")) {
            throw new InvalidNodePathException("Path can't contain empty parts: \"" + value + "\"");
        }
        List<DirectoryName> segments = Arrays.stream(parts)
                .map(DirectoryName::new)
                .toList();
        return new NodePath(segments);
    }

    static void requireAbsolute(String value) {
        Objects.requireNonNull(value, "value");
        if (!value.startsWith("/")) {
            throw new InvalidNodePathException("Path must start with \"/\": \"" + value + "\"");
        }
    }

    public boolean isRoot() {
        return segments.isEmpty();
    }

    @Override
    public String toString() {
        return "/" + segments.stream().map(DirectoryName::value).collect(Collectors.joining("/"));
    }
}
