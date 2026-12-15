---
title: "<slice name>"
description: "<one sentence: what the slice does and which rule it enforces>"
---

<!--
Template for the description of one Event Modeling slice (DOC-05). Copy it to the slice's page under docs/event-model/
and delete this comment. One slice is one command and the decision that handles it, or one read model, or one processor,
so keep the page to that single unit. Replace <name> below with the file name of the page without its extension, for
example `register-student`.

Diagram: the diagram is a rendered SVG, never a fenced Mermaid block. GitHub and IntelliJ IDEA bundle a Mermaid version
older than 11.15, which `eventmodeling` needs, and GitHub overlays a toolbar on Mermaid blocks, so a block does not
render the same everywhere (ADR-0017). Write the diagram source in `<name>.mmd` next to the page, as Mermaid
`eventmodeling`. Frames are `tf <number> <type> <Name>` with the types `ui`, `cmd`, `evt`, `rmo` and `pcr`; the numbers
are unique, and relations between neighbouring frames are inferred. Keep only the frames the slice has today, so for
example `tf 01 cmd <CommandName>` followed by `tf 02 evt <EventName>`. Then run `./gradlew renderDiagrams` (needs Docker)
to produce `<name>-light.svg` and `<name>-dark.svg` and commit both with the source. `./gradlew checkDiagrams` runs in
`check`, needs no Docker and fails when a committed SVG no longer matches its source, so never edit an SVG by hand. The
`<picture>` element below shows the dark variant to readers whose system prefers a dark colour scheme and the light one
to everyone else. A change of the frames of a slice changes the overview board `overview.md` and its source
`overview.mmd` in the same change: the board shows each frame once, and the architecture test fails when the board and
a slice diagram disagree about a frame.

This template itself was never checked for rendering in Phase 2: its first version used a Mermaid block that GitHub and
IntelliJ IDEA do not render for this diagram type (D-36).

Given/When/Then: write the examples in business language, one per rule the command enforces, plus the narrow-boundary
case that must not conflict. Each example is a test of the decision (TEST-01), so name the same events and tags the
test uses. End every example with a line `Test:` followed by the backticked prose name of the test that proves it, as it
appears in the test class (D-35). Examples describe the same cases as the tests; nothing generates tests from the page.
The architecture test checks only that each `Test:` name exists, so every number, bound and code in the prose is
checked against the code that defines it.

Consistency boundary: name the criteria the decision reads, as tags and event types, and say why each is in the
boundary. A tag or type that is not needed to protect the rule widens the boundary and causes avoidable conflicts. The
table lists only the criteria of the decision model, copied from its `@EventCriteriaBuilder` method, with a note that
the service adds the idempotency criterion (ADR-0021).

Rejection codes: the codes come from the `*Rejection` object of the command, and the Business rule column cites the
requirement ID that the tests carry as their tag.

References: the text of the page explains each rule in words and cites requirement IDs and ADRs, never a phase decision
ID such as the ones in this comment, which a reader of the public repository cannot resolve.
-->

# <slice name>

## Command

`<CommandName>`: what the caller asks for, and who the caller is (an actor, a UI or a processor).

## Diagram

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="<name>-dark.svg">
  <img src="<name>-light.svg" alt="<one sentence describing the frames of the diagram and how they relate>">
</picture>

Source: [`<name>.mmd`](<name>.mmd)

## Examples

### <the success case>

- Given: <the events that already happened, in business language>
- When: <the command with its key values>
- Then: <the events appended, with their tags>
- Test: `<prose name of the test that proves this example>`

### <a rejection case>

- Given: <events>
- When: <command>
- Then: rejected with `<REJECTION_CODE>`, and no event is appended.
- Test: `<prose name of the test that proves this example>`

### <a case that must not conflict>

- Given: <events that concern other courses or students>
- When: <command>
- Then: the append succeeds, because the other events are outside the boundary.
- Test: `<prose name of the test that proves this example>`

## Consistency boundary

| Criterion (tag or event type) | Source events         | Why it is in the boundary          |
| ----------------------------- | --------------------- | ---------------------------------- |
| `<tag>`                       | `<EventType>`, `<..>` | <the rule that needs these events> |

## Rejection codes

| Code               | Meaning                     | Business rule |
| ------------------ | --------------------------- | ------------- |
| `<REJECTION_CODE>` | <when the decision rejects> | <rule ID>     |

## Related tests and decisions

- Tests: the decision tests and the business rule tag they carry, for example `SUBS-03`.
- Decisions: [ADR-NNNN: <title>](../adr/NNNN-<slug>.md).
