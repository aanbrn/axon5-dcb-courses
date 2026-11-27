---
phase: 03-command-walking-skeleton
plan: 21
subsystem: testing
tags: [kover, coverage, gradle, build-logic, ci, github-actions, testkit]

requires:
  - phase: 03-command-walking-skeleton
    provides: command-service slices, decision capture, retry and idempotency (03-14, 03-15, 03-17, 03-18) that form the high tier
provides:
  - "courses.coverage convention: one aggregated Kover report over every suite of the six backend modules"
  - "CoverageTiers: tier patterns, exclusions with reasons, bounds 95/90 (high tier) and 80/70 (whole backend)"
  - "CoverageTiersCheck and CoverageSummary tasks (checkCoverageTiers, coverageSummary) and build/reports/kover/summary.md"
  - "CI job summary table and coverage-report HTML artifact in the integration-test job"
affects: [phase-03-verification, ci, governance]

plan_head_before: a9f5246a96f06ed97773a17d5106c4654746e8a9
plan_head_after: d0efa0e3aca7b8916c1bc004c1e7c9349ff2d961

actuals:
  tokens: 19000
  tasks: 2
  commits: 4

tech-stack:
  added: []
  patterns:
    - "A Kover verification rule has no class filter in 0.9.11, so the high tier is enforced by a build-logic task over the XML report; both enforcers read the same constants"
    - "Exclusions by class pattern only, applied before tier patterns, in one governed object"

key-files:
  created:
    - build-logic/src/main/kotlin/courses.coverage.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CoverageTiersFunctionalTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherEdgesTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceProviderTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyMetadataProviderTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EventNamesTest.kt
  modified:
    - build.gradle.kts
    - governance/governed-paths.txt
    - .claude/settings.json
    - .github/workflows/ci.yml
    - .gitignore
    - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicyTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdVectorsTest.kt

key-decisions:
  - "Kover aggregation under isolated projects works (assumption A2 proven), so the documented fallback was not needed"
  - "The high tier is enforced by CoverageTiersCheck, not a Kover rule, because KoverVerifyRule in 0.9.11 has only groupBy, disabled and bound (checked in the plugin sources)"
  - "The source set of every JVM test suite is excluded from Kover in courses.test-suites, derived from the suites, not listed"
  - "Bounds stay at 95/90 and 80/70; the measured values are above them, so no bound was raised"

patterns-established:
  - "Coverage is raised by behaviour-asserting tests in the module that owns the class, never by lowering a bound or adding an exclusion"

requirements-completed: [TEST-08]

coverage:
  - id: D1
    description: "One aggregated Kover report merges the six backend modules over unit, component and integration suites; koverVerify and checkCoverageTiers run in check"
    requirement: TEST-08
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew check (BUILD SUCCESSFUL, root :koverVerify and :checkCoverageTiers executed)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Layered thresholds hold: high tier 98.7 % lines and 91.4 % branches (bounds 95/90), whole backend 98.6 % and 90.4 % (bounds 80/70)"
    requirement: TEST-08
    verification:
      - kind: unit
        ref: "build-logic CoverageTiersFunctionalTest (9 tests, 0 failures, 0 skipped)"
        status: pass
      - kind: integration
        ref: "build/reports/kover/summary.md from the final check run"
        status: pass
    human_judgment: false
  - id: D3
    description: "Exclusions exist in one place only, by class pattern with a reason, exclusions win over tier patterns, and no exclusion annotation exists"
    requirement: TEST-08
    verification:
      - kind: unit
        ref: "CoverageTiersFunctionalTest#a class that matches a tier pattern and an exclusion counts toward neither scope"
        status: pass
      - kind: other
        ref: "grep -rl --include='*.kt' 'ExcludeFromCoverage\\|@Generated' backend | wc -l prints 0"
        status: pass
    human_judgment: false
  - id: D4
    description: "CI computes the aggregated verification in the integration-test job, writes the table to the job summary and uploads the HTML report; the build job excludes the root verification"
    requirement: TEST-08
    verification:
      - kind: other
        ref: "actionlint, zizmor --no-progress .github/workflows .github/actions, editorconfig-checker (all clean); grep counts koverVerify=3, GITHUB_STEP_SUMMARY=1, coverage-report=1"
        status: pass
    human_judgment: true
    rationale: "The workflow can only be exercised by a real GitHub Actions run; the first pull request run must confirm the summary table, the artifact and that the 30 minute job timeout still holds"
  - id: D5
    description: "The coverage convention and its tier code are governed paths with matching ask rules"
    requirement: TEST-08
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkClaudeAskRules (green inside check)"
        status: pass
    human_judgment: false

duration: 105min
completed: 2026-11-27
status: complete
---

# Phase 3 Plan 21: Backend coverage gate Summary

**One aggregated Kover report over all suites of the six backend modules, held to 95/90 on the decision logic and 80/70 on the whole backend by Kover's `koverVerify` plus a build-logic tier check, and reported in CI as a job-summary table and an HTML artifact**

## Performance

- **Duration:** about 105 min (retry run; the first attempt was interrupted before its first commit)
- **Started:** 2026-11-27T12:30:00Z (approximate)
- **Completed:** 2026-11-27T14:10:00Z
- **Tasks:** 2
- **Files modified:** 18 (8 created, 10 modified)

## Measured coverage

Final `mise x -- ./gradlew check` run, report `build/reports/kover/summary.md`:

| Scope         |    Line coverage | Line bound |  Branch coverage | Branch bound |
| ------------- | ---------------: | ---------: | ---------------: | -----------: |
| Whole backend | 98.6 % (660/669) |       80 % | 90.4 % (311/344) |         70 % |
| High tier     | 98.7 % (542/549) |       95 % | 91.4 % (298/326) |         90 % |

Calibration path, to show what each change was worth:

| State                                                                            | Whole backend (lines / branches) | High tier (lines / branches) |
| -------------------------------------------------------------------------------- | -------------------------------- | ---------------------------- |
| Suite classes counted as production code, no integration run                     | 48.1 % / 56.6 %                  | 97.4 % / 81.9 %              |
| Suite source sets excluded, unit and component suites only                       | 97.6 % / 81.3 %                  | 97.4 % / 81.9 %              |
| Plus the integration suite                                                       | 97.7 % / 82.5 %                  | 97.6 % / 83.1 %              |
| Plus the nine behaviour-asserting test files (final)                             | 98.6 % / 90.4 %                  | 98.7 % / 91.4 %              |

The bounds were not raised: the measurement justifies a higher bound for lines, but D-32 fixes the floor and a raise needs a decision of its own.

## Accomplishments

- Assumption A2 proven: `kover(project(...))` aggregation works at the root under `org.gradle.isolated-projects=true` and the configuration cache, so no fallback was needed.
- `CoverageTiers` holds the bounds, the high-tier class patterns and the exclusions with a reason per entry; `CoverageTiersCheck` and `CoverageSummary` read the XML report. A scope without an executed line fails; exclusions are applied before tier patterns.
- The whole-backend bounds are a Kover rule (`koverVerify`), the high tier is `checkCoverageTiers`; both read the same constants and both run in `check`. A temporary bound raise to 99 % made both fail with the scope and bound named, then was reverted.
- `ci.yml`: `build` excludes `:koverVerify` and `:checkCoverageTiers`; `integration-test` ("Integration tests and coverage", same job id) runs the report tasks first and both verifications last, appends `summary.md` to `$GITHUB_STEP_SUMMARY` and uploads `coverage-report` (7 days).
- The convention and the tier package are governed paths with ask rules; `checkClaudeAskRules` is green.

## Task Commits

TDD order was followed for the functional test. The RED commit carries the convention and an inert skeleton so that the test fails on behaviour instead of compilation:

1. **RED, Task 2 test first:** `a29b669` (test) - `CoverageTiersFunctionalTest`, `courses.coverage`, governed paths, ask rules, inert `CoverageTiers` skeleton, `.gitignore` re-include
2. **Tests that raise the high tier:** `1dc4e03` (test) - nine test files, see Deviations
3. **GREEN, Task 1:** `c264d0d` (feat) - tier logic, root wiring, `courses.test-suites` source-set exclusion
4. **Task 2:** `d0efa0e` (feat) - `ci.yml`

**Plan metadata:** committed after this file (docs: complete plan).

## TDD Gate Compliance

- **RED:** `a29b669`. Run of `mise x -- ./gradlew :build-logic:functionalTest --tests '*CoverageTiersFunctionalTest*'`: 9 tests, 8 failed, 1 passed (the registration test, which the convention already satisfied). Target test: `a high tier at 94 percent of its lines fails and names the tier and the bound` failed with `UnexpectedBuildSuccess`. `gsd check tdd-red-evidence` returned `RED_EVIDENCE_OK` (`target_test_failed`, JUnit XML). Semantic assessment: the target ran against the real `courses.coverage` convention with inert task actions, so the build succeeded where a 94 % high tier must fail; it failed on the planned behaviour, not on setup, compilation or discovery.
- **GREEN:** `c264d0d`. The same command: 9 tests, 0 failures, 0 skipped.
- **REFACTOR:** none; `spotlessApply` formatting went into the GREEN commit.

## Files Created/Modified

- `build-logic/src/main/kotlin/courses.coverage.gradle.kts` - aggregated Kover config, whole-backend rule, `coverageSummary`, `checkCoverageTiers`, wired into `check`
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt` - policy object, XML reader, measurement, summary table, the two task types
- `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CoverageTiersFunctionalTest.kt` - TestKit tests on fixture XML reports
- `build.gradle.kts` - applies `courses.coverage`, `kover(project(...))` for the six modules
- `governance/governed-paths.txt`, `.claude/settings.json` - two governed paths and their ask rules
- `.github/workflows/ci.yml` - coverage in `integration-test`, exclusions in `build`

## Decisions Made

- The high tier cannot be a Kover rule: `KoverVerifyRule` in 0.9.11 exposes only `groupBy`, `disabled` and `bound` (read from the plugin sources), so a build-logic check over the XML report enforces it.
- The suite source sets are excluded in `courses.test-suites` because only the module that registers a suite knows its source set name.
- Excluded classes: `CommandServiceApplication*`, `CommandServiceConfiguration` and `CommandServiceConfiguration$*`, `CommandServiceConfigurationEnhancer*`, and the `fixtures` packages. The reasons live in `CoverageTiers.EXCLUDED_CLASSES`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] `.gitignore` ignored the new `coverage/` package**
- **Found during:** Task 2 RED commit
- **Issue:** the existing `coverage/` pattern ignores any directory of that name, including `build-logic/.../buildlogic/coverage/`, so `CoverageTiers.kt` could not be committed.
- **Fix:** re-include that one directory with a comment. This file is outside `files_modified`.
- **Files modified:** `.gitignore`
- **Committed in:** `a29b669`

**2. [Rule 3 - Blocking] Suite classes were measured as production code**
- **Found during:** Task 1 step 1 (first aggregated report: whole backend 48.1 % lines)
- **Issue:** Kover treats only the built-in `test` source set as test code, so every class of `componentTest` and `integrationTest` (for example `DecisionRecordIntegrationTest`, 0/144 lines) counted against the whole backend and the tests measured themselves.
- **Fix:** `courses.test-suites` excludes the source set of every JVM test suite from Kover, derived from `testing.suites`, not listed. Outside `files_modified`, but only the module that registers a suite knows its source set.
- **Files modified:** `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`
- **Verification:** whole backend 48.1 % to 97.6 % lines; `TestSuitesFunctionalTest` and the rest of the functional suite stay green in `check`.
- **Committed in:** `c264d0d`

**3. [Rule 2 - Missing critical] Real tests for the under-covered high-tier classes**
- **Found during:** Task 1 step 5 (high tier at 83.1 % branches against the 90 % bound)
- **Issue:** the must-have requires 95/90 on the high tier; the plan says to add behaviour-asserting tests in the owning module and never lower a bound.
- **Fix:** from the saved prior attempt, read in full and kept after review (nothing was reverted): new edge cases in `KotlinTagResolverTest`, `CommandOutcomesTest`, `FullJitterRetryPolicyTest`, `TypeIdVectorsTest` (kernel module), and five new classes `DecisionRecordPublisherEdgesTest`, `DecisionReferenceProviderTest`, `IdempotencyMetadataProviderTest`, `EntityIdResolversTest`, `EventNamesTest`. Each asserts a refusal message, a produced value, a counter or a name, lives in the module that owns the class and follows the existing naming and `@Tag` conventions. No retry branch is reached by chance.
- **Files modified:** the nine test files above
- **Verification:** high tier branches 83.1 % to 91.4 %, lines 97.6 % to 98.7 %
- **Committed in:** `1dc4e03`

**4. [Rule 1 - Bug] detekt magic numbers in the functional test**
- **Found during:** final `check` (the first full run)
- **Issue:** positional `Clazz(OTHER, 85 to 15, 75 to 25)` arguments tripped `MagicNumber`.
- **Fix:** named arguments; `spotlessApply` for the formatter findings in `CoverageTiers.kt` and the test.
- **Committed in:** `c264d0d`

**5. [Plan structure] RED commit carries the convention and a skeleton**
- The plan puts the convention in Task 1 and the TestKit test in Task 2. To commit a failing test that fails on behaviour (not on a missing class), the first commit holds the final `courses.coverage` script, the governed paths and an inert skeleton; the second feature commit fills the logic. The tasks' final content matches the plan.

---

**Total deviations:** 5 (2 blocking, 1 missing critical, 1 bug, 1 plan structure)
**Impact on plan:** all are needed to meet the must-haves; no bound was lowered, no exclusion was added beyond the plan's categories, and no exclusion annotation exists.

## Issues Encountered

- **Docker for the integration suite.** From the executor shell the colima socket was unreachable, so the integration and aggregated runs used the tunnelled socket that the orchestrator keeps in `/tmp/courses-phase3-resume.cnehD8` (`DOCKER_HOST`), with `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock` and `TESTCONTAINERS_HOST_OVERRIDE=192.168.64.2` from `docs/tooling.md`. Nothing about this was committed. The first two attempts failed to start Ryuk; the third, run on a single class, passed and later runs were stable, cause not found.
- **Flaky test reported by 03-22**, `AskRulesCheckHooksFunctionalTest "deleting a hook script after a passing run fails the next run"`, did not fail in either full `check` run.
- **Job time.** The `integration-test` job now also runs the `test` and `componentTest` suites through the aggregated report. The 30 minute timeout was not raised; the first CI run must show whether it holds (D4 is marked for human judgment for this reason).
- **Local `check` time:** about 21 minutes first run (cold, with two failures to fix) and 9.5 minutes the second.

## Known Stubs

None.

## Threat Flags

None. The change adds no network endpoint, auth path or file access at a trust boundary; T-03-26 is mitigated by the governed paths and T-03-27 by keeping the report a job summary and an artifact.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Ready: SC5's coverage clause (aggregated report, layered thresholds, justified exclusions, verified in `check` and reported in CI).
- Open: confirm on the first pull request run that the job summary table renders and the `coverage-report` artifact appears. `docs/tooling.md` still says the Kover aggregation and thresholds are "Phase 3"; updating that row was outside this plan.

## Self-Check: PASSED

- Created files exist: `courses.coverage.gradle.kts`, `CoverageTiers.kt`, `CoverageTiersFunctionalTest.kt` and the five new test classes (checked with `[ -f ]`).
- Commits `a29b669`, `1dc4e03`, `c264d0d`, `d0efa0e` are ancestors of HEAD.
- Acceptance criteria re-run: `kover(project(` count 6, `courses.coverage` in governed paths 2, bound constants 4, exclusion annotations 0, `koverVerify` in `ci.yml` 3, `GITHUB_STEP_SUMMARY` 1, `coverage-report` 1, `CoverageTiersFunctionalTest` 9 tests with 0 failures and 0 skipped.
- Plan verification: `mise x -- ./gradlew check` BUILD SUCCESSFUL; actionlint, zizmor and editorconfig-checker clean.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-27*
