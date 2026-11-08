package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentContentTest {

    @Test
    void holdsTheGivenContent() {
        DocumentContent content = new DocumentContent("some content to save");

        assertThat(content.value()).isEqualTo("some content to save");
    }

    @Test
    @DisplayName("[SIZE-2] empty content is allowed")
    void acceptsEmptyContent() {
        assertThat(new DocumentContent("").value()).isEmpty();
    }

    @Test
    @DisplayName("[SIZE-1] content of exactly 2,097,152 bytes is allowed")
    void acceptsContentOfExactlyTheMaximumSize() {
        String value = "a".repeat(2 * 1024 * 1024);

        assertThatCode(() -> new DocumentContent(value)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[SIZE-1] content larger than 2,097,152 bytes is rejected")
    void rejectsContentLargerThanTheMaximumSize() {
        String value = "a".repeat(2 * 1024 * 1024 + 1);

        assertThatThrownBy(() -> new DocumentContent(value))
                .isInstanceOf(InvalidDocumentContentException.class)
                .hasMessage("Document content can't be larger than 2097152 bytes: it has 2097153 bytes");
    }

    @Test
    @DisplayName("[SIZE-1] the size is counted in UTF-8 bytes, not in characters")
    void countsTheSizeInUtf8Bytes() {
        String twoByteCharacters = "ç".repeat(1024 * 1024);

        assertThatCode(() -> new DocumentContent(twoByteCharacters)).doesNotThrowAnyException();
        assertThatThrownBy(() -> new DocumentContent(twoByteCharacters + "a"))
                .isInstanceOf(InvalidDocumentContentException.class)
                .hasMessage("Document content can't be larger than 2097152 bytes: it has 2097153 bytes");
    }

    @Test
    void contentsWithTheSameValueAreEqual() {
        assertThat(new DocumentContent("some content"))
                .isEqualTo(new DocumentContent("some content"))
                .hasSameHashCodeAs(new DocumentContent("some content"));
    }

    @Test
    void toStringShowsTheSizeInsteadOfContent() {
        assertThat(new DocumentContent("some content to save")).hasToString("DocumentContent[20 bytes]");
    }

    @Test
    @DisplayName("[SIZE-2] null content is rejected")
    void rejectsANullValue() {
        assertThatThrownBy(() -> new DocumentContent(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("value");
    }
}
