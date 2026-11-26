---
phase: 03-command-walking-skeleton
plan: 03
subsystem: contracts
tags: [kotlin, value-classes, unicode-nfkc, kotest-property, jackson-3, valid-by-construction]

requires:
  - phase: 03-command-walking-skeleton
    provides: StudentName, RegisterStudent, StudentRegistered and the CoursesJsonModule of plan 03-01
provides:
  - normalizeCourseName, the one kernel function that defines the course-name uniqueness key (NFKC, whitespace collapse, trim, Locale.ROOT lower case)
  - CourseName value class (trimmed, 1..100 code points, no control character, display form kept, `normalized`)
  - Capacity value class bounded 1..1000
  - CoursesJsonModule serializers and deserializers for CourseName and Capacity through the validating constructors
  - JsonRoundTripTest cases for the values and for the register-student messages
affects: [03-08, 03-12, phase-05, phase-08]

plan_head_before: 597f3ccb4ac6d4d2fb9bdc71de833cf6816f260c
plan_head_after: a33665a

actuals:
  tokens: 7400
  tasks: 2
  commits: 4

tech-stack:
  added: []
  patterns:
    - "Value class with `init { require }` plus a `of` factory that trims, copied from StudentName"
    - "One public one-way normalisation function in the kernel, pinned by idempotence and invariance properties"
    - "Jackson deserializer that wraps IllegalArgumentException through weirdStringException or weirdNumberException and keeps it as cause"

key-files:
  created:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Capacity.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt
  modified:
    - backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt
    - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt

key-decisions:
  - "normalizeCourseName collapses whitespace runs before it trims: the next-line character U+0085 is white space for the collapse regex but not for Kotlin's trim, so the plan's trim-then-collapse order leaves a trailing space and breaks idempotence"
  - "Capacity is read only from an integer JSON number; text, fractions, booleans and arrays are refused by the context's unexpected-token handling"
  - "A name is never trimmed on the way in from JSON: CourseName(it) refuses an untrimmed stored value instead of repairing it, as StudentName already does"

patterns-established:
  - "Property tests draw from the whole Unicode range mixed with a list of tricky code points (spaces of every kind, dotted capital I, final sigma, ligatures, combining marks)"
  - "Top-level JSON null is not a deserializer concern: a null capacity is tested inside a message, where the Kotlin module refuses it"

requirements-completed: [COURSE-01, COURSE-02]

coverage:
  - id: D1
    description: "normalizeCourseName is the single, idempotent definition of the uniqueness key: NFKC, white space collapse, trim, Locale.ROOT lower case, independent of the default locale"
    requirement: COURSE-01
    verification:
      - kind: unit
        ref: "backend/contracts/kernel CourseNameTest#normalisation is idempotent for every generated string"
        status: pass
      - kind: unit
        ref: "backend/contracts/kernel CourseNameTest#lower casing does not depend on the default locale"
        status: pass
    human_judgment: false
  - id: D2
    description: "CourseName cannot hold a blank, untrimmed, control-character or over-100-code-point value; 1 and 100 code points, supplementary code points counted once, are accepted"
    requirement: COURSE-01
    verification:
      - kind: unit
        ref: "backend/contracts/kernel CourseNameTest#a name of one hundred code points is accepted and one hundred and one are not"
        status: pass
    human_judgment: false
  - id: D3
    description: "Capacity rejects 0, negatives and 1001, and accepts 1 and 1000"
    requirement: COURSE-02
    verification:
      - kind: unit
        ref: "backend/contracts/kernel CapacityTest#every number outside the bounds is rejected"
        status: pass
    human_judgment: false
  - id: D4
    description: "StudentName, CourseName and Capacity cross JSON only through their validating constructors, failing with the original IllegalArgumentException as cause; the register-student messages round trip unchanged"
    requirement: COURSE-01
    verification:
      - kind: unit
        ref: "backend/serialization-jackson JsonRoundTripTest (29 tests, 0 failures)"
        status: pass
    human_judgment: false

duration: 25min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 03: Course Values and JSON Summary

**CourseName with the one NFKC normalisation function, Capacity bounded 1..1000, and Jackson 3 support that builds both only through their validating constructors**

## Performance

- **Duration:** about 25 min
- **Completed:** 2026-11-26
- **Tasks:** 2
- **Files modified:** 6

## Accomplishments

- `normalizeCourseName` is the single public function that produces the uniqueness key. Property tests pin idempotence over the whole Unicode range and invariance under surrounding whitespace; examples pin full-width letters, non-breaking and ideographic spaces, compatibility ligatures and the Turkish dotted capital I under a `tr-TR` default locale.
- `CourseName` and `Capacity` are valid by construction (D-14, D-15), with the exact bounds from the plan.
- `CoursesJsonModule` registers both through their constructors, so an invalid JSON value fails deserialisation with an `InvalidFormatException` whose cause is the original `IllegalArgumentException`. `RegisterStudent`, `StudentRegistered`, `Registered` and `Rejected(student-already-registered)` now have round-trip tests, as do control-character and untrimmed names.

## TDD Gate Compliance

Both tasks followed RED, then GREEN. There was no refactor step.

- **Task 1 RED** (`a82cf93`): tests plus compile-only skeletons (`normalizeCourseName` returned its input, `CourseName` and `Capacity` did not validate). Run: `mise x -- ./gradlew :contracts-kernel:test` gave 17 of 58 tests failing, each on an assertion for the planned behaviour (for example `normalizeCourseName("  Event   Modeling ")` expected `"event modeling"`, and `Capacity(0)` expected an `IllegalArgumentException`). Semantic assessment: valid RED, the failing targets executed and failed on their planned assertions; no build, load or fixture failure. The idempotence property passes on an identity skeleton by construction, which is expected. The `gsd_run check tdd-red-evidence` classifier was not run because `workflow.tdd_mode` is not enabled for this project.
- **Task 1 GREEN** (`455496a`): 18 `CourseNameTest` tests and all `CapacityTest` tests pass; `:contracts-kernel:build` (spotless, detekt, Dokka, tests) is green.
- **Task 2 RED** (`65858b4`): test-only commit; 5 of 28 tests failed on their target assertions (no `InvalidFormatException` for Capacity and CourseName failures, and the constructor failure surfaced as a different exception type). Valid RED by the same assessment. The register-student round-trip tests already passed, because `StudentName` and the contract types from plan 03-01 already worked; they are kept as regression pins.
- **Task 2 GREEN** (`a33665a`): 29 `JsonRoundTripTest` tests pass.

## Task Commits

1. **Task 1 RED:** `a82cf93` (test)
2. **Task 1 GREEN:** `455496a` (feat)
3. **Task 2 RED:** `65858b4` (test)
4. **Task 2 GREEN:** `a33665a` (feat)

**Plan metadata:** committed with this SUMMARY (docs)

## Files Created/Modified

- `backend/contracts/kernel/.../CourseName.kt` - `normalizeCourseName` and the `CourseName` value class
- `backend/contracts/kernel/.../Capacity.kt` - the `Capacity` value class
- `backend/contracts/kernel/.../CourseNameTest.kt` - examples and property tests for normalisation and name rules
- `backend/contracts/kernel/.../CapacityTest.kt` - bound examples and properties
- `backend/serialization-jackson/.../CoursesJsonModule.kt` - serializers and deserializers for `CourseName` and `Capacity`
- `backend/serialization-jackson/.../JsonRoundTripTest.kt` - value and register-student round trips and failures

## Decisions Made

- Collapse white space before trimming in `normalizeCourseName` (see Deviations).
- `Capacity` JSON is a bare integer number, read only from `VALUE_NUMBER_INT`.
- A top-level JSON `null` is not routed to a deserializer by Jackson, so the null-capacity test sits at the message level.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Normalisation order changed to keep the function idempotent**
- **Found during:** Task 1 (design of `normalizeCourseName`)
- **Issue:** The plan says trim, then collapse. Kotlin's `trim()` does not treat the next-line character U+0085 as white space, but the Unicode-aware `\s` collapse does. With trim first, `"a\u0085"` becomes `"a "`, and normalising that again gives `"a"`, so the uniqueness key would not be idempotent.
- **Fix:** NFKC, collapse runs of white space to one space, trim, then `lowercase(Locale.ROOT)`. For every input the plan describes the result is identical; the KDoc states the reason.
- **Files modified:** `CourseName.kt`
- **Verification:** `CourseNameTest#a next-line character at the edge is removed and idempotence holds` and the idempotence property, both green
- **Committed in:** `455496a`

---

**Total deviations:** 1 auto-fixed (1 bug)
**Impact on plan:** None on scope. It tightens the one-way function before anything persists its output.

## Issues Encountered

- A kotest `Codepoint.ascii()` call did not compile as an `Arb` receiver; the property now uses `Codepoint.printableAscii()`.
- A top-level JSON `null` returns `null` without invoking the deserializer, so that case is tested inside a message.

## Known Stubs

None.

## Threat Flags

None. T-03-07 (uniqueness bypass through Unicode or case variants) and T-03-08 (control characters, oversize names) are mitigated as planned.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-08 (create-course decision) can import `normalizeCourseName`, `CourseName` and `Capacity` from the kernel and tag `course-name` with `CourseName.normalized`.
- The `Course` contracts that carry `CourseName` and `Capacity` can rely on `CoursesJsonModule` already handling both.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-26*

## Self-Check: PASSED

- Created files exist: `CourseName.kt`, `Capacity.kt`, `CourseNameTest.kt`, `CapacityTest.kt` (the module and round-trip test were modified).
- Commits `a82cf93`, `455496a`, `65858b4`, `a33665a` are ancestors of HEAD.
- Acceptance criteria: `fun normalizeCourseName` count 1, `NFKC` count 3, `CourseName|Capacity` in `CoursesJsonModule.kt` count 18, `RegisterStudent` in `JsonRoundTripTest.kt` count 10.
- Reports with zero skipped and zero failures: `CourseNameTest` (18), `CapacityTest` (6), `JsonRoundTripTest` (29).
- Plan verification: `mise x -- ./gradlew build --console=plain` finished with BUILD SUCCESSFUL (15m 29s under load from parallel executors).
