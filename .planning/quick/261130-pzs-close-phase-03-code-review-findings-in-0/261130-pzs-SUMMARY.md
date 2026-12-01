---
phase: quick-261130-pzs
plan: 01
subsystem: testing
tags: [uuidv7, test-fixtures, kotest, httpclient, awaitility, code-review]
requires: []
provides:
  - one shared UUIDv7 assertion in the kernel testFixtures
  - bounded actuator requests and an explicit duplicate-record failure in the command-service component test
affects: [contracts-kernel, command-service, serialization-jackson]
tech-stack:
  added: []
  patterns:
    - shared assertion helpers live in testFixtures and are wired per suite
key-files:
  created:
    - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt
  modified:
    - backend/contracts/kernel/build.gradle.kts
    - backend/command-service/build.gradle.kts
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedIdTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
key-decisions:
  - "The actuator HttpClient is scoped to the health test (opened and closed by use), not to the class: every request that exists today is in that one test, and a class-wide client would need an @AfterAll on a non-private companion object for no gain."
  - "The two UUIDv7 constants are private to the fixture file, so the helpers are their only readers."
requirements-completed: [TEST-12, TEST-03, TEST-04, TEST-10, IDEM-04]
status: complete
actuals:
  tokens: 16000
  tasks: 3
  commits: 3
plan_head_before: ff3a23965bd802106353eda0242b1c6a48fbe709
plan_head_after: 11abf1db3f83c6048c0395be139abdfe79176d20
duration: 40min
completed: 2026-11-30
---

# Quick Task 261130-pzs: Close phase 03 code review findings IN-07, IN-08, IN-09 Summary

**One UUIDv7 assertion in the kernel test fixtures replaces every copy, the `Both` recorder KDoc now matches its memory-first code, and the component test bounds its actuator requests and fails explicitly on duplicate decision records.**

## Performance

- **Duration:** about 40 min
- **Tasks:** 3 (one commit each)
- **Files modified:** 11 (1 created)

## Accomplishments

- IN-08: `UUID.shouldBeUuidV7()` and `String.shouldBeUuidV7()` (version 7, IETF variant, canonical lower-case text for the String form) are the only definition of a UUIDv7 in the backend. The two constants are declared once, privately, in the fixture file. All former local version/variant assertions in the kernel tests, the factory unit test, and the component and integration suites call the helper. The component and integration suites receive the kernel fixtures through explicit suite dependencies; kotest-assertions-core is a `testFixturesImplementation` dependency, with no `api` dependency and no new library.
- IN-07: the KDoc of `Both` in `CommandServiceIntegrationTest` states the real order (memory first, journal publisher second) and why. The code is unchanged.
- IN-09: the health test opens one `HttpClient` closed by `use`; every request goes through `HttpClient.get(path)` with a 10-second `HTTP_TIMEOUT`. `awaitRecordOf` collects all matching `DecisionRecorded` records and fails with `Duplicate decision records for the registration of ...: [command ids]` when more than one mentions the student.

## Task Commits

1. Task 1 (IN-08): `237c8bc` fix(03): IN-08 share the UUIDv7 assertion through the kernel test fixtures
2. Task 2 (IN-07): `fb437e3` fix(03): IN-07 state the memory-first order of the Both recorder in its KDoc
3. Task 3 (IN-09): `11abf1d` fix(03): IN-09 bound the actuator requests and report duplicate decision records

## Verification

- Per-task gates passed: Task 1 `spotlessCheck :contracts-kernel:check :serialization-jackson:check :command-service:check :tooling:architecture:check`; Task 2 `compileIntegrationTestKotlin detektIntegrationTest spotlessCheck`; Task 3 `componentTest detektComponentTest spotlessCheck`.
- Project gate `./gradlew build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain`: BUILD SUCCESSFUL, `> Task :command-service:integrationTest` executed (not up to date).
- `scripts/qodana.sh` (analyses committed HEAD): `Analysis results: 0 problem detected`, no baseline, exit 0.
- CI lint steps locally: `editorconfig-checker` clean, `reuse lint` compliant (892/892), `typos` clean on the changed paths (the lefthook typos hook also passed on every commit).
- `docs/catalogues` unchanged versus the planning base, so no tagged test was renamed or moved.
- Acceptance greps (final values): `const val UUID_VERSION_7` = 1, `const val IETF_VARIANT` = 1, files naming either constant = 1, remaining non-fixture `.version()/.variant() shouldBe` = 0, `fun String.shouldBeUuidV7` = 1, `singleOrNull` in component test = 0, `Duplicate decision records` = 1, `.timeout(HTTP_TIMEOUT)` = 1, `newHttpClient` = 1, `to memory first` = 1, `journal publisher first` = 0.
- `git log --oneline ff3a239..HEAD` shows exactly the three commits above.

## Deviations from Plan

None - plan executed as written. Notes: `spotlessApply` rewrapped the KDoc of the fixture file (line width), and the `HTTP_TIMEOUT` constant is `private val` inside the existing private companion object, following the integration test's `TIMEOUT` pattern.

## Issues Encountered

None.

## Known Stubs

None.

## Threat Flags

None - all changes are test code and test build wiring.

## Self-Check: PASSED

- Created file present: UuidV7Assertions.kt.
- Commits 237c8bc, fb437e3 and 11abf1d are ancestors of HEAD.
