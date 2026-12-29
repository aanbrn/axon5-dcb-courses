---
title: "Unsubscribe student"
description: "A student gives up a course seat; the decision answers not-subscribed for any pair that holds no seat, and its boundary is the single pair of course and student (SUBS-06)."
---

# Unsubscribe student

## Command

`UnsubscribeStudent`: the caller asks the command service to cancel the subscription of a student to a course. The caller
is a student, who reaches the command service through the BFF from Phase 5; until then the command is sent directly. The
result is `Unsubscribed` or the rejection `not-subscribed`.

The decision has one rule: the pair of course and student holds a seat now, which means the last subscription event of
the pair is a subscription. It checks no existence. A pair whose student or course does not exist has no subscription
events either, so it falls under the same answer as a pair that never subscribed, `not-subscribed`, on purpose, so the rule stays as narrow as it can be. The
existence rules, `student-not-found` and `course-not-found`, belong to the subscribe slice.

## Diagram

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="unsubscribe-student-dark.svg">
  <img src="unsubscribe-student-light.svg" alt="The command UnsubscribeStudent is followed by the event StudentUnsubscribed.">
</picture>

Source: [`unsubscribe-student.mmd`](unsubscribe-student.mmd)

## Examples

### A subscribed student gives up the seat

- Given: `StudentSubscribed` for a student and a course.
- When: the student unsubscribes from the course.
- Then: the result is `Unsubscribed`, and `StudentUnsubscribed` is appended with exactly two tags, `course=<id>` and
  `student=<id>`.
- Test: `a subscribed student unsubscribes and the event is tagged with the course and the student`

### A student who never subscribed is rejected

- Given: `StudentRegistered` for a student and `CourseCreated` for a course, and no subscription.
- When: the student unsubscribes from the course.
- Then: rejected with `not-subscribed`, and no event is appended.
- Test: `a student who never subscribed is not subscribed and nothing is appended`

### A student who gave the seat up already is rejected

- Given: `StudentSubscribed` followed by `StudentUnsubscribed` for a student and a course.
- When: the student unsubscribes from the course again.
- Then: rejected with `not-subscribed`, and no event is appended.
- Test: `a student who unsubscribed already is not subscribed any more`

### A student who subscribed again can give the seat up once more

- Given: `StudentSubscribed`, then `StudentUnsubscribed`, then `StudentSubscribed` again for a student and a course.
- When: the student unsubscribes from the course.
- Then: the result is `Unsubscribed`, because the last event of the pair is a subscription.
- Test: `a student who subscribed again after unsubscribing can unsubscribe once more`

### An unknown student is rejected as not subscribed

- Given: no event exists.
- When: a student unsubscribes from a course.
- Then: rejected with `not-subscribed`, and no event is appended. The code says nothing about whether the student exists.
- Test: `with no events at all an unknown student is not subscribed`

### An unknown course is rejected as not subscribed

- Given: `StudentRegistered` for a student, and no course.
- When: the student unsubscribes from a course.
- Then: rejected with `not-subscribed`, and no event is appended. The code says nothing about whether the course exists.
- Test: `a registered student of an unknown course is not subscribed`

### Other students and other courses are outside the boundary

- Given: `StudentSubscribed` for the pair, `StudentSubscribed` for the same student and another course, `StudentSubscribed`
  for another student and the same course, and `StudentUnsubscribed` for the same student and the other course.
- When: the student unsubscribes from the course.
- Then: the result is `Unsubscribed`, because the events of the other pairs are outside the boundary: the decision
  sources exactly one event, the subscription of the pair, and neither the other course nor the other student appears
  in it.
- Test: `subscriptions of the same student to other courses and of other students to the same course are outside`

### The decision reads the subscription events of one pair

- Given: `StudentSubscribed` for a student and a course.
- When: the student unsubscribes from the course.
- Then: the decision sources one criterion that holds both tags, `course=<id>` and `student=<id>`, restricted to the types
  `StudentSubscribed` and `StudentUnsubscribed`, and no event of type `CourseCreated` or `StudentRegistered`.
- Test: `the decision sources one criterion that holds both tags, restricted to the two subscription events`

### An unsubscribe runs beside the subscribe of another pair

- Given: a student who is subscribed to a course, another student and another course that are not yet subscribed, and the
  ID of a third course that does not exist yet, on a real Axon Server.
- When: the first student unsubscribes, the other student subscribes to the other course, and a third course is created,
  all at the same time, every command held back until all three have decided.
- Then: the results are `Unsubscribed`, `Subscribed` and `Created`. Every attempt is the first one and no append
  conflicts, because the three decisions share no tag.
- Test: `an unsubscription, a subscription of another pair and a course creation conflict with nothing`

## Consistency boundary

| Criterion (tag or event type)    | Source events                              | Why it is in the boundary                                                                                                                                                                                                                                                              |
| -------------------------------- | ------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `course=<id>` AND `student=<id>` | `StudentSubscribed`, `StudentUnsubscribed` | Whether this student holds this seat now is the only fact the rule needs. The two tags sit in one criterion, so only the events of exactly this pair match. It cannot conflict with another student's subscription to the course or with the student's subscription to another course. |

The boundary is the single pair, not the course and not the student, so an unsubscribe conflicts only with a concurrent
change of the same pair. The decision never reads the course or the student themselves, so it has no tag criterion for
their creation or registration. The decision is created even when no event exists yet, so the append of an unsubscribe
still carries the condition that rejects a concurrent change of the pair. Every command also carries one more
criterion, the idempotency key of the command, which the command service adds to every decision (ADR-0021).

## Rejection codes

| Code                     | Meaning                                                                                                                           | Business rule                                                        |
| ------------------------ | --------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------- |
| `not-subscribed`         | The student holds no seat in the course: never subscribed, gave the seat up already, or the student or the course does not exist. | SUBS-06; an unknown student or course falls under it too, on purpose |
| `idempotency-key-reused` | The idempotency key was already used for another command.                                                                         | IDEM-01; every command shares this code                              |

Student and course existence, `student-not-found` (STUD-02) and `course-not-found` (COURSE-07), are rules of the
[subscribe slice](subscribe-student.md), because unsubscribe checks no existence.

## Related tests and decisions

- Tests: [`UnsubscribeStudentTest`](../../backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentTest.kt),
  tagged `SUBS-06`, and
  [`NarrowBoundariesIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt),
  tagged `SUBS-01` and `SUBS-06`.
- Decisions: [ADR-0020: Decision records are diagnostic events in the DCB context](../adr/0020-decision-records-as-diagnostic-events.md),
  [ADR-0021: Idempotency keys are enforced inside the DCB decision](../adr/0021-idempotency-keys-inside-the-decision.md),
  [ADR-0023: Events are minimal, permissive facts with golden files](../adr/0023-event-catalogue-and-versioning.md) and
  [ADR-0026: One narrow decision model per slice](../adr/0026-one-narrow-decision-model-per-slice.md).
