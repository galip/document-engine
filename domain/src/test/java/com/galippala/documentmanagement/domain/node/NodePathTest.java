package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NodePathTest {

    @Test
    void slashIsTheRootPath() {
        assertThat(NodePath.parse("/").isRoot()).isTrue();
    }

    @Test
    void parsesAPathWithOneDirectory() {
        assertThat(NodePath.parse("/HR").segments()).containsExactly(new DirectoryName("HR"));
    }

    @Test
    void parsesAPathWithSeveralDirectories() {
        assertThat(NodePath.parse("/HR/education").segments())
                .containsExactly(new DirectoryName("HR"), new DirectoryName("education"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/HR", "/HR/education"})
    void isWrittenTheSameWayItWasParsed(String value) {
        assertThat(NodePath.parse(value)).hasToString(value);
    }

    @Test
    @DisplayName("[PATH-1] \"/HR/\" and \"/HR\" are the same path")
    void ignoresATrailingSlash() {
        assertThat(NodePath.parse("/HR/")).isEqualTo(NodePath.parse("/HR"));
    }

    @ParameterizedTest
    @DisplayName("[PATH-1] a path must start with \"/\"")
    @ValueSource(strings = {"", "HR", "HR/education"})
    void rejectsAPathThatDoesNotStartWithASlash(String value) {
        assertThatThrownBy(() -> NodePath.parse(value))
                .isInstanceOf(InvalidNodePathException.class)
                .hasMessage("Path must start with \"/\": \"" + value + "\"");
    }

    @ParameterizedTest
    @DisplayName("[PATH-1] a path can't contain empty parts")
    @ValueSource(strings = {"//", "/HR//education", "/HR//"})
    void rejectsEmptyParts(String value) {
        assertThatThrownBy(() -> NodePath.parse(value))
                .isInstanceOf(InvalidNodePathException.class)
                .hasMessage("Path can't contain empty parts: \"" + value + "\"");
    }

    @ParameterizedTest
    @DisplayName("[PATH-1] \".\" and \"..\" parts are rejected")
    @CsvSource({"/HR/.., ..", "/./HR, ."})
    void rejectsDotParts(String value, String part) {
        assertThatThrownBy(() -> NodePath.parse(value))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Directory name can only contain letters A-Z, a-z and digits 0-9: \"" + part + "\"");
    }

    @Test
    @DisplayName("[PATH-2] \"/HR\" and \"/hr\" are different paths")
    void pathsThatDifferOnlyInLetterCaseAreNotEqual() {
        assertThat(NodePath.parse("/HR")).isNotEqualTo(NodePath.parse("/hr"));
    }

    @Test
    void doesNotChangeWhenTheGivenListChanges() {
        List<DirectoryName> segments = new ArrayList<>(List.of(new DirectoryName("HR")));
        NodePath path = new NodePath(segments);

        segments.add(new DirectoryName("education"));

        assertThat(path).hasToString("/HR");
    }

    @Test
    void segmentsCanNotBeChanged() {
        NodePath path = new NodePath(new ArrayList<>(List.of(new DirectoryName("HR"))));
        List<DirectoryName> segments = path.segments();
        DirectoryName education = new DirectoryName("education");

        assertThatThrownBy(() -> segments.add(education))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rejectsANullValue() {
        assertThatThrownBy(() -> NodePath.parse(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("value");
    }
}
