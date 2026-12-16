---
title: "Create course"
description: "An admin creates a course with an ID, a name and a capacity; the decision refuses an ID that exists and a name that is taken in any spelling that normalises to it (COURSE-02)."
---

# Create course

## Command

`CreateCourse`: the caller asks the command service to create a course with a client-generated ID, a name and a capacity
between 1 and 1000. The caller is an admin, who reaches the command service through the BFF from Phase 5; until then the
command is sent directly. The result is `Created` or a rejection with a stable code. The name is trimmed and length-limited, and the
capacity is range-checked, before the command exists, so the decision never sees a blank name or a capacity outside
the range.

Two rules guard the creation, and they are checked in a fixed order: an existing course ID is reported before a taken
name, so the same repeated command always yields the same code. A name is compared by its normalised form: Unicode NFKC
form, lower-cased and normalised to NFKC again, white space collapsed and trimmed (ADR-0039).
"Event Modeling", "event MODELING" and the same words written with full-width letters are one name.

## Diagram

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="create-course-dark.svg">
  <img src="create-course-light.svg" alt="The command CreateCourse is followed by the event CourseCreated.">
</picture>

Source: [`create-course.mmd`](create-course.mmd)

## Examples

### A new course is created

- Given: no course exists.
- When: an admin creates a course with a new ID, the name "Event Modeling" and a capacity of 10.
- Then: the result is `Created`, and `CourseCreated` is appended with exactly two tags, `course=<id>` and
  `course-name=event modeling`.
- Test: `a course is created and the event is tagged with the course and its normalised name`

### Any valid name is accepted while no course exists

- Given: no course exists.
- When: an admin creates a course with a new ID, the name "Domain Modeling" and a capacity of 1.
- Then: the result is `Created`, and `CourseCreated` is appended.
- Test: `with no course in the store any valid name is accepted`

### A name that differs only in case and white space is taken

- Given: `CourseCreated` for a course named "event MODELING".
- When: an admin creates a course with another new ID and the name "Event Modeling".
- Then: rejected with `course-name-taken`, and no event is appended, because both names normalise to `event modeling`.
- Test: `a name that differs only in case and white space is taken and nothing is appended`

### A name written with full-width letters is taken

- Given: `CourseCreated` for a course named "ＥＶＥＮＴ Modeling", written with full-width letters.
- When: an admin creates a course with another new ID and the name "Event Modeling".
- Then: rejected with `course-name-taken`, and no event is appended, because NFKC makes the two names one.
- Test: `a name written with full-width letters is the same name, because NFKC makes them one`

### An existing course ID is rejected before the name is looked at

- Given: `CourseCreated` for a course, "Event Modeling".
- When: an admin creates a course with the same ID and a different name, "Other Name".
- Then: rejected with `course-already-exists`, and no event is appended.
- Test: `an existing course ID is rejected before the name rule is checked`

### The ID rule wins over the name rule

- Given: `CourseCreated` for a course, "Event Modeling".
- When: an admin sends the same command again: the same ID and the same name.
- Then: rejected with `course-already-exists`, not with `course-name-taken`, so a repeated command always gets the same
  code.
- Test: `the same ID with the same name is an existing course, and the ID rule wins over the name rule`

### A course is created while a course of another name exists

- Given: `CourseCreated` for another course, "Domain Modeling".
- When: an admin creates a course with a new ID and the name "Event Modeling".
- Then: the result is `Created`, because the other course's event is outside the boundary, so the decision sources no
  event at all.
- Test: `a course is created while a course of another name exists, because that event is outside the boundary`

### The decision reads the creations of one ID and one name

- Given: no course exists.
- When: an admin creates a course, "Event Modeling".
- Then: the decision sources the events of type `CourseCreated` that carry the tag `course=<id>` of the new course or the
  tag `course-name=event modeling`, and nothing else.
- Test: `the decision sources the events of the course ID and of the normalised name, restricted to course creations`

### Concurrent creations of one name end with exactly one course

- Given: no course holds the name.
- When: twelve admins create twelve courses with different IDs and the same name at the same time, on a real Axon Server,
  each of them having decided that the name is free before any of them appends.
- Then: exactly one course is created. The other eleven appends conflict, are retried transparently, source the winner's
  event and are rejected with `course-name-taken`. The store holds one `CourseCreated` for the name.
- Test: `concurrent creations of one name conflict, are retried and end with exactly one course`

## Consistency boundary

| Criterion (tag or event type)   | Source events   | Why it is in the boundary                                                                                                                                 |
| ------------------------------- | --------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `course=<id>`                   | `CourseCreated` | Whether this ID is taken is the first rule. A concurrent creation of the same ID conflicts on it.                                                         |
| `course-name=<normalised name>` | `CourseCreated` | Whether the name is taken is the second rule. A concurrent creation of any spelling of the name conflicts on it, and a course with another name does not. |

The two criteria are alternatives: an event of either one is in the boundary. The boundary is the single ID and the
single normalised name, not the set of all courses, so two creations with different IDs and different names never
conflict. The decision is created even when no event exists yet, so the append of a first creation still carries a
condition that rejects a concurrent creation of the same ID or name. Every command also carries one more criterion, the
idempotency key of the command, which the command service adds to every decision (ADR-0021).

## Rejection codes

| Code                     | Meaning                                                   | Business rule                                                         |
| ------------------------ | --------------------------------------------------------- | --------------------------------------------------------------------- |
| `course-already-exists`  | A course with this ID already exists.                     | IDEM-02; its precedence over `course-name-taken` is part of COURSE-02 |
| `course-name-taken`      | Another course already holds this normalised name.        | COURSE-02                                                             |
| `idempotency-key-reused` | The idempotency key was already used for another command. | IDEM-01; every command shares this code                               |

## Related tests and decisions

- Tests: [`CreateCourseTest`](../../backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseTest.kt),
  tagged `COURSE-01`, `COURSE-02` and `IDEM-02`, and
  [`DecisionCaptureIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionCaptureIntegrationTest.kt),
  tagged `COURSE-02`.
- Decisions: [ADR-0020: Decision records are diagnostic events in the DCB context](../adr/0020-decision-records-as-diagnostic-events.md),
  [ADR-0021: Idempotency keys are enforced inside the DCB decision](../adr/0021-idempotency-keys-inside-the-decision.md),
  [ADR-0022: Command input is valid by construction](../adr/0022-valid-by-construction-command-values.md),
  [ADR-0023: Events are minimal, permissive facts with golden files](../adr/0023-event-catalogue-and-versioning.md),
  [ADR-0026: One narrow decision model per slice](../adr/0026-one-narrow-decision-model-per-slice.md) and
  [ADR-0039: One normalisation decides when two course names are the same](../adr/0039-one-normalisation-for-course-names.md).
