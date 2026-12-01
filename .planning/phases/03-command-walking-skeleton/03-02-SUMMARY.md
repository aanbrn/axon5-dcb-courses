---
phase: 03-command-walking-skeleton
plan: 02
subsystem: command-service
tags: [axon-test-fixture, given-when-then, kotest-property, idempotency-key, tag-registry, kotlin]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-01: register-student slice, registerCommandSlices(), CommandServiceTestApplication.send, StudentName"
provides:
  - "Kernel vocabulary: Tags.COURSE_NAME/IDEMPOTENCY/DECISION, MessageNamespace.DIAGNOSTICS, MetadataKeys, IdempotencyKey"
  - "CommandServiceFixture: AxonTestFixture over the production enhancer and the registered slices, keyed() metadata"
  - "CollectingDecisionRecorder.shouldHaveAppended: the one definition of the domain tags of an appended event"
  - "CommandServiceTestApplication.send with a fresh IdempotencyKey by default"
  - "RegisterStudentTest: given-when-then specification of register-student, tagged STUD-01"
  - "Property tests that pin StudentName and IdempotencyKey"
affects: [03-03, 03-07, 03-10, 03-13, 03-18]

plan_head_before: 597f3ccb4ac6d4d2fb9bdc71de833cf6816f260c
plan_head_after: bf731152f5bc61be2dd49de53ab6606fe0cd9ece

actuals:
  tokens: 9500
  tasks: 2
  commits: 3

tech-stack:
  added: [kotest-assertions-core (command-service testFixtures)]
  patterns:
    - "Decision tests run on one fixture factory that builds the production enhancer and slices; no per-test wiring"
    - "Tags of an appended event are asserted through the decision record, excluding the idempotency tag, as an exact set"
    - "Criteria are asserted by containment, so a later idempotency criterion does not break slice specifications"
    - "Tests generate their idempotency keys; a repeat is the same key passed twice"

key-files:
  created:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/MetadataKeys.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentTest.kt
  modified:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Tags.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/MessageNamespace.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/KernelContractTest.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/RegisterStudentIntegrationTest.kt
    - backend/command-service/build.gradle.kts

key-decisions:
  - "shouldHaveAppended compares every tag except the key `idempotency` as an exact set, so plan 03-13 can add its key tag to every event and assert it separately without touching any slice test"
  - "CommandServiceTestApplication.send takes the key as a defaulted third parameter instead of a second overload, so every existing call site keeps working and still sends a key"
  - "The fixture's keyed() is the single place that builds the idempotency metadata; the test application reuses it"

patterns-established:
  - "Slice specification: fixture.given().event(..).whenever().command(payload, keyed()).then().success().resultMessagePayload(..).events(..), then recorder.shouldHaveAppended(..)"
  - "Boundary assertion: the decision record's sourcedEvents is empty when only events outside the boundary exist"

requirements-completed: [STUD-01, IDEM-01, TEST-01]

coverage:
  - id: D1
    description: "StudentName cannot be built blank, longer than 100 code points after trimming or with an ISO control character; of() trims and keeps inner whitespace"
    requirement: STUD-01
    verification:
      - kind: unit
        ref: "backend/contracts/kernel StudentNameTest (7 tests, property based)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Tags holds course-name, idempotency and decision; MessageNamespace holds courses-diagnostics; MetadataKeys names the four metadata keys"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/contracts/kernel KernelContractTest (18 tests)"
        status: pass
    human_judgment: false
  - id: D3
    description: "IdempotencyKey is a value class over UUID whose text is the canonical lower-case UUID; parse refuses upper-case, braces and short forms (T-03-32)"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/contracts/kernel IdempotencyKeyTest (6 tests, property based)"
        status: pass
    human_judgment: false
  - id: D4
    description: "Register-student reads as given-when-then decisions on AxonTestFixture over the production enhancer and slices: register, duplicate, other student, boundary criteria"
    requirement: STUD-01
    verification:
      - kind: unit
        ref: "backend/command-service RegisterStudentTest (4 tests, all tagged STUD-01)"
        status: pass
    human_judgment: false
  - id: D5
    description: "shouldHaveAppended is the one definition of the domain tags of an appended event and is used by the decision tests and the tracer integration test on Axon Server"
    requirement: TEST-01
    verification:
      - kind: integration
        ref: "RegisterStudentIntegrationTest (3 tests, Axon Server) and RegisterStudentTest"
        status: pass
    human_judgment: false
  - id: D6
    description: "CommandServiceTestApplication.send sends a fresh IdempotencyKey in command metadata unless a test passes one"
    requirement: IDEM-01
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew build -x :build-logic:functionalTest (RegisterStudentIntegrationTest sends through it)"
        status: pass
    human_judgment: false

duration: 19min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 2: Specification vocabulary and register-student fixture Summary

**The phase's tag keys, diagnostics namespace, metadata keys and canonical `IdempotencyKey` now exist and are pinned by property tests, and register-student reads as given-when-then decisions on an `AxonTestFixture` built from the production enhancer and slices, with one shared assertion for the domain tags of an appended event.**

## Performance

- **Duration:** 19 min
- **Started:** 2026-11-26T07:57:00Z
- **Completed:** 2026-11-26T08:17:00Z
- **Tasks:** 2
- **Files modified:** 12 (6 created, 6 modified)

## Accomplishments

- Kernel registry: `Tags.COURSE_NAME`, `Tags.IDEMPOTENCY`, `Tags.DECISION`, `MessageNamespace.DIAGNOSTICS` and the four `MetadataKeys` exist with KDoc and a test per constant, before any mechanism uses them.
- `IdempotencyKey` parses only the canonical lower-case UUID text (round trip by property; upper case, braces and short forms refused), which closes T-03-32.
- `StudentNameTest` pins the length (100 code points, supplementary characters counted as one), the trimming and the control-character rules by property.
- `CommandServiceFixture.create` builds the `AxonTestFixture` on `CommandServiceConfigurationEnhancer` and `registerCommandSlices()` (T-03-33); `RegisterStudentTest` has 4 prose-named tests, each tagged `STUD-01`.
- `shouldHaveAppended` is the single definition of the domain tags of an appended event; `RegisterStudentIntegrationTest` now uses it too and is green on a real Axon Server.

## Task Commits

1. **Task 1: vocabulary and pinned student name** - `31227a3` (test, RED), `44f25ef` (feat, GREEN)
2. **Task 2: register-student specification and fixture** - `bf73115` (feat)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `backend/contracts/kernel/.../IdempotencyKey.kt` - canonical idempotency key value type
- `backend/contracts/kernel/.../MetadataKeys.kt` - the four metadata key names
- `backend/contracts/kernel/.../Tags.kt`, `MessageNamespace.kt` - the new registry entries
- `backend/contracts/kernel/src/test/.../StudentNameTest.kt`, `IdempotencyKeyTest.kt`, `KernelContractTest.kt` - value-type and registry tests
- `backend/command-service/src/testFixtures/.../CommandServiceFixture.kt` - fixture factory, `keyed()`, `shouldHaveAppended`
- `backend/command-service/src/testFixtures/.../CommandServiceTestApplication.kt` - keyed `send`
- `backend/command-service/src/test/.../slice/registerstudent/RegisterStudentTest.kt` - the specification
- `backend/command-service/src/integrationTest/.../RegisterStudentIntegrationTest.kt` - shared tag assertion
- `backend/command-service/build.gradle.kts` - kotest assertions for the test fixtures

## Decisions Made

- The idempotency tag is excluded inside `shouldHaveAppended` rather than in each test, so plan 03-13 changes one function.
- `send` gets a defaulted `key` parameter rather than a second overload: one function, no ambiguity, every caller already keyed.
- Criteria assertions use containment (`joinToString()` then `shouldContain`), as the plan requires, because 03-13 adds a key criterion to every decision.

## TDD Gate Compliance

- **Task 1:** RED `31227a3` (`test(03-02)`), GREEN `44f25ef` (`feat(03-02)`). The RED commit carries stub declarations (empty constants, a key whose text is empty) so the tests compile and fail on their assertions. Semantic assessment of the RED run: 13 of the 30 tests that were run failed, each on the planned assertion (`shouldBe` on a constant, the round-trip equality, the canonical text, the strict parse); none failed on a compile, load or fixture error. The test `upper-case UUID text is rejected` was not part of that run (see Issues Encountered). `StudentNameTest` (7 tests) passed in the RED run on purpose: it pins behaviour that plan 03-01 already shipped, so no valid RED exists for it.
- **Task 2:** a single `feat(03-02)` commit and no RED commit. The behaviour under test (register-student) shipped in plan 03-01, so the new tests are green on first run by construction. The substitute for RED is a mutation check: with the handler's duplicate check disabled (`decision.registered && false`, reverted afterwards), `RegisterStudentTest` fails exactly the `a student that is already registered is rejected and nothing is appended` test (1 of 4), so the specification can fail.
- The plan is `type: execute` and `workflow.tdd_mode` is off, so the gate checker is advisory here.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] `kotest-assertions-core` is not on the command-service `testFixtures` classpath**
- **Found during:** Task 2 (writing `shouldHaveAppended`)
- **Issue:** The `courses.test-suites` convention gives kotest to the test suites only; the helper lives in `testFixtures` (the plan puts it in `CommandServiceFixture.kt`) and needs `shouldBe`. `backend/command-service/build.gradle.kts` is not in the plan's file list.
- **Fix:** `testFixturesImplementation(libs.kotest.assertions.core)`, with a comment. The artifact is a catalog entry already in use, so no licence or catalog change.
- **Files modified:** `backend/command-service/build.gradle.kts`
- **Verification:** `mise x -- ./gradlew build -x :build-logic:functionalTest` green, including `checkDependencyLicences`
- **Committed in:** `bf73115`

---

**Total deviations:** 1 auto-fixed (1 blocking)
**Impact on plan:** Mechanical consequence of placing a shared assertion in test fixtures. No scope creep.

## Issues Encountered

- **A stuck test process was left running (needs manual cleanup).** The first RED run executed `IdempotencyKeyTest.upper-case UUID text is rejected` against the stub, whose `toString()` is empty. The property's `.filter { it.toString().uppercase() != it.toString() }` can never pass on an empty text, so kotest's `filter` looped forever. The Gradle test worker (java pid 80611, started from the `:contracts-kernel:test` run launched from this worktree) was still spinning at about 100% CPU when this plan finished. I could not stop it: the sandbox refused `kill`, and `TaskStop` is not available to this agent. The test is correct against the real implementation (it passed in `44f25ef`). Please stop that process (and the background `gradlew :contracts-kernel:test` invocation that owns it) from the orchestrator or by hand. It has no effect on the committed code, and later runs in this worktree were unaffected.
- Because of that, the RED evidence comes from a second Gradle run that excluded the looping test by name pattern.
- Gradle build verification used the project's configured gate command `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` (from `workflow.test_command`) instead of the bare `build` in the plan, because `:build-logic:functionalTest` has a known timing flake under parallel load (see 03-01 SUMMARY) and this plan does not touch build-logic. Five plans run in parallel on a machine with load above 20.

## Known Stubs

None. The RED stubs of `31227a3` were replaced in `44f25ef`; no stub remains in the final tree.

## Threat Flags

None. No new network endpoint, auth path or file access. T-03-32 is mitigated by `IdempotencyKey.parse` and its round-trip and rejection tests; T-03-33 by `CommandServiceFixture.create`, which builds on `CommandServiceConfigurationEnhancer` and `registerCommandSlices()`. No package installs happened.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plans 03-03 onward can add a slice specification with `CommandServiceFixture` and `shouldHaveAppended`, and use `Tags.COURSE_NAME`, `MetadataKeys` and `IdempotencyKey` without defining them.
- `IDEM-01` is declared by this plan for the key type and metadata names only; the idempotency mechanism (interceptor, tag, fingerprint) is plan 03-13, so the requirement should stay open until then if the orchestrator's shared-ID gate lists other plans.
- The component test of plan 03-10 still has to prove that the Spring shell discovers the same classes as `registerCommandSlices()`.

## Self-Check: PASSED

- Created files exist: IdempotencyKey.kt, MetadataKeys.kt, IdempotencyKeyTest.kt, StudentNameTest.kt, CommandServiceFixture.kt, RegisterStudentTest.kt (all in commits `31227a3`, `44f25ef`, `bf73115`).
- Commits are on the branch: `git rev-list --count 597f3cc..HEAD` = 3.
- Acceptance criteria: `Tags.kt` mentions COURSE_NAME, IDEMPOTENCY and DECISION (3 lines); `MessageNamespace.kt` DIAGNOSTICS present (2 lines); `@Tag("STUD-01")` count in `RegisterStudentTest.kt` = 4; `shouldHaveAppended` in `RegisterStudentIntegrationTest.kt` = 2; XML reports: `RegisterStudentTest` tests=4 failures=0 skipped=0, `RegisterStudentIntegrationTest` tests=3 failures=0 skipped=0, kernel tests zero failures.
- Plan verification: `:contracts-kernel:check` BUILD SUCCESSFUL; `mise x -- ./gradlew build -x :build-logic:functionalTest` BUILD SUCCESSFUL (integration tests ran on Axon Server).

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-26*
