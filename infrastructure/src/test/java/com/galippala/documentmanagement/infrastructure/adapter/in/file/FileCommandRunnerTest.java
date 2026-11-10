package com.galippala.documentmanagement.infrastructure.adapter.in.file;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryNodeRepository;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryUnitOfWork;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class FileCommandRunnerTest {

    @TempDir
    Path directory;

    private final InMemoryNodeRepository repository = new InMemoryNodeRepository();
    private final FileCommandRunner runner = new FileCommandRunner(new CommandBus(
            repository, new InMemoryUnitOfWork(repository), new PolicyCatalog(List.of(new UndeletablePolicy()))));

    @Test
    @DisplayName("[IO-1] one result line is written for every command, in the same order")
    void writesOneResultLineForEveryCommand() throws IOException {
        Path input = Files.write(
                directory.resolve("input.jsonl"),
                List.of(
                        "{\"command\":\"list\",\"payload\":{\"path\":\"/\"}}",
                        "{\"command\":\"get-content\",\"payload\":{\"documentId\":1}}"));
        Path output = directory.resolve("output.json");

        runner.run(input, output);

        assertThat(Files.readAllLines(output))
                .containsExactly(
                        "{\"result\":true,\"message\":{\"children\":[]}}",
                        "{\"result\":false,\"message\":\"Node 1 doesn't exist\"}");
    }

    @Test
    @DisplayName("[IO-1] empty and whitespace-only lines are skipped")
    void skipEmptyLines() throws IOException {
        Path input = Files.write(
                directory.resolve("input.jsonl"),
                List.of("", "{\"command\":\"list\",\"payload\":{\"path\":\"/\"}}", "   "));
        Path output = directory.resolve("output.jsonl");

        runner.run(input, output);

        assertThat(Files.readAllLines(output)).containsExactly("{\"result\":true,\"message\":{\"children\":[]}}");
    }

    @Test
    @DisplayName("[IO-2] a line that can't be read gets an error line and the next line still runs")
    void keepsGoingAfterALineThatCanNotBeRead() throws IOException {
        Path input = Files.write(
                directory.resolve("input.jsonl"),
                List.of(
                        "{\"command\":\"archive\",\"payload\":{}}",
                        "{\"command\":\"list\",\"payload\":{\"path\":\"/\"}}"));
        Path output = directory.resolve("output.jsonl");

        runner.run(input, output);

        assertThat(Files.readAllLines(output))
                .containsExactly(
                        "{\"result\":false,\"message\":\"Unknown command: archive\"}",
                        "{\"result\":true,\"message\":{\"children\":[]}}");
    }
}
