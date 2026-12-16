---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author"]
---

# ADR-0042: Every message declares an explicit namespace, name and version, fixed once persisted

## Context and Problem Statement

Axon Server stores every message under a type name, such as `courses.CourseCreated#1`, and every replay, projection and
decision finds a stored event by that name. Unless a message declares its name, Axon Framework derives the namespace
from the package of the class and the name from the class. The question is which names messages carry in the event
store, and when a name becomes impossible to change.

## Decision Drivers

- Message names and versions are persisted with the first event, so they must be chosen once and deliberately.

## Considered Options

- Explicit message names and versions (chosen) versus the package-derived default.

## Decision Outcome

Chosen option: "explicit message names and versions", because the name that Axon Server stores no longer follows the
package or the location of a class.

- **Message names and versions.** Every message declares `@Event`, `@Command` or `@Query` with `namespace`, `name` and
  `version` as named arguments: the namespace `courses` through `MessageNamespace.COURSES`, its class name as `name`
  and an explicit `version`. The diagnostics events are the one exception and take the namespace that ADR-0020 decides.
  Axon Server stores the qualified type as `courses.CourseCreated#1`. **They become one-way with the first persisted
  event**: renaming a message, changing its namespace or reusing a version breaks replay and needs upcasters or a new
  store (D-03 of Phase 2).

### Consequences

- Good, because the stored name is a literal on the message itself, so a rename or move of the class cannot change it
  unnoticed: `MessageArchitectureTest` fails until the name and the class agree again.
- Bad, because a message name or version chosen now cannot change cheaply, so every new message needs a deliberate
  name.

### Confirmation

- `MessageArchitectureTest` requires, on every message of every backend source set (a test message included), the
  registry namespace (`MessageNamespace.COURSES`, or the diagnostics namespace in the diagnostics package of the events),
  the class name as `name` and a non-empty string literal as `version`, each as a named argument. `check` runs it with
  every other suite.

## Pros and Cons of the Options

### Explicit names and versions versus the package-derived default

- Good, because a rename or move of a class no longer changes the persisted name, and the namespace is short.
- Bad, because the author must choose a name and version for every message.

## More Information

- Until 2026-12-16 this decision was part of ADR-0007, which keeps the entity IDs, their tags and the serialization.
  Quick task 261216-k8w moved it here because it changes for message-evolution reasons, not for ID, tag or serialization
  reasons (ADR-0029, rule 1). This record supersedes that part of ADR-0007, states the rule in the form that
  `MessageArchitectureTest` checks today, and changes no decision.
- Decisions: D-03 of Phase 2.
- Revisit the message naming only with upcasters in hand.
