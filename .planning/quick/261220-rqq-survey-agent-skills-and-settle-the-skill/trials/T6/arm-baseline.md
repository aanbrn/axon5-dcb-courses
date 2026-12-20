<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: baseline
- Model and effort: opus, xhigh
- Cap: USD 6
- Real cost: USD 0.3754
- Turns: 3
- Duration: 74 s
- Tokens: input 4, cache creation 27384, cache read 9053, output 7725
- Stop: success, error flag False

---

# `SubscribeStudent`: slice design (Phase 3 scope)

## Events read and the criteria that select them
The criteria is one query made of three parts joined by OR. Every tag value is the canonical TypeID string.

| Part | Tag | Event types |
|---|---|---|
| Course | `course:<courseId>` | `CourseCreated`, `CourseCapacityChanged`*, `StudentSubscribedToCourse`, `StudentUnsubscribedFromCourse` |
| Student | `student:<studentId>` | `StudentRegistered`, `StudentSubscribedToCourse`, `StudentUnsubscribedFromCourse` |
| Idempotency | `idempotencyKey:<key>` | any type |

\*`CourseCapacityChanged` arrives in Phase 8 (COURSE-05). It must join this criteria in the same change that adds it.

The appended `StudentSubscribedToCourse` carries all three tags, so it falls inside both the course part and the student part.

## How a concurrent attempt is stopped
- The decision loads events with the criteria and keeps the consistency marker.
- The append is conditional: same criteria, and no matching event after the marker. Axon Server rejects the append if a matching event arrived in between.
- Two students racing for the last seat of a course collide on the course part. One student subscribing to two courses at once collides on the student part.
- The losing attempt reloads and decides again (SUBS-07: bounded retry, for example 3 attempts with jittered backoff). This time it sees `CourseFull` or the limit.
- If the retries run out, that is a technical failure (the BFF returns 503), never a business rejection.

## Invariants, in check order, with their rejections
1. **Idempotency.** If an event with this key already exists and it has the same command and payload, return the original `Subscribed` without appending. Otherwise reject with `IDEMPOTENCY_KEY_REUSED`.
2. **Course exists**, else `COURSE_NOT_FOUND` (STUD-02).
3. **Student exists**, else `STUDENT_NOT_FOUND` (STUD-02).
4. **Not already subscribed**, else `ALREADY_SUBSCRIBED` (SUBS-02).
5. **Fewer than 3 courses**, else `STUDENT_COURSE_LIMIT_REACHED(limit = 3)` (SUBS-03).
6. **A free seat**, else `COURSE_FULL(capacity)` (SUBS-01/05).

Why this order:
- A replayed request must short-circuit before any rule that would now say no.
- Existence comes next because the other rules mean nothing for a missing course or student.
- "Already subscribed" is the most specific reason. A student who repeats a subscription to a full course should not hear "full", or "limit" if this is their third course.
- Student rules go before capacity because capacity is the only contested, temporary rule. It is also the one Phase 10 turns into joining the waiting list, and a student over the limit must be rejected, not waitlisted. Schedule overlap (SUBS-04, Phase 8) slots in between 5 and 6 for the same reason.

All rejections are subtypes of a sealed `SubscribeStudentResult` with stable codes, and they append nothing.

## How free seats are counted
- Fold the course part of the event stream:
  - capacity is the latest value from `CourseCreated` or `CourseCapacityChanged`;
  - subscribers is a **set** of student IDs, added on subscribe and removed on unsubscribe.
- Free seats = capacity − |subscribers|.
- A set is used instead of a counter because the same set also answers rule 4.
- The student part folds the same way into a set of course IDs for rule 5.
- No read model is consulted (READ-01).

## Boundary: why this wide
The boundary holds every fact a rule reads, plus every event whose concurrent append would make the decision wrong:
- the course's capacity and seat events (SUBS-05);
- the student's subscriptions on *any* course (SUBS-03);
- the idempotency key (IDEM-01).

`CourseCreated` and `StudentRegistered` happen once and never change, so including them causes no extra conflicts.

## And no wider
- **Not all subscriptions.** Other courses' seats and other students' limits never change this outcome. Including them would only cause false conflicts and pointless retries on popular courses, which is exactly what the last-seat race demo would expose.
- **Filtered by event type.** The type filter leaves out `CourseRenamed` and the name-reservation events, even though they carry `course:<id>`. COURSE-04 requires that a rename never conflicts with a subscribe.
- **Schedule and waiting-list events stay out** until Phases 8 and 10 bring in the rules that read them.
- **No snapshots needed.** A load is roughly capacity plus churn on one course, plus a few events for one student.

TEST-01 locks this in with tests showing that a concurrent rename, or another student subscribing to another course, causes no conflict.

## Assumptions to confirm
- **Names and retry policy:** the event names, tag names and the retry policy above are mine.
- **Retried rejections:** a retried request that was rejected gets decided again, because a rejection leaves no event for the key to point at. IDEM-01 says a retry "returns the original outcome". If that has to hold for rejections too, rejections would need their own events, and the design above changes.
