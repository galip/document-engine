package com.galippala.documentmanagement.bootstrap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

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

    @Test
    void specWalkthroughProducesExpectedOutput() throws IOException, URISyntaxException {
        Path scenario = scenarioDirectory("spec-walkthrough");
        Path outputFile = workDir.resolve("output.jsonl");

        new DocumentManagementApplication().run(scenario.resolve("input.jsonl"), outputFile);

        assertThat(outputFile).hasSameTextualContentAs(scenario.resolve("expected-output.jsonl"));
    }

    @Test
    void runsTheCommandsOfTheInputFileOneAfterAnother() throws IOException {
        Path inputFile = Files.write(
                workDir.resolve("input.jsonl"),
                List.of(
                        "{\"command\":\"create\",\"payload\":{\"path\":\"/\",\"metadata\":"
                                + "{\"id\":1,\"name\":\"HR\",\"type\":\"DIRECTORY\",\"policies\":[]}}}",
                        "{\"command\":\"list\",\"payload\":{\"path\":\"/\"}}"));
        Path outputFile = workDir.resolve("output.jsonl");

        new DocumentManagementApplication().run(inputFile, outputFile);

        assertThat(Files.readAllLines(outputFile))
                .containsExactly(
                        "{\"result\":true,\"message\":\"Directory HR created\"}",
                        "{\"result\":true,\"message\":{\"children\":["
                                + "{\"id\":1,\"name\":\"HR\",\"type\":\"DIRECTORY\",\"policies\":[]}]}}");
    }

    private Path scenarioDirectory(String name) throws URISyntaxException {
        String location = "/acceptance/" + name;
        URL resource =
                Objects.requireNonNull(getClass().getResource(location), "Acceptance scenario not found: " + location);
        return Path.of(resource.toURI());
    }
}
