---
title: "Register student"
description: "An admin registers a student with a name; the decision refuses a second registration of the same student ID (STUD-01)."
---

# Register student

## Command

`RegisterStudent`: the caller asks the command service to register a student with an ID and a name. The caller is an
admin, who reaches the command service through the BFF from Phase 5; until then the command is sent directly. The result
is `Registered` or a rejection with a stable code. The name is trimmed and limited to 100 characters before the command
exists, so the decision never sees a blank name.

## Diagram

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="register-student-dark.svg">
  <img src="register-student-light.svg" alt="The command RegisterStudent is followed by the event StudentRegistered.">
</picture>

Source: [`register-student.mmd`](register-student.mmd)

## Examples

### A new student is registered

- Given: no student is registered.
- When: an admin registers a student with a new ID and the name "Ada Lovelace".
- Then: the result is `Registered`, and `StudentRegistered` is appended with exactly one tag, `student=<id>`.
- Test: `a new student is registered and the event is tagged with the student only`

### A student that is already registered is rejected

- Given: `StudentRegistered` for a student, "Grace Hopper".
- When: an admin registers a student with the same ID.
- Then: rejected with `student-already-registered`, and no event is appended.
- Test: `a student that is already registered is rejected and nothing is appended`

### A student registers while another student is registered

- Given: `StudentRegistered` for another student, "Edsger Dijkstra".
- When: an admin registers a student with a different ID, "Barbara Liskov".
- Then: the result is `Registered`, because the other student's event is outside the boundary, so the decision sources
  no event at all.
- Test: `a student registers while another student is registered, because that event is outside the boundary`

### The decision reads the registrations of one student

- Given: no student is registered.
- When: an admin registers a student, "Alan Turing".
- Then: the decision model sources the events of type `StudentRegistered` that carry the tag `student=<id>` of that
  student, and nothing else. The command service adds the idempotency criterion on top when it dispatches a command
  (ADR-0021).
- Test: `the decision sources the registrations of the student and nothing else`

## Consistency boundary

| Criterion (tag or event type) | Source events       | Why it is in the boundary                                                                                                |
| ----------------------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| `student=<id>`                | `StudentRegistered` | Whether this ID is registered is the only fact the rule needs. A concurrent registration of the same ID conflicts on it. |

The boundary is the single student, not the set of all students, so two registrations of different students never
conflict. The decision is created even when no event exists yet, so the append of a first registration still carries a
condition that rejects a concurrent registration of the same ID. Every command also carries one more criterion, the
idempotency key of the command, which the command service adds to every decision (ADR-0021).

## Rejection codes

| Code                         | Meaning                                                   | Business rule                           |
| ---------------------------- | --------------------------------------------------------- | --------------------------------------- |
| `student-already-registered` | A student with this ID is already on file.                | STUD-01                                 |
| `idempotency-key-reused`     | The idempotency key was already used for another command. | IDEM-01; every command shares this code |

## Related tests and decisions

- Tests: [`RegisterStudentTest`](../../backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentTest.kt),
  tagged `STUD-01`;
  [`RegisterStudentIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/RegisterStudentIntegrationTest.kt),
  tagged `STUD-01`; and
  [`IdempotencyIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt),
  tagged `IDEM-01`, `IDEM-02` and `STUD-01`.
- Decisions: [ADR-0007: Entity IDs are TypeID value classes, tagged and serialized through Kotlin-aware wiring](../adr/0007-kotlin-ids-tags-and-serialization.md),
  [ADR-0017: Documentation diagrams are rendered to stamped SVG with a pinned mermaid-cli and embedded through `<picture>`](../adr/0017-diagrams-rendered-to-svg.md),
  [ADR-0020: Decision records are diagnostic events in the DCB context](../adr/0020-decision-records-as-diagnostic-events.md),
  [ADR-0021: Idempotency keys are enforced inside the DCB decision](../adr/0021-idempotency-keys-inside-the-decision.md),
  [ADR-0022: Command input is valid by construction; course names have one normalisation](../adr/0022-valid-by-construction-command-values.md),
  [ADR-0023: Events are minimal, permissive facts with golden files](../adr/0023-event-catalogue-and-versioning.md) and
  [ADR-0026: One narrow decision model per slice](../adr/0026-one-narrow-decision-model-per-slice.md).
