<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: event-modeling
- Model and effort: opus, xhigh
- Cap: USD 6
- Real cost: USD 0.5078
- Turns: 6
- Duration: 83 s
- Tokens: input 6, cache creation 39120, cache read 48907, output 9251
- Stop: success, error flag False

---

**SubscribeStudent(studentId S, courseId C, idempotencyKey K) → StudentSubscribedToCourse**

The appended event carries three tags: `courseId`, `studentId` and `idempotencyKey`. Tag values are the canonical TypeID strings.

**1. Events read, and the criteria that select them**

The criteria are an OR of type + tag filters:

| | Event types | Tag | Used for |
|---|---|---|---|
| A | CourseCreated, CourseCapacityChanged (Phase 8) | courseId=C | course exists, capacity |
| B | StudentSubscribedToCourse, StudentUnsubscribedFromCourse | courseId=C | seats taken, already subscribed |
| C | StudentRegistered | studentId=S | student exists |
| D | StudentSubscribedToCourse, StudentUnsubscribedFromCourse | studentId=S | the student's current courses |
| E | StudentSubscribedToCourse | idempotencyKey=K | replay of an earlier success |

**2. How a concurrent attempt is stopped**

Reading the events returns a consistency marker. The append is conditional: it fails if any event matching the same criteria was appended after that marker.

- **Last seat:** two students race for the last seat in C. Both read through B. The first append wins. The second fails its condition because a new subscription tagged `courseId=C` appeared after its marker.
- **Retry:** the handler re-reads and re-decides under a bounded retry with jittered backoff (SUBS-07). On the retry it sees the course full and returns `COURSE_FULL` as a business result, not a technical error.
- **Fourth course:** criterion D works the same way. It stops a student who sends two parallel requests for two different courses from going past three.

There are no locks and no aggregate.

**3. Invariants, in the order they are checked**

1. **Key already used.** If the event found for K is for the same (S, C), return the original `Subscribed` and append nothing. If it is for a different pair, reject with `IDEMPOTENCY_KEY_REUSED`. This runs first because otherwise a retried success would trip check 4.
2. **Course exists** → `COURSE_NOT_FOUND` (STUD-02).
3. **Student exists** → `STUDENT_NOT_FOUND`. The existence checks come before the rest because no other rule means anything for an unknown entity.
4. **Not already subscribed to C** → `ALREADY_SUBSCRIBED`. This is the truest answer even when the course is also full.
5. **Fewer than 3 current courses** → `STUDENT_COURSE_LIMIT_REACHED`.
6. **No overlapping time slots** (Phase 8) → `SCHEDULE_CONFLICT`.
7. **A free seat exists** → `COURSE_FULL`.

The student's eligibility (checks 4–6) is checked before capacity on purpose. In Phase 10, check 7 stops being a rejection and becomes "join the waiting list", and only eligible students may queue (WAIT-04). Because capacity is already last, that change replaces one branch and nothing has to be reordered.

Each rejection is a sealed result. It holds a stable code, a message, and references to the events that decided it, which UI-04 and DEMO-03 need. A rejection appends nothing.

**4. Counting free seats**

- **Capacity** is the value from the latest CourseCreated or CourseCapacityChanged for C.
- **Subscribed students** is a set of student IDs built from B: add on Subscribed, remove on Unsubscribed. Transfer events tagged C join this later.
- **A seat is free** when the number of subscribed students is less than capacity.

I chose a set rather than a counter so the same calculation also answers check 4. The student's courses are built the same way from D, as a set of course IDs with a limit of 3. The catalogue's "free seats" read model is never consulted (READ-01).

**5. The boundary: why this wide**

Each criterion closes one race:

- **Without B**, the last seat gets two winners.
- **Without D**, parallel subscriptions to different courses share no course tag, so a student could end up in 4 courses.
- **Without CourseCapacityChanged in A**, capacity can be exceeded. Example: capacity is lowered from 10 to 9 while 9 students are subscribed, which is allowed. If that change commits first, a 10th subscription that read "capacity 10" still appends.
- **Without E**, a retried success comes back as `ALREADY_SUBSCRIBED` and the original outcome is lost.

**Why no wider**

- **CourseRenamed is left out.** Renaming must never conflict with subscribing (COURSE-04). Name uniqueness belongs to the create/rename decisions.
- **Other courses' and other students' events are left out.** A subscription of Alice to Math must not conflict with Bob's subscription to History. Reading all subscriptions would force every subscription in the system to go one at a time.
- **Schedules (Phase 8) are added only for the target course,** through A. The time slots of the student's existing courses are copied into their subscription events. That is safe because COURSE-06 freezes a schedule once a course has subscribers. So the criteria stay fixed and never depend on what was read.
- **Waiting-list events (Phase 10) are added for course C only.**

TEST-01 should prove both sides of this:
- **Conflicts that must happen:** the last seat, and the fourth course.
- **Conflicts that must not happen:** a rename running alongside a subscription, and two different students subscribing to two different courses.

**Open question for you:** a rejection appends nothing. So when a rejected command is retried with the same key, it is decided again and may now succeed. Is that acceptable under IDEM-01 ("returns the original outcome")? Or should the rejection itself be recorded as an event?
