---
phase: 03-command-walking-skeleton
plan: 15
subsystem: testing
tags: [konsist, architecture-tests, slices, dcb, command-contract, diagnostics, suppress]

# Dependency graph
requires:
  - phase: 03-command-walking-skeleton
    provides: "the four decision slices (03-07), decision capture and retry packages (03-12), the idempotency package (03-13)"
provides:
  - "Command-service scopes in ArchitectureScopes: COMMAND_SERVICE_ROOT, SLICE_PACKAGE, DIAGNOSTICS_PACKAGE, CROSS_CUTTING_PACKAGES, commandServiceProduction()"
  - "SliceArchitectureTest: slice isolation, no cross-cutting code in a slice, one decision model per slice, own-slice injection, one-way module dependencies"
  - "CommandContractArchitectureTest: StateChangingCommand on every @Command, sealed result shape, rejection tables beside their command"
  - "DiagnosticsIsolationArchitectureTest: Tags.DECISION only on diagnostics events, and only that tag there"
  - "SuppressReasonArchitectureTest: a reason comment on every @Suppress of the backend and tooling sources"
affects: [03-14, 03-16, every later slice, every later plan that adds a @Suppress]

actuals:
  tokens: 7300
  tasks: 2
  commits: 4

tech-stack:
  added: []
  patterns:
    - "Konsist rules fail with a message that names the offending class, file or line"
    - "A rule over source text reads the masked view of KotlinCodeView, so comments and literals never read as code"

key-files:
  created:
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CommandContractArchitectureTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/DiagnosticsIsolationArchitectureTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt
  modified:
    - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
    - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt

key-decisions:
  - "A reason for @Suppress is a // comment on the line where the annotation closes or a // comment line directly above it; KDoc and block comments do not count, and the rule reads KotlinCodeView's masked text"
  - "Slice membership is the first package segment below command.slice; the root slice package (eventName) belongs to no slice and is shared"
  - "Command-contract rules cover every source set of the contracts-commands module; a Konsist parent name carries its type arguments, so StateChangingCommand<R> is matched by the name before the angle bracket"

patterns-established:
  - "Group-level rules (one model per slice) use a violation list with a non-empty guard; per-declaration rules use assertTrue(strict = true) with addFailureReason"

requirements-completed: [TEST-06]

coverage:
  - id: D1
    description: "Slice rules: slices never import each other or the capture, retry and idempotency packages, hold exactly one @EventSourced model, and every handler injects a model of its own slice; the service imports no tooling and the contracts import nothing of the service"
    requirement: "TEST-06"
    verification:
      - kind: unit
        ref: "tooling/architecture SliceArchitectureTest (6 tests, 0 failures) plus the fixture runs F1, F2, F3, F6, F7, F8"
        status: pass
    human_judgment: false
  - id: D2
    description: "Command-contract rules: StateChangingCommand on every @Command, sealed *Result with one data object and one Rejected(code) implementing Rejection, rejection tables beside their command"
    requirement: "TEST-06"
    verification:
      - kind: unit
        ref: "tooling/architecture CommandContractArchitectureTest plus the fixture runs F4, F9, F10"
        status: pass
    human_judgment: false
  - id: D3
    description: "Diagnostics isolation: Tags.DECISION only on diagnostics events, exactly one tag per diagnostics event"
    requirement: "TEST-06"
    verification:
      - kind: unit
        ref: "tooling/architecture DiagnosticsIsolationArchitectureTest plus the fixture runs F5, F11"
        status: pass
    human_judgment: false
  - id: D4
    description: "A reason comment on every @Suppress of the backend and tooling sources"
    requirement: "TEST-06"
    verification:
      - kind: unit
        ref: "tooling/architecture SuppressReasonArchitectureTest (RED on TypedId.kt:74 and Doctor.kt:25, GREEN after the fix)"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew build (BUILD SUCCESSFUL)"
        status: pass
    human_judgment: false

# Metrics
duration: 32min
completed: 2026-11-27
status: complete
plan_head_before: 30075afc32713957d6d659e437957b98434cbe15
plan_head_after: 7aa59ca8e21a8f6f6bee66dfbbfb62d76410898f
---

# Phase 3 Plan 15: Architecture rules for slices, command contracts, diagnostics and suppressions Summary

**Konsist rules now fail the build when a slice imports another slice or any capture, retry or idempotency code, when a command or result strays from the StateChangingCommand and sealed-result shape, when the `decision` tag leaves the diagnostics events, or when a `@Suppress` has no reason comment, each with a message that names the offender.**

## Performance

- **Duration:** 32 min
- **Started:** 2026-11-27T08:27:45Z
- **Completed:** 2026-11-27T09:00:03Z
- **Tasks:** 2
- **Files modified:** 8 (4 created, 4 modified)

## Accomplishments

- `ArchitectureScopes` carries the command-service scopes the plan names, and `ScopeSanityArchitectureTest` proves that the slice scope, the diagnostics package and every cross-cutting package are non-empty, so the new rules can never pass on an empty scope.
- `SliceArchitectureTest` (D-26, D-10) enforces six rules: no slice-to-slice import, no import of `command.capture`, `command.retry` or `command.idempotency` from a slice, exactly one `@EventSourced` class per slice, every `@CommandHandler` injects a model declared in its own slice package, no `tooling` import in the command service, no command-service import in the contracts.
- `CommandContractArchitectureTest` (D-07, D-17) guards the result shape that the idempotency interceptor restores by reflection (RESEARCH Open Question 2).
- `DiagnosticsIsolationArchitectureTest` (D-06 item 1, T-03-18) keeps decision records out of every domain criterion.
- `SuppressReasonArchitectureTest` exposed two real omissions in the existing tree, which are fixed in place; the rule binds plans 03-14 and 03-16 from the merge on.

## Task Commits

1. **Task 1: Slices stay slices** - `bfc6500` (test): scopes, `SliceArchitectureTest`, `CommandContractArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, extended `ScopeSanityArchitectureTest`
2. **Task 2: Every suppression explains itself** - `67c69e4` (test, RED), `49d8193` (fix, GREEN), `7aa59ca` (refactor, detekt)

**Plan metadata:** recorded by the SUMMARY commit that follows (docs).

## Failure messages observed on violating fixtures (Task 1 acceptance criterion)

Each fixture was a throwaway edit, run once through `:tooling:architecture:architectureTest` and reverted with `git checkout -- <file>`; the tree was clean afterwards.

| Fixture | Rule that failed | Message observed |
| ------- | ---------------- | ---------------- |
| F1: `SubscribeStudentSlice` imports `slice.createcourse.CourseCreationDecision` | `a slice imports nothing from another slice` | `SubscribeStudentSlice: slice 'subscribe' must not import the other slice at io.github.aanbrn.courses.command.slice.createcourse.CourseCreationDecision` |
| F2: `SubscribeStudentSlice` imports `command.retry.ConflictRetry` | `a slice imports nothing from the cross-cutting packages` | `SubscribeStudentSlice: a slice holds no capture, retry or idempotency code, yet it imports io.github.aanbrn.courses.command.retry.ConflictRetry` |
| F3: a second `@EventSourced` class in the `subscribe` slice | `a slice holds exactly one decision model` | `a slice must hold exactly one decision model (D-26)`, `List should be empty but has 1 elements, first being: "slice 'subscribe' holds 2 classes annotated @EventSourced ([SubscriptionDecision, SecondDecision]) instead of one"` |
| F4: `StateChangingCommand` removed from `SubscribeStudent` | `every command implements StateChangingCommand` | `SubscribeStudent: a @Command must implement StateChangingCommand<its result type>` |
| F5: `@EventTag(key = Tags.DECISION)` on `CourseCreated.name` | `no event tag outside the diagnostics package names the decision key` | `CourseCreated: only a diagnostics event may carry Tags.DECISION, see @EventTag(key = Tags.DECISION)` |
| F6: the subscribe handler injects `CourseCreationDecision` of another slice | `a command handler injects only the decision model of its own slice` | `SubscribeStudentSlice: handler 'handle' injects CourseCreationDecision, which is not declared in its own slice package io.github.aanbrn.courses.command.slice.subscribe` |
| F7: `CommandServiceApplication` imports `io.github.aanbrn.courses.doctor.describeConnection` | `the command service imports no tooling package` | `CommandServiceApplication: production code of the command service imports io.github.aanbrn.courses.doctor.describeConnection` |
| F8: `SubscribeStudent.kt` of the contracts imports `command.retry.ConflictRetry` | `the contracts import nothing of the command service` | `SubscribeStudent: a contracts source imports io.github.aanbrn.courses.command.retry.ConflictRetry` |
| F9: `CreateCourseResult.Rejected` renamed `Refused` | `every result type is a sealed interface of one data object and one Rejected` | `CreateCourseResult: CreateCourseResult must hold exactly one data class Rejected` |
| F10: `object OrphanRejection` in `CommandOverloaded.kt`, which holds no `@Command` | `every rejection table lives in the file of a command` | `OrphanRejection: a rejection table must live in the file of the @Command it serves` |
| F11: `@EventTag(key = Tags.COURSE)` added to `DecisionRecorded.attempt` | `every event tag in the diagnostics package names the decision key` and `each diagnostics event carries exactly one event tag` | `DecisionRecorded: a diagnostics event may only carry Tags.DECISION, not @EventTag(key = Tags.COURSE)` and `DecisionRecorded: a diagnostics event carries one @EventTag, not 2` |
| Task 2 RED: the tree as it stood | `every Suppress annotation carries a reason comment` | `TypedId.kt:74: @Suppress has no reason comment on its closing line or above it` and `Doctor.kt:25: @Suppress has no reason comment on its closing line or above it` |

The first run of F6 (with a fully qualified type and no import) passed, which exposed that Konsist's `KoTypeDeclaration.packagee` is the package of the file that mentions the type, not of the type. The rule now resolves the type through `asClassDeclaration()?.packagee`, and F6 failed as shown above.

## TDD notes

- **RED (Task 2):** target `SuppressReasonArchitectureTest.every Suppress annotation carries a reason comment`, run through `:tooling:architecture:architectureTest`. It executed and failed on the planned assertion (`tests="1" failures="1"` in the unchanged JUnit XML report), naming `TypedId.kt:74` and `Doctor.kt:25` and no other suppression; the multi-line `@Suppress(...) // reason` of `DecisionCaptureEngine` and the trailing form of `DecisionRecordPublisher` were accepted. Semantic assessment: failed for the intended reason, with no compilation, discovery or fixture fault. The classifier command `gsd_run check tdd-red-evidence` was not available in the executor session, so the assessment is by inspection of the report.
- **RED (Task 1):** the rules describe the current tree, so they are green on it by design. Their RED evidence is the fixture table above: eleven violating edits, each failing the intended rule with a message that names the offender.
- **GREEN:** `49d8193` adds the two reason comments; the rule passes and `./gradlew build` is green.
- **REFACTOR:** `7aa59ca` clears two detekt findings (ReturnCount, OutdatedDocumentation) in the new rule; tests still pass.

## TDD Gate Compliance

The plan is `type: execute` with `tdd="true"` tasks, so the gate is advisory. The sequence for Task 2 is `test(03-15)` `67c69e4`, then `fix(03-15)` `49d8193` as the GREEN commit, then `refactor(03-15)` `7aa59ca`; the GREEN commit is typed `fix` because it repairs two existing omissions rather than adding a feature, so a `feat(03-15)` search finds none. Task 1 has a single `test(03-15)` commit, because its rules pass on the tree by design.

## Files Created/Modified

- `tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt` - command-service constants, cross-cutting package list, `commandServiceProduction()`
- `tooling/architecture/src/architectureTest/kotlin/.../SliceArchitectureTest.kt` - slice boundary rules
- `tooling/architecture/src/architectureTest/kotlin/.../CommandContractArchitectureTest.kt` - command and result shape rules
- `tooling/architecture/src/architectureTest/kotlin/.../DiagnosticsIsolationArchitectureTest.kt` - decision tag isolation
- `tooling/architecture/src/architectureTest/kotlin/.../SuppressReasonArchitectureTest.kt` - reason comment on every `@Suppress`
- `tooling/architecture/src/architectureTest/kotlin/.../ScopeSanityArchitectureTest.kt` - three sanity tests for the new scopes
- `backend/contracts/kernel/src/main/kotlin/.../TypedId.kt` - reason comment on a suppression
- `tooling/doctor/src/main/kotlin/.../Doctor.kt` - reason comment on a suppression

## Decisions Made

- The `@Suppress` rule accepts exactly two forms, so a reader and the KDoc agree on where to look; a comment elsewhere is not a reason.
- Slice membership comes from the package, not from a list of slice names, so a fifth slice is covered by every rule the moment its package exists.
- The three group-level and cross-module rules use plain assertions over violation lists where a Konsist declaration list has no natural subject; they carry a non-empty guard in place of `strict = true`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 2 - Missing critical functionality] Two `@Suppress` annotations without a reason in files outside `files_modified`**
- **Found during:** Task 2 (RED run of `SuppressReasonArchitectureTest`)
- **Issue:** `TypedId.kt:74` (`@Suppress("SwallowedException")`) and `Doctor.kt:25` (`@Suppress("TooGenericExceptionCaught")`, with its comment on the next line) carried no reason on the closing line or above. Task 2 step 2 says a failure on the tree "names a real omission to fix in place, never a reason to weaken the rule".
- **Fix:** a trailing `// A bad value is the null result.` and `// The probe reports every failure.`; no behaviour changed.
- **Files modified:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt`, `tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt`
- **Commit:** `49d8193`

**2. [Rule 3 - Blocking] detekt failed `detektArchitectureTest` on the new rule**
- **Found during:** Task 2 verification (`./gradlew build`)
- **Issue:** `ReturnCount` on `closingOffset` and `OutdatedDocumentation` on the private `Lines` class.
- **Fix:** `closingOffset` returns in two places, `Lines` documents its role without `@property` tags.
- **Files modified:** `SuppressReasonArchitectureTest.kt`
- **Commit:** `7aa59ca`

**3. [Rule 1 - Bug] Konsist resolution details found while writing the rules**
- **Issue:** a generic parent is named with its type arguments (`StateChangingCommand<SubscribeResult>`), and `KoTypeDeclaration.packagee` is the package of the containing file.
- **Fix:** the contract rule strips the type arguments before comparing; the handler rule resolves the type through `asClassDeclaration()?.packagee`. Both were caught before the first commit (a red run and fixture F6).
- **Commit:** `bfc6500`

**Total deviations:** 3 auto-fixed (1 Rule 2, 1 Rule 3, 1 Rule 1). **Impact:** none on scope; two production sources gained a comment.

## Issues Encountered

- The first full `mise x -- ./gradlew build` ended with two failures: the detekt findings above, and `AskRulesCheckHooksFunctionalTest > hook scripts governed by exact entries or by a glob with stars in the middle pass` (`Collection should contain UP_TO_DATE, but doesn't. Possible values: [SUCCESS, FROM_CACHE]`), a TestKit task-outcome assertion that depends on the state of the shared build cache and does not touch any file of this plan. After the detekt fix the second full build was `BUILD SUCCESSFUL in 6m 33s`, including that test. It is recorded here as a cache-state flake in `build-logic`, outside this plan's scope; no change was made.

## Known Stubs

None.

## Threat Flags

None. T-03-18 (a domain event gaining the `decision` tag, or a diagnostics event gaining a domain tag) is mitigated by `DiagnosticsIsolationArchitectureTest`, verified by fixtures F5 and F11.

## Next Phase Readiness

Plans 03-14 and 03-16 run in the same wave; their sources follow the `@Suppress` convention and the new rules bind them from the merge on. Plan 03-14 also edits `courses.architecture-tests.gradle.kts` and adds rule classes in the same directory, which this plan does not touch; `ScopeSanityArchitectureTest` is the one shared file, extended here at its end.

## Self-Check: PASSED

- Created files exist: `SliceArchitectureTest.kt`, `CommandContractArchitectureTest.kt`, `DiagnosticsIsolationArchitectureTest.kt`, `SuppressReasonArchitectureTest.kt` (checked below).
- Commits `bfc6500`, `67c69e4`, `49d8193`, `7aa59ca` are ancestors of HEAD.
- `mise x -- ./gradlew build` is `BUILD SUCCESSFUL`; `SliceArchitectureTest` reports `tests="6" skipped="0" failures="0"`.
