---
phase: 03-command-walking-skeleton
plan: 12
subsystem: command-service
tags: [subscribe-student, unsubscribe-student, dcb, composite-entity-id, forced-entity-creator, either-criteria, and-criteria, kotlin]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-02: CommandServiceFixture, shouldHaveAppended; plan 03-08: composite-ID decision pattern (data-class key, EntityIdResolver named on @InjectEntity, forced creator with @InjectEntityId)"
provides:
  - "SubscribeStudent as a StateChangingCommand with SubscribeRejection codes in D-16 order (student-not-found, course-not-found, already-subscribed, student-course-limit-reached, course-full)"
  - "StudentUnsubscribed event (D-25), tagged course and student"
  - "Subscribe slice: MAX_COURSES_PER_STUDENT, SubscriptionId, SubscriptionIdResolver, SubscriptionDecision (course axis OR student axis), SubscribeStudentHandler"
  - "UnsubscribeStudent, UnsubscribeResult and UnsubscribeRejection.NOT_SUBSCRIBED"
  - "Unsubscribe slice: EnrolmentKey, EnrolmentKeyResolver, EnrolmentDecision (narrow AND criterion), UnsubscribeStudentHandler"
  - "SubscribeStudentTest (20 tests) and UnsubscribeStudentTest (8 tests)"
affects: [03-10, 03-11, 03-13, 03-17, 03-22]

plan_head_before: edcc3c0336219e9fb5f4ca770799b85aed1ff586
plan_head_after: f3c8095a213f9967922c04de106f8f9b6428ee29

actuals:
  tokens: 14400
  tasks: 2
  commits: 4

tech-stack:
  added: []
  patterns:
    - "A multi-entity DCB decision uses an either-of-two-axes criteria: course=<id> restricted to course facts and subscriptions, OR student=<id> restricted to registration and subscriptions; counts are exact integers folded per axis"
    - "The narrowest boundary is one criterion with both tags (AND), restricted to the two subscription events, so the decision conflicts only with a change of its own pair"
    - "Each slice owns its key type and resolver and imports nothing from another slice (D-26), even when two keys look alike"
    - "Rejection order is a straight when in the handler (D-16); an unknown entity under unsubscribe falls under not-subscribed (D-18)"

key-files:
  created:
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentSlice.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentTest.kt
  modified:
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt
    - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt
    - docs/upstream/0014-entity-creator-without-events.md
    - .planning/REQUIREMENTS.md

key-decisions:
  - "The subscribe decision holds exact counts per axis (seatsTaken on the course axis, coursesHeld on the student axis) and an alreadySubscribed flag set when an event matches both axes; no derived or cached quantity exists"
  - "The unsubscribe decision reads no course or student fact at all: unknown entities have no subscription events of the pair, so they answer not-subscribed by D-18 and the boundary stays as narrow as possible"
  - "StudentUnsubscribed and SubscribeStudent's StateChangingCommand marker landed with the RED commit of task 1, because the specification needs them to compile"

patterns-established:
  - "Two-axis DCB decision: EventCriteria.either of a course criterion and a student criterion, each restricted to the event types it folds"
  - "Narrow pair decision: EventCriteria.havingTags(courseTag, studentTag).andBeingOneOfTypes(...)"

requirements-completed: [SUBS-01, SUBS-02, SUBS-03, SUBS-05, SUBS-06, STUD-02, COURSE-07, TEST-01]

coverage:
  - id: D1
    description: "A registered student subscribes to an existing course with a free seat: Subscribed and one StudentSubscribed tagged course and student"
    requirement: SUBS-01
    verification:
      - kind: unit
        ref: "backend/command-service SubscribeStudentTest#a registered student subscribes to an existing course with a free seat and the event is tagged with both"
        status: pass
    human_judgment: false
  - id: D2
    description: "A student who already holds a seat is rejected as already-subscribed; after unsubscribing the student can subscribe again"
    requirement: SUBS-02
    verification:
      - kind: unit
        ref: "backend/command-service SubscribeStudentTest (two SUBS-02 tests plus the precedence test)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The per-student limit is the domain constant MAX_COURSES_PER_STUDENT = 3: two courses subscribe, three are rejected as student-course-limit-reached, three with one given up subscribe"
    requirement: SUBS-03
    verification:
      - kind: unit
        ref: "backend/command-service SubscribeStudentTest (three SUBS-03 tests plus the limit-before-full precedence test)"
        status: pass
    human_judgment: false
  - id: D4
    description: "A full course is rejected as course-full, a course with capacity minus one accepts, and for capacity 1..10 and 0..capacity taken seats the result is Subscribed exactly when seats remain"
    requirement: SUBS-05
    verification:
      - kind: unit
        ref: "backend/command-service SubscribeStudentTest#a course whose seats are all taken is rejected as full; #a course of any capacity from one to ten accepts a student exactly while seats remain"
        status: pass
    human_judgment: false
  - id: D5
    description: "A subscribed student unsubscribes over the narrow pair boundary; anything else, including unknown students and courses, is not-subscribed; a freed seat can be taken again"
    requirement: SUBS-06
    verification:
      - kind: unit
        ref: "backend/command-service UnsubscribeStudentTest (8 tests) and SubscribeStudentTest#a seat that was given up is free again"
        status: pass
    human_judgment: false
  - id: D6
    description: "An unknown student is rejected as student-not-found before any other rule"
    requirement: STUD-02
    verification:
      - kind: unit
        ref: "backend/command-service SubscribeStudentTest (three STUD-02 tests)"
        status: pass
    human_judgment: false
  - id: D7
    description: "An unknown course is rejected as course-not-found right after the student check"
    requirement: COURSE-07
    verification:
      - kind: unit
        ref: "backend/command-service SubscribeStudentTest (two COURSE-07 tests)"
        status: pass
    human_judgment: false
  - id: D8
    description: "The subscribe boundary is the course axis OR the student axis and the unsubscribe boundary is the AND of both tags; events of other courses and students stay outside, asserted through the decision record"
    requirement: TEST-01
    verification:
      - kind: unit
        ref: "backend/command-service SubscribeStudentTest#subscriptions of other students to other courses are outside the boundary; UnsubscribeStudentTest#subscriptions of the same student to other courses and of other students to the same course are outside"
        status: pass
    human_judgment: false
  - id: D9
    description: "40-way concurrent subscription race and the narrow-boundary proof on Axon Server"
    requirement: SUBS-05
    verification: []
    human_judgment: true
    rationale: "The concurrency proof on Axon Server is plan 03-17; this plan proves the decisions on the in-memory fixture only (T-03-13 concurrency half)"

duration: 33min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 12: Subscribe and unsubscribe Summary

**Subscribe is one DCB decision over a course axis OR a student axis that rejects in the fixed D-16 order with `MAX_COURSES_PER_STUDENT = 3` as a domain constant, and unsubscribe is the narrow AND-of-both-tags decision where an unknown pair is `not-subscribed`, specified by 28 given-when-then tests.**

## Performance

- **Duration:** 33 min
- **Started:** 2026-11-26T09:55:00Z (approximate; the start time was not captured at spawn)
- **Completed:** 2026-11-26T10:30:00Z
- **Tasks:** 2 (both TDD: RED, GREEN)
- **Files modified:** 10 (5 created, 5 modified)

## Accomplishments

- `SubscribeStudent` now implements `StateChangingCommand<SubscribeResult>` and `SubscribeRejection` carries the five stable codes with the requirement each rule names in its KDoc (STUD-02, COURSE-07, SUBS-02, SUBS-03, SUBS-05); the catalogue of plan 03-22 reads the rules from there. `StudentUnsubscribed` joins the events (D-25).
- Subscribe slice (D-26): `SubscriptionDecision` sources `EventCriteria.either(course=<id> restricted to CourseCreated/StudentSubscribed/StudentUnsubscribed, student=<id> restricted to StudentRegistered/StudentSubscribed/StudentUnsubscribed)` and folds exact integer counts per axis, an `alreadySubscribed` flag and the existence facts. The handler is a straight `when` in D-16 order, no `!!`.
- Unsubscribe slice (D-26, D-18): `EnrolmentDecision` sources one criterion with both tags restricted to the two subscription events and folds a single `subscribed` flag; it has its own key type and imports nothing from the subscribe slice.
- Both forced creators carry the `UPSTREAM: UP-0014` marker and are listed in the workaround section of `docs/upstream/0014-entity-creator-without-events.md` (the record's `updated` date already read 2026-11-26).
- `SubscribeStudentTest` has 20 tests: success with exact tags, capacity edges, the existence rules, already-subscribed, limit edges, every adjacent rule pair for precedence, a capacity property (capacity 1..10, taken 0..capacity) through the fixture, and the boundary through the decision record. `UnsubscribeStudentTest` has 8 tests, all tagged SUBS-06 only.

## TDD Gate Compliance

- **Task 1 RED** `479df88` (`test(03-12)`): `SubscribeStudentTest` with a skeleton slice that subscribes every student. 14 of 20 fail. `gsd_run check tdd-red-evidence` returned `RED_EVIDENCE_OK` (`target_test_failed`) for the target `a course whose seats are all taken is rejected as full()`. Semantic assessment: the target ran and failed on the planned behaviour, the skeleton returned `Subscribed` where `Rejected(course-full)` was expected (the fixture reports the mismatch as a `ConversionException` of the result payload, as in plan 03-08); the criteria test failed on an assertion over the skeleton's single-axis criteria. The six tests that pass against the skeleton describe behaviour the skeleton also has (the happy paths).
- **Task 1 GREEN** `ead2f46` (`feat(03-12)`): real decision, resolver and handler; 20 of 20 pass.
- **Task 2 RED** `c664d6f` (`test(03-12)`): `UnsubscribeStudentTest` with a skeleton that unsubscribes everyone. 6 of 8 fail. `RED_EVIDENCE_OK` for the target `a student who never subscribed is not subscribed and nothing is appended()`; same semantic assessment (skeleton returned `Unsubscribed` where `Rejected(not-subscribed)` was expected; the boundary test failed on the skeleton's course-only criteria). The two passing tests are the happy path and the resubscribe path.
- **Task 2 GREEN** `f3c8095` (`feat(03-12)`): real decision; 8 of 8 pass.
- **REFACTOR:** none needed.

## Task Commits

1. **Task 1: A student subscribes** - `479df88` (test, RED), `ead2f46` (feat, GREEN)
2. **Task 2: A student unsubscribes** - `c664d6f` (test, RED), `f3c8095` (feat, GREEN)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `backend/contracts/commands/.../SubscribeStudent.kt` - the command is a `StateChangingCommand`; `SubscribeRejection` codes
- `backend/contracts/commands/.../UnsubscribeStudent.kt` - command, sealed result, `NOT_SUBSCRIBED`
- `backend/contracts/events/.../CourseEvents.kt` - `StudentUnsubscribed`
- `backend/command-service/.../slice/subscribe/SubscribeStudentSlice.kt` - two-axis decision model, resolver, handler
- `backend/command-service/.../slice/unsubscribe/UnsubscribeStudentSlice.kt` - narrow pair decision model, resolver, handler
- `backend/command-service/src/testFixtures/.../SliceRegistrations.kt` - both entities and handler modules registered
- `backend/command-service/src/test/.../SubscribeStudentTest.kt`, `UnsubscribeStudentTest.kt` - the specifications
- `docs/upstream/0014-entity-creator-without-events.md` - two workaround bullets
- `.planning/REQUIREMENTS.md` - SUBS-01, SUBS-02, SUBS-03, SUBS-06, STUD-02, COURSE-07 marked complete (SUBS-05 and TEST-01 stay open: sibling plans declare them and have no SUMMARY yet)

## Decisions Made

- Exact counts per axis and no derived quantity (see key-decisions); the capacity rule compares `seatsTaken >= capacity`, the limit rule `coursesHeld >= MAX_COURSES_PER_STUDENT`.
- The unsubscribe decision reads no existence facts, as the plan states; the not-subscribed answer for unknown entities is documented in the KDoc of the decision and of `UnsubscribeRejection`.
- The freed-seat cases of `SubscribeStudentTest` carry SUBS-06 next to SUBS-05 or SUBS-03, because they prove that rule; the unsubscribe tests carry SUBS-06 only (TEST-15).

## Deviations from Plan

None - plan executed exactly as written. Two notes that are not deviations:

- The RED commits hold the contracts, a skeleton slice and its registration next to the tests, because the specification cannot compile without them (the same shape as plan 03-08). The GREEN commits replace the skeletons.
- `mise x -- ./gradlew build` is not green in this worktree alone; see Issues Encountered.

## Issues Encountered

**Cross-plan dependency with 03-11 (expected, not a defect of this plan).** Registering the real `SubscribeStudentHandler` in `registerCommandSlices()` makes every test that also registers the Phase 2 `CapacityHarness` fail at startup with `DuplicateCommandHandlerSubscriptionException: Duplicate subscription for command [courses.SubscribeStudent]`. In this worktree that is `DecisionCaptureTest` (6 unit tests), `DecisionCaptureIntegrationTest` (1) and `AxonServerSerializationIntegrationTest` (1); `./gradlew build --continue` shows no other failure (detekt, spotless, architecture tests, the 28 new tests, `RegisterStudentIntegrationTest` and `ConditionalAppendIntegrationTest` pass). Plan 03-11 runs in the same wave, retires `CapacityHarness` and migrates exactly these three classes to real create-course decisions, so the merged tree should have no second handler. Plan 03-11 does not declare 03-12 in `depends_on` and this plan does not declare 03-11; the orchestrator should run `mise x -- ./gradlew build` after merging both and treat a duplicate-subscription failure there as a merge-order problem. I did not touch the files of 03-11.

Also: the `DecisionCaptureTest` classes send `SubscribeStudent` without an idempotency key. If the key mechanism rejects a keyless `StateChangingCommand`, 03-11's migration to `CreateCourse` must send keys; this plan's tests all send one.

## Known Stubs

None.

## Threat Flags

None. T-03-13 is mitigated for the decisions (criteria restricted to exactly the folded types, asserted by containment, boundary tests and the freed-seat and limit cases); its concurrency half is plan 03-17.

## Next Phase Readiness

Ready for plan 03-17 (the 40-way race and the narrow-boundary proof on Axon Server) and plan 03-22 (rejection-code catalogue). Both slices are registered in `SliceRegistrations`; plan 03-10 must discover them in the Spring shell by their `@EventSourced` and `@Component` stereotypes. Merge with 03-11 before the next full build.

## Self-Check: PASSED

- Created files exist: `UnsubscribeStudent.kt`, `SubscribeStudentSlice.kt`, `UnsubscribeStudentSlice.kt`, `SubscribeStudentTest.kt`, `UnsubscribeStudentTest.kt` (FOUND).
- Commits `479df88`, `ead2f46`, `c664d6f`, `f3c8095` are ancestors of HEAD.
- Acceptance criteria, task 1: `SubscribeRejection` in `SubscribeStudent.kt` 1+, `StudentUnsubscribed` in `CourseEvents.kt` 1+, `MAX_COURSES_PER_STUDENT = 3` 1, `!!` 0, STUD-02 tags 3, COURSE-07 tags 2, `UPSTREAM: UP-0014` 1, UP-0014 bullet 1, `SubscribeStudentTest` `tests="20" skipped="0" failures="0"`.
- Acceptance criteria, task 2: `not-subscribed` in `UnsubscribeStudent.kt` 1, `slice.subscribe` in the unsubscribe slice 0, SUBS-06 tags 8, distinct requirement tags 1, `UPSTREAM: UP-0014` 1, UP-0014 bullet 1, `UnsubscribeStudentTest` `tests="8" skipped="0" failures="0"`.
- Plan verification: `SubscribeStudentTest` and `UnsubscribeStudentTest` green. `mise x -- ./gradlew build` is NOT green in this worktree because of the duplicate handler with plan 03-11's pending harness retirement (see Issues Encountered).
