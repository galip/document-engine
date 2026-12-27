package com.galippala.documentmanagement.infrastructure.adapter.in.web;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.application.CommandResult;
import com.galippala.documentmanagement.infrastructure.adapter.in.jsonl.JsonLineCommandProcessor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Runs the commands of a JSON Lines request body one by one and answers with one result line for each of them, as
 * the file adapter does with an input and an output file. Every request gets a new bus from the factory, so every
 * request starts from an empty tree, as every run of the file adapter does.
 */
@RestController
public final class CommandController {

    private final Supplier<CommandBus> commandBusFactory;

    public CommandController(Supplier<CommandBus> commandBusFactory) {
        this.commandBusFactory = commandBusFactory;
    }

    @PostMapping("/command")
    public ResponseEntity<String> execute(@RequestBody(required = false) String body) {
        JsonLineCommandProcessor processor = new JsonLineCommandProcessor(commandBusFactory.get());
        List<CommandResult> results = lines(body).map(processor::execute).toList();
        String response = results.stream()
                .map(result -> processor.render(result) + "\n")
                .collect(Collectors.joining());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_NDJSON).body(response);
    }

    private static Stream<String> lines(String body) {
        if (body == null) {
            return Stream.empty();
        }
        return body.lines().filter(line -> !line.isBlank());
    }
}
