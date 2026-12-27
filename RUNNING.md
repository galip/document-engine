# How to run

## Requirements

- Java 25 (JDK).
- Maven is not needed. The Maven Wrapper (`./mvnw`) downloads Maven 3.10 the first time it runs.

## Build and test

```
./mvnw clean verify
```

On Windows, use `mvnw.cmd clean verify`. This compiles all modules, runs all tests and builds the executable jar
`bootstrap/target/document-management.jar`.

## Run

```
java -jar bootstrap/target/document-management.jar
```

The application starts an HTTP server on port 8080 (change it with `--server.port=<port>`). Send the commands to
`POST /command` as JSON Lines, one command per line. The answer has status 200, content type `application/x-ndjson`
and one result line for every command, in the same order. Empty lines are skipped.

Example with the walkthrough scenario:

```
curl -X POST http://localhost:8080/command \
    -H 'Content-Type: application/x-ndjson' \
    --data-binary @bootstrap/src/test/resources/acceptance/spec-walkthrough/input.jsonl
```

Use `--data-binary`, not `-d`: `-d` drops the line breaks and the commands run together into one line.

The expected result is in `expected-output.jsonl`, next to the input file. `ApplicationAcceptanceTest` starts the
application, sends the same example and compares the answer with that file.

## Notes

- Data is kept in memory, and every request starts with an empty root.
