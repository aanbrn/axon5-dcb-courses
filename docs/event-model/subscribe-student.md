---
title: "Subscribe student"
description: "A student subscribes to a course; the decision keeps the capacity of the course and the limit of three courses per student, even under concurrent attempts for the last seat or for the last course of a student (SUBS-01, SUBS-02, SUBS-03, SUBS-05)."
---

# Subscribe student

## Command

`SubscribeStudent`: the caller asks the command service to subscribe a student to a course. The caller is a student, who
reaches the command service through the BFF from Phase 5; until then the command is sent directly. The result is
`Subscribed` or a rejection with a stable code. A command that exhausts its conflict retries is answered with a typed
overload, which is a failure of the infrastructure and never a business rejection (SUBS-07, ADR-0024).

The decision spans one course and one student, because the two invariants it protects lie on those two axes: a course
never holds more students than its capacity, and a student never holds more than three courses at the same time. The
rules are checked in a fixed order, and a command that breaks several of them always yields the first, so the same
repeated command always yields the same code:

1. the student is unknown (`student-not-found`),
2. the course is unknown (`course-not-found`),
3. the student already holds a seat in the course (`already-subscribed`),
4. the student already holds three courses (`student-course-limit-reached`),
5. the course has no free seat (`course-full`).

The seats of a course taken and the courses of a student held are exact integers: the subscriptions on that axis minus
the seats given up, so a seat that was given up is free again.

## Diagram

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="subscribe-student-dark.svg">
  <img src="subscribe-student-light.svg" alt="The facts StudentRegistered and CourseCreated come first, then the command SubscribeStudent, which is followed by the event StudentSubscribed.">
</picture>

Source: [`subscribe-student.mmd`](subscribe-student.mmd)

## Examples

### A registered student subscribes to a course with a free seat

- Given: `StudentRegistered` for a student and `CourseCreated` for a course with a capacity of 2.
- When: the student subscribes to the course.
- Then: the result is `Subscribed`, and `StudentSubscribed` is appended with exactly two tags, `course=<id>` and
  `student=<id>`.
- Test: `a registered student subscribes to an existing course with a free seat and the event is tagged with both`

### The last free seat is taken

- Given: a student is registered, and a course with a capacity of 2 has one student subscribed.
- When: the student subscribes to the course.
- Then: the result is `Subscribed`, because one seat is left.
- Test: `a course with one seat left accepts one more student`

### A course accepts students exactly while seats remain

- Given: for every capacity from 1 to 10 and every number of students from none up to the capacity, a registered student
  and a course with that many seats taken.
- When: the student subscribes to the course.
- Then: the result is `Subscribed` while the seats taken are fewer than the capacity, and `course-full` once they equal
  it.
- Test: `a course of any capacity from one to ten accepts a student exactly while seats remain`

### An unknown student is rejected

- Given: a course exists, and the student was never registered.
- When: the student subscribes to the course.
- Then: rejected with `student-not-found`, and no event is appended.
- Test: `an unknown student cannot subscribe to an existing course`

### Nothing at all exists

- Given: no event exists.
- When: a student subscribes to a course.
- Then: rejected with `student-not-found`, and no event is appended.
- Test: `with no events at all the student is unknown and nothing is appended`

### An unknown course is rejected

- Given: `StudentRegistered` for a student, and no course.
- When: the student subscribes to a course.
- Then: rejected with `course-not-found`, and no event is appended.
- Test: `a registered student cannot subscribe to a course that does not exist`

### A student who already holds a seat is rejected

- Given: a registered student, a course with a capacity of 5, and `StudentSubscribed` for that student and course.
- When: the student subscribes to the course again.
- Then: rejected with `already-subscribed`, and no event is appended.
- Test: `a student who already holds a seat in the course is rejected and nothing is appended`

### A student who gave the seat up can subscribe again

- Given: a registered student, a course, and `StudentSubscribed` followed by `StudentUnsubscribed` for that student and
  course.
- When: the student subscribes to the course.
- Then: the result is `Subscribed`.
- Test: `a student who subscribed and then unsubscribed can subscribe again`

### A student with two courses can take a third

- Given: a registered student who holds two other courses, and a course with free seats.
- When: the student subscribes to the course.
- Then: the result is `Subscribed`, because the limit is three.
- Test: `a student with two other courses can take a third`

### A student with three courses has reached the limit

- Given: a registered student who holds three other courses, and a course with free seats.
- When: the student subscribes to the course.
- Then: rejected with `student-course-limit-reached`, and no event is appended.
- Test: `a student with three courses is rejected as having reached the limit`

### A course given up frees a place under the limit

- Given: a registered student who subscribed to three courses and unsubscribed from one of them, and a course with free
  seats.
- When: the student subscribes to the course.
- Then: the result is `Subscribed`, because the student holds two courses.
- Test: `a student with three courses of which one was given up can subscribe`

### A full course is rejected

- Given: a registered student, and a course with a capacity of 2 whose two seats are taken by other students.
- When: the student subscribes to the course.
- Then: rejected with `course-full`, and no event is appended.
- Test: `a course whose seats are all taken is rejected as full`

### A seat that was given up is taken again

- Given: a registered student, and a course with a capacity of 2 where one student holds a seat and another student took
  a seat and gave it up.
- When: the student subscribes to the course.
- Then: the result is `Subscribed`, because the freed seat counts as free.
- Test: `a seat that was given up is free again`

### An unknown student is reported before an unknown course

- Given: only a stray `StudentSubscribed` that names the student and the course, with no registration and no course.
- When: the student subscribes to the course.
- Then: rejected with `student-not-found`.
- Test: `an unknown student is reported before an unknown course, even when a stray subscription names both`

### An unknown course is reported before the rules about seats

- Given: a registered student who holds three courses, one of them the course in question, and no `CourseCreated` for
  the course.
- When: the student subscribes to the course.
- Then: rejected with `course-not-found`, not with `already-subscribed` or `student-course-limit-reached`.
- Test: `an unknown course is reported before an existing subscription, a reached limit and a full course`

### An existing subscription is reported before the limit and a full course

- Given: a course with a single seat that the student holds, and two other courses of the same student.
- When: the student subscribes to the course.
- Then: rejected with `already-subscribed`, not with `student-course-limit-reached` or `course-full`.
- Test: `an existing subscription is reported before a reached limit and a full course`

### The limit is reported before a full course

- Given: a course with a single seat taken by another student, and a student who holds three other courses.
- When: the student subscribes to the course.
- Then: rejected with `student-course-limit-reached`, not with `course-full`.
- Test: `a reached limit is reported before a full course`

### A rejection appends nothing

- Given: a registered student and a course with a single seat that another student holds.
- When: the student subscribes to the course.
- Then: rejected with `course-full`, and the decision record shows that no event was appended.
- Test: `a rejection appends nothing to the store`

### Subscriptions of other students to other courses are outside the boundary

- Given: a registered student, a course with a capacity of 2, and `StudentSubscribed` for another student and another
  course.
- When: the student subscribes to the course.
- Then: the result is `Subscribed`, because the other pair's event is outside the boundary: the decision sources
  exactly two events, the registration and the creation, and neither the other course nor the other student appears in
  them.
- Test: `subscriptions of other students to other courses are outside the boundary`

### Ten pairs subscribe at once and nothing conflicts

- Given: ten students and ten different courses, each created through a command, on a real Axon Server.
- When: ten students each subscribe to a course of their own at the same time, every command held back until all ten
  have decided.
- Then: all ten results are `Subscribed`. Every attempt is the first one and no append conflicts, because the pairs share
  no tag.
- Test: `ten students subscribe to ten different courses at once and nothing conflicts`

### Forty students race for ten seats

- Given: a course with a capacity of 10, and forty registered students, on a real Axon Server.
- When: the forty students subscribe at the same time, every command held back until all forty have decided that a seat
  is free.
- Then: exactly ten are subscribed and thirty are rejected with `course-full`. The first round conflicts for certain, the
  conflicting commands are retried transparently, and no caller sees a technical error. The store holds exactly ten
  subscriptions for the course, so the capacity is never exceeded.
- Test: `forty students race for ten seats and exactly ten are subscribed without an error`

### One student races for four courses

- Given: a registered student and four courses with free seats, each created through a command, on a real Axon Server.
- When: the student subscribes to the four courses at the same time, every command held back until all four have decided
  that the student holds no course yet.
- Then: exactly three are `Subscribed` and one is rejected with `student-course-limit-reached`. The four decisions share
  only the student axis, so the first round conflicts for certain on it: one subscription is stored, the three other
  commands are retried transparently, and no caller sees a technical error. The store holds exactly three subscriptions
  for the student, so the limit is never exceeded.
- Test: `one student races for four courses and exactly three are subscribed without an error`

### An exhausted retry is a typed overload and nothing else

- Given: the same race, with the conflict retry bounded to a single retry.
- When: the forty students subscribe at the same time.
- Then: every caller receives a subscription, the rejection `course-full`, or the typed overload `CommandOverloaded` with
  two attempts. No caller sees the exception of the event store. The capacity is still never exceeded, because a conflict
  appends nothing.
- Test: `a race at a retry bound of one ends in subscriptions, rejections and typed overloads only`

### The decision reads the facts of one course and one student

- Given: a registered student and a course with a capacity of 1.
- When: the student subscribes to the course.
- Then: the decision sources the events tagged `course=<id>` of types `CourseCreated`, `StudentSubscribed` and
  `StudentUnsubscribed`, and the events tagged `student=<id>` of types `StudentRegistered`, `StudentSubscribed` and
  `StudentUnsubscribed`, and nothing else.
- Test: `the decision sources the course and the student axes, restricted to the facts it folds`

## Consistency boundary

| Criterion (tag or event type) | Source events                                                   | Why it is in the boundary                                                                                                                                                                                                       |
| ----------------------------- | --------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `course=<id>`                 | `CourseCreated`, `StudentSubscribed`, `StudentUnsubscribed`     | The course axis. The course exists and has a capacity, and the seats taken are its subscriptions minus the seats given up, so both subscription events are needed. A concurrent subscription for the last seat conflicts on it. |
| `student=<id>`                | `StudentRegistered`, `StudentSubscribed`, `StudentUnsubscribed` | The student axis. The student exists, and the courses held are the subscriptions of the student minus the seats given up. A concurrent subscription that takes the third course slot conflicts on it.                           |

The two criteria are alternatives: an event of either axis is in the boundary. A subscription therefore conflicts only
with a concurrent event that changes the number of seats taken in this course or the number of courses held by this
student, and with nothing else. The subscriptions of other students to other courses are outside it, so they never
cause a retry. The decision is created even when no event exists yet, so the append of a subscription still carries the
condition that rejects a concurrent subscription for the last seat. Every command also carries one more criterion, the
idempotency key of the command, which the command service adds to every decision (ADR-0021).

The course axis is restricted to the three event types it folds. `CourseRenamed`, which Phase 8 adds, carries the tag
`course=<id>` too, but its type is not in the list, so a rename stays outside the boundary and never conflicts with a
subscription.

## Rejection codes

| Code                           | Meaning                                                   | Business rule                           |
| ------------------------------ | --------------------------------------------------------- | --------------------------------------- |
| `student-not-found`            | No student with this ID is registered.                    | STUD-02                                 |
| `course-not-found`             | No course with this ID exists.                            | COURSE-07                               |
| `already-subscribed`           | The student already holds a seat in this course.          | SUBS-02                                 |
| `student-course-limit-reached` | The student already holds three courses.                  | SUBS-03                                 |
| `course-full`                  | Every seat of the course is taken.                        | SUBS-05                                 |
| `idempotency-key-reused`       | The idempotency key was already used for another command. | IDEM-01; every command shares this code |

## Related tests and decisions

- Tests: [`SubscribeStudentTest`](../../backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentTest.kt),
  tagged `SUBS-01`, `SUBS-02`, `SUBS-03`, `SUBS-05`, `SUBS-06`, `STUD-02` and `COURSE-07`;
  [`SubscribeRaceIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt),
  tagged `SUBS-03`, `SUBS-05` and `SUBS-07`;
  [`NarrowBoundariesIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt),
  tagged `SUBS-01` and `SUBS-06`; and
  [`OverloadIntegrationTest`](../../backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt),
  tagged `SUBS-07`.
- Decisions: [ADR-0024: Conflicts are retried on the handling side with capped full jitter; exhaustion is a typed overload](../adr/0024-bounded-conflict-retry-and-typed-overload.md),
  [ADR-0020: Decision records are diagnostic events in the DCB context](../adr/0020-decision-records-as-diagnostic-events.md),
  [ADR-0021: Idempotency keys are enforced inside the DCB decision](../adr/0021-idempotency-keys-inside-the-decision.md),
  [ADR-0023: Events are minimal, permissive facts with golden files](../adr/0023-event-catalogue-and-versioning.md) and
  [ADR-0026: One narrow decision model per slice](../adr/0026-one-narrow-decision-model-per-slice.md).
