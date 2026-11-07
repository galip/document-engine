package com.galippala.documentmanagement.bootstrap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationAcceptanceTest {

    @TempDir
    Path workDir;

    @Test
    @DisplayName("[IO-1] an empty input file produces an empty output file")
    void emptyInputFileProducesEmptyOutputFile() throws IOException {
        Path inputFile = Files.writeString(workDir.resolve("input.jsonl"), "");
        Path outputFile = workDir.resolve("output.jsonl");

        new DocumentManagementApplication().run(inputFile, outputFile);

        assertThat(outputFile).isEmptyFile();
    }

    @Test
    @DisplayName("[IO-1] empty and whitespace-only lines in the input file are skipped")
    void emptyAndWhitespaceOnlyLinesAreSkipped() throws IOException {
        Path inputFile = Files.writeString(workDir.resolve("input.jsonl"), "\n   \n\n");
        Path outputFile = workDir.resolve("output.jsonl");

        new DocumentManagementApplication().run(inputFile, outputFile);

        assertThat(outputFile).isEmptyFile();
    }
}
