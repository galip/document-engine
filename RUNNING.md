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
java -jar bootstrap/target/document-management.jar <input file> <output file>
```

The input file has one JSON command per line. The output file gets one result line for every command, in the same
order. Empty lines are skipped.

Example with the walkthrough scenario:

```
java -jar bootstrap/target/document-management.jar \
    bootstrap/src/test/resources/acceptance/spec-walkthrough/input.jsonl \
    bootstrap/target/output.jsonl
```

The expected result is in `expected-output.jsonl`, next to the input file. `ApplicationAcceptanceTest` runs the same
example and compares the two files.

## Notes

- Data is kept in memory, so every run starts with an empty root.
