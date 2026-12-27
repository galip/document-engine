# Design decisions

This file lists the edge cases, limits and rules that are not obvious from the [README](README.md), with the reason for
each decision. How to build and run the app is in [RUNNING.md](RUNNING.md).

Each item has a short code like `ROOT-2`. Some tests use these codes, so it is easy to see which test checks which
decision.

## 1. Reading a line

- **SPEC-1:** The parser is tolerant: field names can be written without quotes, and anything after the first complete
  JSON object is ignored, for example an extra `}`. The app itself always writes valid JSON.
- **SPEC-2:** A line that still can't be parsed returns an error like any other failed command.

## 2. Input and output

- **IO-1:** The input has one command per line (JSON Lines). Empty or whitespace-only lines are skipped. One result line
  is written for every command, in the same order, so an empty input gives an empty output.
- **IO-2:** If a command fails, its error is written and the app continues with the next command.
- **IO-3:** A failed command returns `{"result":false,"message":"..."}`. The message is always a string, also for `list`
  and `get-content`. Unknown commands, missing fields and wrong field types return an error in the same format.
- **IO-4:** A command is all or nothing. If it fails, nothing is changed.
- **IO-5:** If a command breaks more than one rule, only the first one is reported. The policies of a node are checked
  before the status of a document.

## 3. IDs and paths

- **ID-1:** IDs given in commands must be positive and unique in the whole system. Creating a node with an id that
  already exists returns an error.
- **ID-2:** Root has the id `0`. It can't be deleted, moved or renamed.
- **ID-3:** The id of a deleted node can be used again.
- **PATH-1:** Paths are absolute and start with `/`. A trailing `/` is ignored, so `/HR/` and `/HR` are the same path.
  Empty parts (`//`), `.` and `..` are not allowed.
- **PATH-2:** Names are case-sensitive. `HR` and `hr` are different names.

## 4. Names and limits

- **NAME-1:** Two nodes in the same directory can't have the same name. This also applies to a directory and a document:
  a directory can't have a child directory and a child document both called `notes`.
- **NAME-2:** Directory names can only have ASCII letters and digits (`A-Z`, `a-z`, `0-9`). Letters like `ç` or `ş` are
  not allowed, because ASCII is simpler and safe for paths. A name must have at least 1 character.
- **NAME-3:** Document names follow the same rule for letters: ASCII only. A name must have at least 1 character, can't
  start or end with a space, and can't be `.` or `..`.
- **SIZE-1:** 2 MB is counted as 2,097,152 bytes in UTF-8. Exactly 2,097,152 bytes is allowed.
- **SIZE-2:** Empty content is allowed, `null` is not. A new document starts with empty content.
- **CAP-1:** The limit of 10 children also applies to root. Only direct children are counted.

## 5. Root rules

Root is only for directories and published documents.

- **ROOT-1:** Directories can be created under root. Documents can't be created directly under root, because every
  document is created as DRAFT.
- **ROOT-2:** There can't be a DRAFT document directly under root. So a DRAFT document can't be moved to root, and
  `make-draft` is not allowed on a PUBLISHED document that is directly under root.
- **ROOT-3:** This rule is only for the direct children of root. A directory with DRAFT documents inside can be moved to
  root.

## 6. Document lifecycle

- **LC-1:** Status changes that are not part of the lifecycle, for example `approve` on a PUBLISHED document or `reject`
  on a DRAFT document, return an error and the status doesn't change.
- **LC-2:** Only `make-draft` removes the policies. `reject` keeps them.
- **LC-3:** A REVIEW document is locked. Only `get-content`, `approve` and `reject` are allowed. A document is always
  shown in `list`, in any status.
- **LC-4:** `approve`, `reject`, `make-draft`, `set-content` and `get-content` only work on documents. On a directory
  they return an error.
- **LC-5:** Deleting or moving a directory also deletes or moves everything inside it. So every node inside is checked
  first. If one of them doesn't allow the operation, the whole command fails. For example, a directory with a REVIEW
  document inside can't be deleted or moved. Otherwise the REVIEW lock could be bypassed through the parent directory.

## 7. Commands

### create

- **CMD-CREATE-1:** `path` is the parent directory. It must exist and must be a directory. Missing parent directories
  are not created automatically.
- **CMD-CREATE-2:** Policies in `metadata.policies` are checked the same way as in `set-policy`. If one of them is
  invalid, the node is not created.

### list

- **CMD-LIST-1:** `path` must be a directory.
- **CMD-LIST-2:** Children are listed in the order they were added. A moved node goes to the end of its new parent's
  list.

### delete

- **CMD-DELETE-1:** Deleting a directory deletes everything inside it, documents included, so no node is left without a
  parent.
- **CMD-DELETE-2:** The output of a successful `delete` is the content of the deleted document. A directory has no
  content, so deleting a directory returns an empty string.

### move

- **CMD-MOVE-1:** `to` is the target parent directory, not the new full path. The node keeps its name. For example,
  `/HR/education/Education notes.txt` moved to `/HR` becomes `/HR/Education notes.txt`.
- **CMD-MOVE-2:** Move also fails if:
    - the target doesn't exist or is a document,
    - the target is the moved directory itself or a directory inside it,
    - the node is already in the target directory,
    - a node with the same name already exists in the target (no overwrite, no automatic rename).

### set-policy

- **CMD-POLICY-1:** An unknown policy id, or a policy set on the wrong node type (for example 111 on a directory),
  returns an error.
- **CMD-POLICY-2:** Setting a policy that is already set returns success and changes nothing.

### rename

- **CMD-RENAME-1:** `rename` works for directories and documents. A document can't be renamed in REVIEW.

## 8. Policies

### 111 - Time-based action policy

- **POL-111-1:** Outside business hours, the document is only visible in `list`. Every other command on it fails,
  `get-content` included.
- **POL-111-2:** 09:00 is inside business hours, 18:00 is outside. Local time is used. The rule is the same every day,
  including weekends. The current time comes from an injected `Clock`, so tests can control it.
- **POL-111-3:** Outside business hours, a directory can't be deleted or moved if it contains a document with policy
  111.

### 222 - Undeletable node policy

- **POL-222-1:** The policy protects directories as well as documents: no node with 222 can be deleted.
- **POL-222-2:** A directory that has a 222 node inside can't be deleted either.
- **POL-222-3:** 222 doesn't block move or rename.

### 333 - Copy policy

- **POL-333-1:** The copy goes through the same checks as a normal move.
- **POL-333-2:** IDs normally come from the client, but there is no client id for the copy. So the system creates one:
  the current biggest id + 1. The new id is written in the output message.
- **POL-333-3:** The copy has the same name, content, status and policies as the original, 333 included.
- **POL-333-4:** The copy only happens when the document itself is moved. If its parent directory is moved, the document
  just moves with it.

## 9. Architecture

- Java 25 and Maven. The domain code only depends on the JDK. Spring is used only in `infrastructure` (HTTP adapter) and
  `bootstrap` (wiring).
- Ports and adapters (hexagonal), with five Maven modules: `domain`, `application`, `infrastructure`, `bootstrap` and
  `test-support`. A module can only use the modules in its own `pom.xml`, so the compiler keeps the dependency
  direction.
- Each node (directory or document) is its own aggregate. Rules about more than one node are in domain services.
- Data is kept in memory, and every request starts with an empty root. The commands of a request run one by one.

## 10. Tests

- The code was written test first. The whole app is tested with a walkthrough scenario
  (`ApplicationAcceptanceTest`).
- The real repository and the fake one used in tests pass the same contract test, so they behave the same way.
- There are no mocks. Tests use real objects, fakes and a fixed clock.
- A test has a `@DisplayName` only when it checks a decision from this file, or when its input doesn't fit in the
  method name.
