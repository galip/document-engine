package com.galippala.documentmanagement.infrastructure.adapter.in.file;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.infrastructure.adapter.in.jsonl.JsonLineCommandProcessor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the commands of an input file one by one and writes one result line for each of them.
 */
public final class FileCommandRunner {

    private final JsonLineCommandProcessor processor;

    public FileCommandRunner(CommandBus bus) {
        this.processor = new JsonLineCommandProcessor(bus);
    }

    public void run(Path input, Path output) throws IOException {
        List<String> results = new ArrayList<>();
        for (String line : Files.readAllLines(input)) {
            if (line.isBlank()) {
                continue;
            }
            results.add(processor.render(processor.execute(line)));
        }
        Files.write(output, results);
    }
}
