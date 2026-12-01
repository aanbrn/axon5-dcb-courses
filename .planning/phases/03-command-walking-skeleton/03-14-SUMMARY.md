---
phase: 03-command-walking-skeleton
plan: 14
subsystem: testing
tags: [event-catalogue, golden-files, konsist, tag-resolver, jackson, dcb, tdd]

requires:
  - phase: 03-command-walking-skeleton
    provides: "KotlinTagResolver with the context-aware resolve (03-13), the Jackson mapper (03-07), the diagnostics event (03-12)"
provides:
  - "EventCatalogue: the registry of every @Event class"
  - "Golden JSON per event class at version 1, read back by GoldenEventJsonTest"
  - "EventTagsTest: TEST-02 reflection test of the tags of every catalogued event against the D-25 table"
  - "EventsPackageArchitectureTest (D-20) and GoldenFileArchitectureTest (D-23) Konsist rules"
  - "architectureTest inputs for golden files, docs/event-model, docs/catalogues and .planning/REQUIREMENTS.md"
affects: [03-15, 03-22, 03-23, 03-24, event-versioning]

actuals:
  tokens: 21000
  tasks: 2
  commits: 4
plan_head_before: 30075afc32713957d6d659e437957b98434cbe15
plan_head_after: 86dd1d6bf7101b9b74f9957e7da2b698272474bc

tech-stack:
  added: []
  patterns:
    - "Catalogue registry mirrored by a Konsist rule and walked by tests, so a new event cannot skip a tag expectation or a golden file"
    - "Konsist rule logic as pure helper functions with negative-case tests, because the tree itself conforms and cannot show a rule failing"

key-files:
  created:
    - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/EventCatalogue.kt
    - backend/serialization-jackson/src/test/resources/golden/events/CourseCreated-v1.json
    - backend/serialization-jackson/src/test/resources/golden/events/StudentRegistered-v1.json
    - backend/serialization-jackson/src/test/resources/golden/events/StudentSubscribed-v1.json
    - backend/serialization-jackson/src/test/resources/golden/events/StudentUnsubscribed-v1.json
    - backend/serialization-jackson/src/test/resources/golden/events/DecisionRecorded-v1.json
    - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/GoldenEventJsonTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventsPackageArchitectureTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt
  modified:
    - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
    - backend/serialization-jackson/build.gradle.kts

key-decisions:
  - "A numeric event version N requires golden files for versions 1 to N, so an old version's file can never be dropped"
  - "GoldenEventJsonTest reads the event name and version from the @Event annotation, so serialization-jackson gets axon-messaging as a test dependency"

patterns-established:
  - "Golden files are hand-written fixtures of compatibility, never regenerated; a new version adds a file"
  - "A Konsist rule that only the negative case can prove is tested through a pure helper over source text"

requirements-completed: [TEST-02]

duration: 35min
completed: 2026-11-27
status: complete
---

# Phase 3 Plan 14: Event catalogue, golden files and tag reflection Summary

**An `EventCatalogue` registry of the five event classes, golden JSON per class and version that must always deserialise, a TEST-02 reflection test of resolved tags against the D-25 table, and Konsist rules for permissive event types and a golden file per version.**

## Performance

- **Duration:** about 35 min (the full `./gradlew build` took 18 min of it)
- **Completed:** 2026-11-27
- **Tasks:** 2 (both TDD, two commits each)
- **Files modified:** 12 (10 created, 2 modified)

## Accomplishments

- `EventCatalogue.all` lists `CourseCreated`, `StudentRegistered`, `StudentSubscribed`, `StudentUnsubscribed` and `DecisionRecorded`.
- `EventTagsTest` (9 tests) compares the tags `KotlinTagResolver` resolves, through both `resolve(event)` and `resolve(event, null)`, with an explicit D-25 table. It also covers the adjacency, empty and ordering edges of TEST-02: both entity tags on a subscription and an unsubscription, no duplicate key, at least one tag per event, no `decision` tag on a domain event, `DecisionRecorded` resolving only `decision`, and declaration order never changing the set.
- Five golden JSON files at version 1, written by hand from `TestIds`-style IDs. `GoldenEventJsonTest` (5 tests) reads each into its catalogued class and compares it with a hand-built instance, requires a file for the current version of every entry, and fails on an orphan file or on a table row without a file.
- `EventsPackageArchitectureTest` (D-20) walks every class of the events module and rejects any property type outside IDs, `String`, `Int`, `Long`, `Boolean`, lists and sets of these, nullable forms and events-module classes.
- `GoldenFileArchitectureTest` (D-23) requires `golden/events/<Name>-v<n>.json` for every `@Event` class and every version up to the current one, and requires every class in `EventCatalogue.kt` (read through `KotlinCodeView`, so a class name in a comment does not count).
- `courses.architecture-tests` declares golden files, `docs/event-model/**`, `docs/catalogues/**` and `.planning/REQUIREMENTS.md` as inputs of `architectureTest` (T-03-19).

## TDD Gate Compliance

| Task | RED | GREEN |
|------|-----|-------|
| 1 | `923a343` | `0cb6cc4` |
| 2 | `f58f177` | `86dd1d6` |

- **Task 1 RED:** `EventCatalogue` started as an empty list. `GoldenEventJsonTest` failed 3 of 5 (`the catalogue is not empty`, `every golden file reads as its hand-built expected event`, `every row of the expected table has its golden file`) and `EventTagsTest` failed 2 of 9 (`the catalogue is not empty`, `every catalogued event has a sample and an expected tag row`), each on the planned assertion. Semantic assessment: both test classes compiled and executed, and the failures are assertions on the planned behaviour, not setup or compile errors; the remaining tests passed vacuously on the empty catalogue, which is why the non-empty assertion is a test of its own.
- **Task 2 RED:** the rule helpers (`isPermissive`, `missingGoldenFiles`, `unlisted`) were stubs that accept everything. The five negative-case tests failed on their assertions (`the validating kernel types are not permissive in an event`, `a class that is neither ...`, `a missing golden file ... is reported`, `an event class that the catalogue does not name is reported`, `a class name in a comment ... does not count as listed`); the tree-scanning tests passed, as expected, because the tree already conforms. Semantic assessment: valid RED for the rule logic.
- No REFACTOR commit was needed. The RED evidence was inspected by hand from the Gradle test output; `workflow.tdd_mode` machine classification (`gsd check tdd-red-evidence`) was not run because this plan is `type: execute` with `tdd="true"` tasks.

## Task Commits

1. **Task 1: catalogue, golden files, tag reflection** - `923a343` (test), `0cb6cc4` (feat)
2. **Task 2: permissive event types and golden-file rule** - `f58f177` (test), `86dd1d6` (feat)

## Verification

- `:serialization-jackson:test --tests '*GoldenEventJsonTest*'`: 5 tests, 0 skipped, 0 failures.
- `:command-service:test --tests '*EventTagsTest*'`: 9 tests, 0 skipped, 0 failures.
- `:tooling:architecture:architectureTest --rerun`: `EventsPackageArchitectureTest` 5 tests and `GoldenFileArchitectureTest` 6 tests, 0 skipped, 0 failures.
- `mise x -- ./gradlew build`: BUILD SUCCESSFUL (all suites, spotless, detekt, architecture rules).
- Acceptance criteria: five `*-v1.json` files, one `DecisionRecorded::class` line in the catalogue, `golden` and `REQUIREMENTS.md` both present in the architecture-tests convention.

## Decisions Made

- A numeric `@Event` version N requires the golden files of versions 1 to N, not only the current one. The plan asks for "a golden file per event class and version"; keeping the files of earlier versions is the point of D-23, so a deletion fails the rule.
- The Konsist rules keep their decision logic in pure helper functions and prove the failing case through them, because the real tree conforms and so cannot demonstrate a rule that fails.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] `serialization-jackson` needs `axon-messaging` on its test classpath**
- **Found during:** Task 1
- **Issue:** the plan wants `GoldenEventJsonTest` to require "exactly one golden file per version" of each catalogue entry, which needs the `@Event` name and version. The contracts carry Axon as `compileOnly` (D-04), so the annotation class was not on the test classpath of `serialization-jackson`, and without it Java reflection silently drops the annotation.
- **Fix:** added `testImplementation(libs.axon.messaging)` to `backend/serialization-jackson/build.gradle.kts`, with a comment. The file is not in the plan's `files_modified`; it is a test-only dependency and no consumer receives it.
- **Files modified:** `backend/serialization-jackson/build.gradle.kts`
- **Commit:** `923a343`

**Total deviations:** 1 auto-fixed (1 blocking). **Impact:** one test-scope dependency line, no change in behaviour or API.

## Issues Encountered

None. The 452 detekt "compiler errors found during analysis" message in the build output is not from this plan's files and did not fail the build.

## Known Stubs

None.

## Threat Flags

None. The plan adds tests and build inputs only; no endpoint, auth path or schema at a trust boundary.

## Next Phase Readiness

Plans 03-22, 03-23 and 03-24 can read `docs/event-model`, `docs/catalogues` and `.planning/REQUIREMENTS.md` from their rules without a stale-cache risk. A new event now needs a catalogue entry, a tag row in `EventTagsTest`, an expected row and a golden file in `GoldenEventJsonTest`, or one of the tests or rules fails.

## Self-Check: PASSED

All created files exist and the four task commits (`923a343`, `0cb6cc4`, `f58f177`, `86dd1d6`) are ancestors of HEAD.
