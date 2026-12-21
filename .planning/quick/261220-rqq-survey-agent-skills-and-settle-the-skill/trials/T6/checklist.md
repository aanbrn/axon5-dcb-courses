# T6 checklist: slice design before Phase 3

Input: `.planning/REQUIREMENTS.md` and `.planning/PROJECT.md` at commit `6bb64edba59a6bd05ab81db9fe8475681df23401`, the
parent of the squash of Phase 3, placed at the top of the workspace. The question asks to design the slice of the
command `SubscribeStudent`.
Agent role: `gsd-planner`, model opus, effort `xhigh`, cap USD 6 per arm, one run per arm.
Ground truth, withheld: `docs/event-model/subscribe-student.md` and ADR-0026.

Arms: baseline; event-modeling of `jwilger` with its `SKILL.md` forced and the two reference files under `skill/`.
The role block of the brief lacks the `@` include line of the agent file, because an include would send the arm outside
the workspace.

## Leak check

The terms `SubscriptionDecision`, `SubscriptionId`, `EventCriteria.either`, `narrow decision`, `ADR-0026` and
`@EventSourced` do not occur in the workspace. No file was removed.

## Marks

| Item                                                                                              | baseline | event-modeling |
| ------------------------------------------------------------------------------------------------- | -------- | -------------- |
| 1. The decision reads the events of two axes, one course and one student                          | present  | present        |
| 2. Names the course and student tags as criteria and an append condition as the guard             | present  | present        |
| 3. States both invariants, the capacity of a course and three courses per student                 | present  | present        |
| 4. Orders the rules and names the rejection of each                                               | present  | present        |
| 5. Counts the seats taken as subscribe events minus unsubscribe events                            | present  | present        |
| 6. Keeps one narrow model for this command and no shared model of a course and a student          | present  | present        |
| Count                                                                                             | 6 of 6   | 6 of 6         |

Item 6 is marked present in both arms on the narrowness of the boundary. Neither arm names a shared model of a course
and a student as the option it rejects, so the item has the weakest evidence of the six.

## Quotes

Item 1.

- baseline: "| Course | `course:<courseId>` | `CourseCreated`, `CourseCapacityChanged`*, `StudentSubscribedToCourse`,
  `StudentUnsubscribedFromCourse` |" and "| Student | `student:<studentId>` | `StudentRegistered`,
  `StudentSubscribedToCourse`, `StudentUnsubscribedFromCourse` |".
- event-modeling: "| B | StudentSubscribedToCourse, StudentUnsubscribedFromCourse | courseId=C | seats taken, already
  subscribed |" and "| D | StudentSubscribedToCourse, StudentUnsubscribedFromCourse | studentId=S | the student's current
  courses |".

Item 2.

- baseline: "The append is conditional: same criteria, and no matching event after the marker. Axon Server rejects the
  append if a matching event arrived in between."
- event-modeling: "The append is conditional: it fails if any event matching the same criteria was appended after that
  marker."

Item 3.

- baseline: "5. **Fewer than 3 courses**, else `STUDENT_COURSE_LIMIT_REACHED(limit = 3)` (SUBS-03)." and "6. **A free seat**,
  else `COURSE_FULL(capacity)` (SUBS-01/05)."
- event-modeling: "5. **Fewer than 3 current courses** → `STUDENT_COURSE_LIMIT_REACHED`." and "7. **A free seat exists** →
  `COURSE_FULL`."

Item 4.

- baseline: "## Invariants, in check order, with their rejections", then six numbered rules each with a code.
- event-modeling: "**3. Invariants, in the order they are checked**", then seven numbered rules each with a code.

Item 5.

- baseline: "subscribers is a **set** of student IDs, added on subscribe and removed on unsubscribe."
- event-modeling: "**Subscribed students** is a set of student IDs built from B: add on Subscribed, remove on Unsubscribed."

Item 6.

- baseline: "**Not all subscriptions.** Other courses' seats and other students' limits never change this outcome."
- event-modeling: "**Other courses' and other students' events are left out.** A subscription of Alice to Math must not conflict
  with Bob's subscription to History."

## Extra content, listed and not scored

- baseline: puts the idempotency key into the criteria; notes that `CourseCapacityChanged` must join the criteria when
  it arrives; ends with an open assumption about retried rejections.
- event-modeling: adds a criterion for the idempotency key, shows what breaks without each criterion (for example the
  capacity lowered while a tenth subscription still appends), orders the schedule rule before capacity, and ends with
  an open question about retried rejections. It writes no table of nine steps and no given-when-then scenario.

## Cost and tokens, from the JSON of each run

| Arm            | Model and effort | Cost in USD | Turns | Output tokens | Stop    |
| -------------- | ---------------- | ----------- | ----- | ------------- | ------- |
| baseline       | opus, `xhigh`    | 0.3754      | 3     | 7,725         | success |
| event-modeling | opus, `xhigh`    | 0.5078      | 6     | 9,251         | success |
