---
phase: 03-command-walking-skeleton
plan: 08
subsystem: command-service
tags: [create-course, dcb, composite-entity-id, forced-entity-creator, course-name-tag, nfkc, kotlin]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-02: CommandServiceFixture, shouldHaveAppended, Tags.COURSE_NAME; plan 03-03: CourseName.normalized, Capacity"
provides:
  - "CourseCreated with normalizedName tagged course-name (D-21, D-25), every call site migrated"
  - "CreateCourse, CreateCourseResult (Created, Rejected) and CreateCourseRejection (course-already-exists, course-name-taken)"
  - "Create-course slice: NewCourseKey, NewCourseKeyResolver, CourseCreationDecision, CreateCourseHandler"
  - "CreateCourseTest: eight given-when-then specifications tagged COURSE-01, COURSE-02, IDEM-02"
  - "Settlement of RESEARCH Open Question 1: a composite entity ID works through @InjectEntity(idResolver = ...)"
affects: [03-10, 03-11, 03-12, 03-13]

plan_head_before: 7e506680967b8a7d5c0aa626ad9c8c140d5ac927
plan_head_after: f3de3c1bb19e35eba8ff5c3e387068fb5cb04886

actuals:
  tokens: 9200
  tasks: 2
  commits: 3

tech-stack:
  added: []
  patterns:
    - "A decision guarding two rules uses a composite entity ID (an ordinary data class) and an either-of-two-tags criteria"
    - "The key is built by an EntityIdResolver named on @InjectEntity(idResolver = ...); the resolver has a no-argument constructor and reads the command payload"
    - "Check order in a handler is a straight when, so the rejection code of a repeated command is stable (D-16)"

key-files:
  created:
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CreateCourse.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseTest.kt
  modified:
    - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CapacityHarness.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ConditionalAppendIntegrationTest.kt
    - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
    - docs/upstream/0014-entity-creator-without-events.md

key-decisions:
  - "The composite key is `NewCourseKey(courseId, normalizedName)`, an ordinary data class, and the entity is registered with it as id type; the resolver is named on the handler parameter, so no entity-level resolver definition is needed (Open Question 1)"
  - "`CourseCreationDecision` has one forced creator that takes the key through `@InjectEntityId`; the UP-0014 comment sits above `@EventSourced` and the slice is listed in the workaround section of UP-0014"
  - "The decision sets `courseExists` and `nameTaken` independently in one handler, so an event that matches both (same course, same name) leaves the ID rule to win, as D-16 requires"

patterns-established:
  - "Composite-ID decision: `@EventSourced(idType = Key::class)` + `@ForcedEntityCreator constructor(@InjectEntityId key: Key)` + `@EventCriteriaBuilder fun criteria(key: Key)` + `@InjectEntity(idResolver = KeyResolver::class)` (plan 03-12 copies this for the subscription key)"

requirements-completed: [COURSE-01, COURSE-02, IDEM-02, TEST-01]

coverage:
  - id: D1
    description: "CourseCreated carries name and normalizedName; normalizedName carries the course-name tag next to the course tag, and the shape round trips through the shared Jackson mapper"
    requirement: COURSE-02
    verification:
      - kind: unit
        ref: "backend/command-service KotlinTagResolverTest#a course creation is tagged with its course and its normalised name; backend/serialization-jackson JsonRoundTripTest"
        status: pass
    human_judgment: false
  - id: D2
    description: "An admin creates a course with a client-generated ID, name and capacity; the result is Created and one CourseCreated tagged course and course-name is appended"
    requirement: COURSE-01
    verification:
      - kind: unit
        ref: "backend/command-service CreateCourseTest#a course is created and the event is tagged with the course and its normalised name"
        status: pass
    human_judgment: false
  - id: D3
    description: "A normalised name another course holds is rejected as course-name-taken with nothing appended, for case, white-space and NFKC full-width variants; any valid name is accepted when no course exists"
    requirement: COURSE-02
    verification:
      - kind: unit
        ref: "backend/command-service CreateCourseTest (three COURSE-02 tests plus the empty-store test)"
        status: pass
    human_judgment: false
  - id: D4
    description: "An existing course ID is rejected as course-already-exists before the name rule, with the same name and with another name"
    requirement: IDEM-02
    verification:
      - kind: unit
        ref: "backend/command-service CreateCourseTest (two IDEM-02 tests)"
        status: pass
    human_judgment: false
  - id: D5
    description: "The boundary of the decision is the events of the course ID or the normalised name, restricted to CourseCreated; a course of another name is outside it"
    requirement: COURSE-01
    verification:
      - kind: unit
        ref: "backend/command-service CreateCourseTest#the decision sources the events of the course ID and of the normalised name; #a course is created while a course of another name exists"
        status: pass
    human_judgment: false
  - id: D6
    description: "Concurrent creations of one name on Axon Server yield exactly one course"
    requirement: COURSE-02
    verification: []
    human_judgment: true
    rationale: "The concurrent proof on Axon Server is plan 03-11; this plan proves the decision on the in-memory fixture only (T-03-35 concurrency half)"

duration: 25min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 8: Create course Summary

**`CourseCreated` now records the normalised name under the `course-name` tag, and create-course is a DCB decision over a composite `NewCourseKey` (course ID plus normalised name) that rejects an existing ID before a taken name, specified by eight given-when-then tests.**

## Performance

- **Duration:** 25 min
- **Completed:** 2026-11-26
- **Tasks:** 2 (task 2 as RED, GREEN)
- **Files modified:** 12 (3 created, 9 modified)

## Accomplishments

- `CourseCreated(courseId, name, normalizedName, capacity)` with `@EventTag(Tags.COURSE)` and `@EventTag(Tags.COURSE_NAME)`; the seven files that constructed the old shape were migrated in one compile-atomic commit, and the unit, integration (real Axon Server) and serialization tests pass.
- `CreateCourse` contract with `Created` and `Rejected(code)` and the stable codes `course-already-exists` and `course-name-taken` (D-17).
- Create-course slice in the style of plan 03-01 (D-26): the entity boundary is "the events that touched this ID or this normalised name", expressed as `EventCriteria.either` of two tag criteria, each restricted to `CourseCreated`.
- RESEARCH Open Question 1 is settled for every later slice: a composite entity ID registered with `EventSourcedEntityModule.autodetected(Key::class.java, Entity::class.java)` and an `EntityIdResolver` named by `@InjectEntity(idResolver = ...)` works without any entity-level resolver definition, in the fixture. The forced creator with `@InjectEntityId` receives the composite key.
- `CreateCourseTest`: eight prose-named tests tagged `COURSE-01` (3), `COURSE-02` (4, one test carries both tags) and `IDEM-02` (2); a full `./gradlew build` is green.

## TDD Gate Compliance

- **RED** `5f3c1a4` (`test(03-08)`): `CreateCourseTest` with a skeleton handler that creates every course, so the specification compiles. 5 of 8 tests fail. `gsd_run check tdd-red-evidence` returned `RED_EVIDENCE_OK` (`target_test_failed`) for the target `an existing course ID is rejected before the name rule is checked()`. Semantic assessment: the target ran and failed on the planned behaviour, the skeleton returned `Created` where `Rejected(course-already-exists)` was expected (the fixture reports the mismatch as a `ConversionException` of the result payload); the boundary-criteria test failed on an assertion over an empty criteria list. The three tests that pass against the skeleton (creation, empty store, other-name boundary) describe behaviour the skeleton also has.
- **GREEN** `f3de3c1` (`feat(03-08)`): real decision, resolver and registration; 8 of 8 pass.
- **REFACTOR:** none needed.
- Task 1 is `type="auto"` without `tdd`, so it has a single `feat` commit `13b335f`.

## Task Commits

1. **Task 1: CourseCreated records the uniqueness key, every call site migrated** - `13b335f` (feat)
2. **Task 2: create-course contract, decision and decision tests** - `5f3c1a4` (test, RED), `f3de3c1` (feat, GREEN)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Decisions Made

- Composite key as an ordinary data class `NewCourseKey`; the resolver sits on the handler parameter (see key-decisions).
- The resolver reads `message.payload()` as `CreateCourse` and throws `EntityIdResolutionException` otherwise. It relies on the payload being the deserialised command, as `AnnotationBasedEntityIdResolver` does. Plan 03-10 (Spring shell) and 03-11 (Axon Server) must confirm it with commands that arrive from Axon Server.
- `DecisionCaptureEngineTest` now stubs both tags on its tagged course event, so it describes the real stored shape.

## Deviations from Plan

None - plan executed exactly as written. Two notes that are not deviations:

- The plan's RED step needed a compiling skeleton, so the RED commit holds the `CreateCourse` contract, a skeleton `CreateCourseHandler` and its registration next to the test; the GREEN commit replaces the skeleton.
- The plan allowed a fallback to `@EventSourced(entityIdResolverDefinition = ...)` if `@InjectEntity(idResolver = ...)` could not instantiate the resolver; it did on the first run, so the fallback was not needed.

## Issues Encountered

None. The full build took 13 minutes because three executors share the machine.

## Known Stubs

None.

## Threat Flags

None. T-03-35 is mitigated for the decision (criteria on both tags restricted to `CourseCreated`, asserted by containment; precedence and variant-name tests); its concurrency half is proven by plan 03-11.

## Next Phase Readiness

Ready for plan 03-11 (concurrent creations of one name) and plan 03-12 (subscribe and unsubscribe copy the composite-ID pattern). `CapacityHarness` is still in place for 03-11 to retire.

## Self-Check: PASSED

- Created files exist: `CreateCourse.kt`, `CreateCourseSlice.kt`, `CreateCourseTest.kt` (FOUND).
- Commits `13b335f`, `5f3c1a4`, `f3de3c1` are ancestors of HEAD.
- Acceptance criteria: `Tags.COURSE_NAME` in CourseEvents 1, `normalizedName` 2, `normalised name` in KotlinTagResolverTest 1; `course-name-taken` 1, `Tags.COURSE_NAME` in the slice 1, `CourseCreationDecision` in SliceRegistrations 2, COURSE-0x tags 7, `UPSTREAM: UP-0014` 1, UP-0014 bullet 1; `CreateCourseTest` reports `tests="8" skipped="0" failures="0"`.
- Plan verification: `mise x -- ./gradlew build` BUILD SUCCESSFUL.
