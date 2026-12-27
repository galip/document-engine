package com.galippala.documentmanagement.infrastructure.adapter.in.jsonl;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.application.CommandResult;
import com.galippala.documentmanagement.application.command.Command;

/**
 * Runs one JSON line as a command and turns its result into a JSON line. The file and the web adapters both speak
 * JSON Lines, so they share this class and differ only in where the lines come from and where they go.
 */
public final class JsonLineCommandProcessor {

    private static final CommandReader READER = new CommandReader();
    private static final ResultWriter WRITER = new ResultWriter();

    private final CommandBus bus;

    public JsonLineCommandProcessor(CommandBus bus) {
        this.bus = bus;
    }

    /**
     * Runs the command of the line. A line that can't be read becomes a {@link CommandResult.Failure}, so the lines
     * after it still run.
     */
    public CommandResult execute(String line) {
        Command command;
        try {
            command = READER.read(line);
        } catch (InvalidCommandException exception) {
            return new CommandResult.Failure(exception.getMessage());
        }
        return bus.dispatch(command);
    }

    public String render(CommandResult result) {
        return WRITER.write(result);
    }
}
