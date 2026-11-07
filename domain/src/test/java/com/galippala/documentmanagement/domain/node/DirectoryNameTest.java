package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DirectoryNameTest {

    @Test
    void canBeCreatedWithAValidName() {
        DirectoryName name = new DirectoryName("HR");

        assertThat(name.value()).isEqualTo("HR");
    }

    @Test
    void namesWithTheSameValueAreEqual() {
        assertThat(new DirectoryName("HR"))
                .isEqualTo(new DirectoryName("HR"))
                .hasSameHashCodeAs(new DirectoryName("HR"));
    }

    @Test
    @DisplayName("[PATH-2] \"HR\" and \"hr\" are different names")
    void namesThatDifferOnlyInLetterCaseAreNotEqual() {
        assertThat(new DirectoryName("HR")).isNotEqualTo(new DirectoryName("hr"));
    }

    @Test
    @DisplayName("[NAME-2] an empty name is rejected")
    void rejectsAnEmptyName() {
        assertThatThrownBy(() -> new DirectoryName(""))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Directory name can't be empty");
    }

    @Test
    @DisplayName("[NAME-2] a name with single character is accepted")
    void acceptsASingleCharacterName() {
        assertThat(new DirectoryName("A").value()).isEqualTo("A");
    }

    @Test
    void acceptsANameWith20Characters() {
        String name = "a".repeat(20);

        assertThat(new DirectoryName(name).value()).isEqualTo(name);
    }

    @Test
    void rejectsANameWith21Characters() {
        String name = "a".repeat(21);

        assertThatThrownBy(() -> new DirectoryName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Directory name can't be longer than 20 characters: \"" + name + "\"");
    }

    @Test
    void acceptsANameWithOnlyDigits() {
        assertThat(new DirectoryName("2026").value()).isEqualTo("2026");
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "a b", "a.b", "a_b", "a-b", "a/b"})
    void rejectsCharactersOtherThanLettersAndDigits(String name) {
        assertThatThrownBy(() -> new DirectoryName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Directory name can only contain letters A-Z, a-z and digits 0-9: \"" + name + "\"");
    }

    @ParameterizedTest
    @DisplayName("[NAME-2] letters outside ASCII are rejected")
    @ValueSource(strings = {"ç", "ş", "ı", "İ", "é", "Çalışan"})
    void rejectsNonAsciiLetters(String name) {
        assertThatThrownBy(() -> new DirectoryName(name))
                .isInstanceOf(InvalidNodeNameException.class)
                .hasMessage("Directory name can only contain letters A-Z, a-z and digits 0-9: \"" + name + "\"");
    }

    @Test
    void rejectsANullValue() {
        assertThatThrownBy(() -> new DirectoryName(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("value");
    }
}
