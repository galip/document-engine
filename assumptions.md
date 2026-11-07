# Assumptions

This file lists the edge cases, limits and rules that are not obvious, with the decision made for each of them.
I will keep updating this file while
coding, when I find new edge cases.

Each item has a short code like `ROOT-2`. Some tests use these codes, so it is easy to see which test checks which
assumption.

## 1. Reading a line

- **SPEC-1:** The parser is tolerant: field names can be written without quotes, and anything after the first complete
  JSON object is ignored, for example an extra `}`. The app itself always writes valid JSON.
- **SPEC-2:** A line that still can't be parsed returns an error like any other failed command.

## 2. Input and output

- **IO-1:** The input file has one command per line (JSON Lines). Empty or whitespace-only lines are skipped. One
  result line is written to the output file for every command, in the same order, so an empty input file gives an
  empty output file.
- **IO-2:** If a command fails, its error is written and the app continues with the next command.
- **IO-3:** A failed command returns `{"result":false,"message":"..."}`. The message is always a string, also for `list`
  and `get-content`. Unknown commands, missing fields and wrong field types return an error in the same format.
- **IO-4:** A command is all or nothing. If it fails, nothing is changed.

## 3. IDs and paths

- **ID-1:** IDs given in commands must be positive and unique in the whole system. Creating a node with an id that
  already exists returns an error.
- **ID-2:** Root has the id `0`. It can't be deleted, moved or renamed.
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

The details will be added while the code is written. The main decisions are:

- Java 25 and Maven, no framework. The domain code only depends on the JDK.
- Ports and adapters (hexagonal). The domain defines the repository interface and the infrastructure implements it.
- The project is split into five Maven modules: four for the production code (`domain`, `application`, `infrastructure`
  and `bootstrap`) and `test-support` for test code shared between modules. This is a deliberate choice. A module can
  only use the modules and libraries listed in its own `pom.xml`, so the compiler enforces the dependency direction. For
  example, the domain can't use Jackson, SLF4J or any infrastructure class, because they are not on its classpath. I
  could check the same rule with an architecture test in a single module, but I wanted the compiler to guarantee it and
  the layers to be visible from the project structure.

  I didn't create a module for every adapter. A new module is only added when it brings its own dependencies. For
  example, a database adapter with a JDBC driver would get its own module, and only `bootstrap` would need to change to
  use it.
- Each node (directory or document) is its own aggregate and refers to its parent by id. Rules about the whole tree are
  in domain services: unique names, capacity, root rules and checking a subtree before delete or move.

  I also thought about making the whole tree one aggregate. That makes these rules easier to keep, but every command
  would have to load the whole tree, and this doesn't work well with a real database.
- Data is kept in memory, so every run starts with an empty root. The repository is behind an interface, so a database
  can be added later without changing the domain.
- Commands run one by one in a single thread.
