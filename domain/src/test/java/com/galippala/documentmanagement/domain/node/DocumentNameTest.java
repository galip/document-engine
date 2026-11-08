package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentNameTest {

    @Test
    void canBeCreatedWithAValidName() {
        DocumentName name = new DocumentName("notes");

        assertThat(name.value()).isEqualTo("notes");
    }

    @Test
    void acceptsLettersDigitsSpacesAndDots() {
        DocumentName name = new DocumentName("Education notes 2.txt");

        assertThat(name.value()).isEqualTo("Education notes 2.txt");
    }

    @Test
    void namesWithTheSameValueAreEqual() {
        assertThat(new DocumentName("notes.txt"))
                .isEqualTo(new DocumentName("notes.txt"))
                .hasSameHashCodeAs(new DocumentName("notes.txt"));
    }

    @Test
    @DisplayName("[PATH-2] \"notes.txt\" and \"Notes.txt\" are different names")
    void namesThatDifferOnlyInLetterCaseAreNotEqual() {
        assertThat(new DocumentName("notes.txt")).isNotEqualTo(new DocumentName("Notes.txt"));
    }

    @Test
    @DisplayName("[NAME-3] an empty name is rejected")
    void rejectsAnEmptyName() {
        assertThatThrownBy(() -> new DocumentName(""))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Document name can't be empty");
    }

    @Test
    @DisplayName("[NAME-3] a name with a single character is accepted")
    void acceptsASingleCharacterName() {
        assertThat(new DocumentName("a").value()).isEqualTo("a");
    }

    @Test
    void acceptsANameWith23Characters() {
        String name = "a".repeat(19) + ".txt";

        assertThat(new DocumentName(name).value()).isEqualTo(name);
    }

    @Test
    void rejectsANameWith24Characters() {
        String name = "a".repeat(20) + ".txt";

        assertThatThrownBy(() -> new DocumentName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Document name can't be longer than 23 characters: \"" + name + "\"");
    }

    @ParameterizedTest
    @ValueSource(strings = {"a_b", "a-b", "a/b", "a\\b", "a:b", "a*b"})
    void rejectsCharactersOtherThanLettersDigitsSpacesAndDots(String name) {
        assertThatThrownBy(() -> new DocumentName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Document name can only contain letters A-Z, a-z, digits 0-9, spaces and dots: \""
                        + name + "\"");
    }

    @ParameterizedTest
    @DisplayName("[NAME-3] letters outside ASCII are rejected")
    @ValueSource(strings = {"ç", "ş", "ı", "İ", "é", "Çalışan.txt"})
    void rejectsNonAsciiLetters(String name) {
        assertThatThrownBy(() -> new DocumentName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Document name can only contain letters A-Z, a-z, digits 0-9, spaces and dots: \""
                        + name + "\"");
    }

    @ParameterizedTest
    @DisplayName("[NAME-3] a name can't start or end with a space")
    @ValueSource(strings = {" notes", "notes ", " "})
    void rejectsLeadingAndTrailingSpaces(String name) {
        assertThatThrownBy(() -> new DocumentName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Document name can't start or end with a space: \"" + name + "\"");
    }

    @ParameterizedTest
    @DisplayName("[NAME-3] \".\" and \"..\" are rejected")
    @ValueSource(strings = {".", ".."})
    void rejectsDotAndDoubleDot(String name) {
        assertThatThrownBy(() -> new DocumentName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Document name can't be \".\" or \"..\": \"" + name + "\"");
    }

    @ParameterizedTest
    @DisplayName("[NAME-3] other names with dots are accepted")
    @ValueSource(strings = {".env", "notes.", "a..b", "..."})
    void acceptsOtherNamesWithDots(String name) {
        assertThat(new DocumentName(name).value()).isEqualTo(name);
    }

    @Test
    void rejectsANullValue() {
        assertThatThrownBy(() -> new DocumentName(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("value");
    }
}
