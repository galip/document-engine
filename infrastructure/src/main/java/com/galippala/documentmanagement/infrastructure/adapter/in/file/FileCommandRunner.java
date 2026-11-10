package com.galippala.documentmanagement.infrastructure.adapter.in.file;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.application.CommandResult;
import com.galippala.documentmanagement.application.command.Command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the commands of an input file one by one and writes one result line for each of them.
 */
public final class FileCommandRunner {

    private final CommandBus bus;
    private final CommandReader reader = new CommandReader();
    private final ResultWriter writer = new ResultWriter();

    public FileCommandRunner(CommandBus bus) {
        this.bus = bus;
    }

    public void run(Path input, Path output) throws IOException {
        List<String> results = new ArrayList<>();
        for (String line : Files.readAllLines(input)) {
            if (line.isBlank()) {
                continue;
            }
            results.add(writer.write(execute(line)));
        }
        Files.write(output, results);
    }

    private CommandResult execute(String line) {
        Command command;
        try {
            command = reader.read(line);
        } catch (InvalidCommandException exception) {
            return new CommandResult.Failure(exception.getMessage());
        }
        return bus.dispatch(command);
    }
}
