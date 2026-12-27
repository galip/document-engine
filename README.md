# Document Engine

A small document management engine written in Java 25. It keeps directories and documents in a tree, moves documents
through a review workflow and lets policies change what can be done with them.

The focus of the project is **Domain-Driven Design**: the business rules live in a domain module that depends only on
the JDK, and everything else (use cases, JSON, HTTP, storage) is built around it with a hexagonal architecture.

- [How to build and run](RUNNING.md)
- [Design decisions](design-decisions.md): edge cases, limits and why they work the way they do

## Quick start

You need JDK 25. Maven is downloaded by the wrapper.

```
./mvnw clean verify
java -jar bootstrap/target/document-engine.jar
```

```
curl -X POST http://localhost:8080/command \
    -H 'Content-Type: application/x-ndjson' \
    --data-binary @bootstrap/src/test/resources/acceptance/spec-walkthrough/input.jsonl
```

Commands are sent as JSON Lines and every command gets one result line. Data is kept in memory and every request starts
with an empty tree, so a request is a complete scenario.

## Domain

### Nodes

|              | Directory                     | Document                                  |
|--------------|-------------------------------|-------------------------------------------|
| Contains     | up to 10 directories/documents | text, up to 2 MB                         |
| Name         | 1-20 letters and digits       | 1-23 letters, digits, spaces and dots     |
| Under root   | allowed                       | only by moving a `PUBLISHED` document     |

### Document lifecycle

```mermaid
stateDiagram-v2
    [*] --> DRAFT: create
    DRAFT --> REVIEW: approve
    REVIEW --> PUBLISHED: approve
    REVIEW --> DRAFT: reject
    PUBLISHED --> DRAFT: make-draft (clears policies)
```

| Operation                              | DRAFT | REVIEW | PUBLISHED |
|----------------------------------------|:-----:|:------:|:---------:|
| Read content                           |   ✓   |   ✓    |     ✓     |
| Change content                         |   ✓   |        |           |
| Rename, move, delete, set a policy     |   ✓   |        |     ✓     |

### Policies

| Id  | Policy            | Can be set on           | Effect                                                             |
|-----|-------------------|-------------------------|--------------------------------------------------------------------|
| 111 | Time-based action | documents               | Outside 09:00-18:00 the document only shows up in `list`           |
| 222 | Undeletable node  | directories, documents  | The node can't be deleted, and neither can a directory holding it  |
| 333 | Copy              | documents               | A move leaves the original in place and creates a copy             |

Deleting or moving a directory affects everything inside it, so every node in the subtree is checked first. If one of
them doesn't allow the operation, nothing changes.

## Architecture

```mermaid
flowchart LR
    bootstrap --> infrastructure
    bootstrap --> application
    bootstrap --> domain
    infrastructure --> application
    infrastructure --> domain
    application --> domain
```

| Module           | Responsibility                                                                             |
|------------------|--------------------------------------------------------------------------------------------|
| `domain`         | Aggregates, value objects, domain services, policies and the `NodeRepository` port          |
| `application`    | Use cases: one handler per command, `CommandBus` and the `UnitOfWork` port                  |
| `infrastructure` | Adapters: HTTP, file and JSON Lines on the way in, in-memory persistence on the way out     |
| `bootstrap`      | Spring Boot main class and the wiring of the modules                                        |
| `test-support`   | Fake repository and the contract test shared by the real and the fake one                   |

Each module can only use the modules in its own `pom.xml`, so the compiler keeps the dependency direction. Spring is
used only in `infrastructure` and `bootstrap`.

### Where to find the DDD building blocks

| Building block   | In the code                                                                            |
|------------------|----------------------------------------------------------------------------------------|
| Aggregates       | `Directory` and `Document`, both a sealed `Node`; they refer to each other only by id   |
| Value objects    | `NodeId`, `NodePath`, `DirectoryName`, `DocumentName`, `DocumentContent`, `PolicyId`    |
| Domain services  | `PlacementRules`, `SubtreeInspector`, `PathResolver`, `OperationGuard`                  |
| Policies         | `Policy` with the capabilities `OperationRestriction` and `CopyOnMove`                  |
| Repository       | `NodeRepository` (port in the domain), `InMemoryNodeRepository` (adapter)               |

## Commands

| Command       | Payload                                                                      | Message on success                          |
|---------------|------------------------------------------------------------------------------|---------------------------------------------|
| `create`      | `path`, `metadata`: `id`, `name`, `type` (`DIRECTORY` or `FILE`), `policies`  | text                                        |
| `list`        | `path`                                                                       | `children`: `id`, `name`, `type`, `policies` |
| `get-content` | `documentId`                                                                 | `content`                                   |
| `set-content` | `documentId`, `content`                                                      | text                                        |
| `rename`      | `documentId`, `name`                                                         | text                                        |
| `move`        | `from`, `to` (the target directory)                                          | text                                        |
| `delete`      | `documentId`                                                                 | `content` of the deleted document           |
| `set-policy`  | `documentId`, `policyId`                                                     | text                                        |
| `approve`     | `documentId`                                                                 | text                                        |
| `reject`      | `documentId`                                                                 | text                                        |
| `make-draft`  | `documentId`                                                                 | text                                        |

`rename`, `delete` and `set-policy` also work on directories; `documentId` is then the id of the directory.

```json
{"command":"create","payload":{"path":"/","metadata":{"id":1,"name":"HR","type":"DIRECTORY","policies":[]}}}
{"command":"create","payload":{"path":"/HR","metadata":{"id":2,"name":"notes.txt","type":"FILE","policies":[333]}}}
{"command":"list","payload":{"path":"/HR"}}
{"command":"set-content","payload":{"documentId":99,"content":"hello"}}
```

```json
{"result":true,"message":"Directory HR created"}
{"result":true,"message":"Document notes.txt created"}
{"result":true,"message":{"children":[{"id":2,"name":"notes.txt","type":"FILE","policies":[333]}]}}
{"result":false,"message":"Node 99 doesn't exist"}
```

A failed command changes nothing, and the commands after it still run.
