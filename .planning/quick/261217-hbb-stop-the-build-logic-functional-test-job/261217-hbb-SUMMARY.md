---
phase: quick-261217-hbb
plan: 01
subsystem: ci
tags: [testkit, gradle, maven-central-mirror, http-429, retry, adr-0016, adr-0033]

requires:
  - phase: quick-261216-anq
    provides: ADR-0033 and the TestKit dependency cache this task amends
provides:
  - "CI switch COURSES_TESTKIT_MAVEN_MIRROR: every TestKit fixture build of the functional-test job gets the Maven Central mirror first"
  - "GradleFixture fails any fixture test whose build met an HTTP 429 and writes Gradle's line to standard error, where the unchanged retry wrapper sees it"
  - "Amendments of ADR-0016 and ADR-0033 dated 2026-12-17"
affects: [functional-test CI job, testkit-deps cache key, retry-on-rate-limit wrapper]

actuals:
  tokens: 12100
  tasks: 3
  commits: 5
plan_head_before: abbc068e0326af439eb80cbea7026efab8e3eb4e
plan_head_after: 1ad6c6806169658c217b4f7e8ca3dea16e12ec9a

tech-stack:
  added: []
  patterns:
    - "CommandLineArgumentProvider with an @Input switch (MavenCentralMirrorSwitch), unlike the @Internal TestKit home"
    - "Test standard error printed on the console as the channel to a console-scanning retry wrapper"

key-files:
  created:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureRateLimitFunctionalTest.kt
  modified:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt
    - build-logic/build.gradle.kts
    - .github/workflows/ci.yml
    - scripts/ci/maven-central-mirror.init.gradle.kts
    - docs/adr/0016-ci-dependency-downloads.md
    - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md

key-decisions:
  - "The mirror reaches the fixtures per run through --init-script behind COURSES_TESTKIT_MAVEN_MIRROR, never through the TestKit home's init.d"
  - "A 429 in any fixture build fails its test and reaches the console through the test's standard error; the wrapper and its shell test stay byte-identical"
  - "The mirror script joins the testkit-deps cache key"

requirements-completed: [CICD-01, INFRA-12]

duration: about 2h wall clock (most of it gate runs)
completed: 2026-12-17
status: complete
---

# Phase quick-261217-hbb Plan 01: Stop the build-logic functional-test job failing on HTTP 429 Summary

**On CI every TestKit fixture build resolves through the Maven Central mirror (switch COURSES_TESTKIT_MAVEN_MIRROR, handed to GradleFixture as an input of the test tasks), and a 429 in any fixture build fails its test with Gradle's line on the console, so the unchanged retry wrapper reruns the step once.**

## Performance

- **Tasks:** 3 (one tracer, one TDD, one docs-and-gates)
- **Commits:** 5 (four task commits plus one Qodana fix)
- **Files modified:** 8 (7 modified, 1 created)

## Accomplishments

- Direction A: `GradleFixture` takes `mavenCentralMirror` (default: the system property `mavenCentralMirror`, absent means false). With it on, every run adds `--init-script scripts/ci/maven-central-mirror.init.gradle.kts`. `build-logic/build.gradle.kts` hands the switch over through `MavenCentralMirrorSwitch`, an `@Input` argument provider read strictly from `COURSES_TESTKIT_MAVEN_MIRROR` (unset = false, text other than true or false fails). Only the `Functional tests` step of `ci.yml` sets it. `CiMavenMirrorFunctionalTest` opts out and keeps its four tests with unchanged assertions; two new tests pin the switch.
- Direction B (narrow): `GradleFixture.run` and `runAndFail` fail the test when the build output (result, `UnexpectedBuildFailure` or `UnexpectedBuildSuccess`) carries `Received status code 429 from server`, in `runAndFail` before `requireConventionsLoaded`; the distinct matched lines go to `System.err`, and the functional-test tasks log `FAILED` and `STANDARD_ERROR`. `scripts/ci/retry-on-rate-limit.sh` and its shell test are untouched.
- `testkit-deps` key hashes the mirror script; the ci.yml comments and the mirror script header say how the fixtures resolve now; ADR-0016 and ADR-0033 carry dated amendments.

## Task Commits

1. **Task 1: mirror for the fixtures on CI (tracer)** - `2d88f10b` (ci)
2. **Task 2 RED: failing 429 tests** - `d0de08e5` (test)
3. **Task 2 GREEN: fail a fixture test on 429 where the retry sees it** - `94bc6b83` (ci)
4. **Task 3: ADR-0016 and ADR-0033 amendments** - `0541677f` (docs)
5. **Qodana fix (deviation 4)** - `1ad6c680` (fix)

## TDD record (Task 2)

- RED: `GradleFixtureRateLimitFunctionalTest`, three cases. Run before GREEN: `tests="3" failures="3"`. Case 1 threw `UnexpectedBuildFailure` (the build really got the 429 from the loopback server, Gradle's line `> Received status code 429 from server:` is in the output) instead of the expected `IllegalStateException`; cases 2 and 3 returned a result where an exception was expected. Semantic assessment: all three targets executed and failed on the planned assertion (`Expected exception IllegalStateException but ...`), not on setup, compile or discovery faults. The `gsd_run check tdd-red-evidence` classifier was not run; the report is the unchanged JUnit XML of the run.
- GREEN: same class after the change: `tests="3" skipped="0" failures="0" errors="0"`, and its console held 0 lines with the 429 text and 0 `STANDARD_ERROR` lines.
- REFACTOR: none.

## Console probe (evidence, reverted)

Case 1 was temporarily changed to call the fixture outside `shouldThrow` and the capture, then run through
`RATE_LIMIT_RETRY_DELAY_SECONDS=0 scripts/ci/retry-on-rate-limit.sh mise x -- ./gradlew :build-logic:functionalTest --tests '...GradleFixtureRateLimitFunctionalTest' --console=plain`
(log kept under `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.uIWBVGRCgx/probe.log`). Matching lines:

```
12  GradleFixtureRateLimitFunctionalTest > a run fails when a repository rate-limits its dependency download() STANDARD_ERROR
13                     > Received status code 429 from server:
14      Caused by: org.gradle.internal.resource.HttpErrorStatusCodeException: Received status code 429 from server:
16  GradleFixtureRateLimitFunctionalTest > a run fails when a repository rate-limits its dependency download() FAILED
33  BUILD FAILED in 15s
36  retry-on-rate-limit: a server answered HTTP 429 (Too Many Requests); running the command once more in 0 s
48-52 (the same STANDARD_ERROR block and FAILED line of the second Gradle run)
69  BUILD FAILED in 14s
72  exit 1
```

Gradle ran twice, the second result was final, the exit status was 1. The file was restored with `git checkout --`; `git status --porcelain` was empty.

## Verification

All commands from the repository root through `mise x --`, in the foreground, logs under the session scratchpad. The code gates ran on `1ad6c680`, the final code commit; the docs-only commit `0541677f` precedes it, and `1ad6c680` is HEAD.

| Command | Result | Commit |
| --- | --- | --- |
| `mise x -- ./gradlew :build-logic:check --console=plain` (switch off) | BUILD SUCCESSFUL, all four lanes executed; 0 lines with the 429 text, 0 `STANDARD_ERROR` lines | 1ad6c680 |
| `COURSES_TESTKIT_MAVEN_MIRROR=true mise x -- ./gradlew :build-logic:functionalTestLanes --console=plain` | BUILD SUCCESSFUL in 9m 8s, 4 lanes executed; lane XML: 323 tests, 0 skipped, 0 failures, 0 errors; 0 lines with the 429 text, 0 `STANDARD_ERROR` lines | 1ad6c680 |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL (301 tasks, 32 executed, 9 from cache, 260 up to date; Docker was running) | 1ad6c680 |
| `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 1ad6c680 |
| `mise x -- scripts/lint.sh` | 14 steps, 14 passed, 0 failed | 1ad6c680 |
| `scripts/qodana.sh` (own `QODANA_WORK_DIR` under `$HOME`) | exit 0, "analysing the committed HEAD 1ad6c680", 0 problems detected | 1ad6c680 |
| `git diff --exit-code 2a33be63 -- scripts/ci/retry-on-rate-limit.sh scripts/ci/test-retry-on-rate-limit.sh .github/actions/maven-central-mirror` | exit 0 (wrapper, its shell test and the init.d action byte-identical) | 1ad6c680 |

The first Qodana run, on `0541677f`, reported one problem (deviation 4); every gate above was rerun after the fix. Task-level evidence: `CiMavenMirrorFunctionalTest` `tests="6" skipped="0" failures="0" errors="0"` once with the switch off and once with `COURSES_TESTKIT_MAVEN_MIRROR=true`; `GradleFixtureRateLimitFunctionalTest` `tests="3"` all passing; `actionlint`, `zizmor`, `shell-tests`, `editorconfig`, `typos`, `vale`, `latin-script`, `link-cycles` and `checkAdrs` passed.

Not run here, by design: the pull request run of `Functional tests (build-logic)` on CI (it proves `a fixture build follows the mirror switch of the run` on the runner) and the first main run after the merge.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] detekt `TooManyFunctions` on `GradleFixture`**
- **Found during:** Task 1
- **Issue:** the helper function for the mirror arguments made 12 functions in the class (limit 11).
- **Fix:** the arguments became a property, then (deviation 3) a constructor parameter is used only to build it.
- **Files modified:** `GradleFixture.kt`
- **Committed in:** `2d88f10b`

**2. [Rule 3 - Blocking] detekt `UnusedPrivateProperty` and `StringShouldBeRawString` and a missing import**
- **Found during:** Tasks 1 and 2
- **Issue:** `mavenCentralMirror` as `private val` is only read in the initialiser; the failure message used `\n` escapes; `TestLogEvent` was not default-imported in the build script.
- **Fix:** plain constructor parameter; message built with `buildList` and `System.lineSeparator()`; explicit `import org.gradle.api.tasks.testing.logging.TestLogEvent`.
- **Committed in:** `2d88f10b`, `94bc6b83`

**3. [Rule 3 - Blocking] Vale spelling of a vendor name in ADR-0016**
- **Found during:** Task 3
- **Issue:** `Vale.Spelling` rejected "Sonatype".
- **Fix:** "Maven Central's operator publishes no block duration".
- **Committed in:** `0541677f`

**4. [Rule 1 - Bug] Qodana `CollectionConcatenationToBuildCollection` in `GradleFixture.runner`**
- **Found during:** Task 3 verification (`scripts/qodana.sh` on `0541677f`, exit 255, 1 problem)
- **Issue:** the chained `+` of the runner arguments.
- **Fix:** the fixed flags and the mirror script form one property `fixedArguments` and `runner` adds it once. No suppression. All gates reran on the new commit.
- **Files modified:** `GradleFixture.kt`
- **Committed in:** `1ad6c680` (a fifth commit, which the plan did not list)

---

**Total deviations:** 4 auto-fixed (1 bug, 3 blocking). **Impact on plan:** no scope change; the fifth commit exists only because the Qodana gate ran after the docs commit.

## Decisions Made

- The ADR-0033 `decision-makers` value stays on one line ("repository author (decisions of 2026-12-01, 2026-12-02 and 2026-12-17, restated by 261216-anq)") so `checkAdrs` and Prettier keep the front matter in its single-line shape.
- The loopback tests use a plain `http` loopback server and the `IllegalStateException` of GradleFixture directly; the wrapper's text and Gradle's wording are pinned together by case 1 (Gradle itself writes the line).

## Issues Encountered

- With a repository answering 429 Gradle reports the failure while storing the configuration cache entry (the probe task's inputs resolve then); the line is still in the output, so the check works for it.
- The `build` gate was fast because Gradle took most tasks from the build cache and up-to-date checks of earlier runs in this worktree; its result is the unqualified `BUILD SUCCESSFUL` above.

## Known Stubs

None.

## Threat Flags

None. The surface added (mirror on CI fixture builds, a loopback test server, fixed-text lines on the job console) is the one the plan's threat model lists (T-hbb-01 to T-hbb-08); the mitigations hold as built: only lines with the fixed 429 text are echoed, the wrapper is byte-identical, the switch is an `@Input`, and `a fixture build follows the mirror switch of the run` guards the chain on CI.

## User Setup Required

None. The pull request needs the `governance-approved` label (governed paths `.github/workflows/ci.yml`, `build-logic/build.gradle.kts`, `scripts/ci/**`, `docs/adr/*`); the orchestrator handles it.

## Self-Check: PASSED

- Files: `GradleFixtureRateLimitFunctionalTest.kt`, `GradleFixture.kt`, `CiMavenMirrorFunctionalTest.kt`, `build-logic/build.gradle.kts`, `.github/workflows/ci.yml`, `scripts/ci/maven-central-mirror.init.gradle.kts`, both ADRs: present in the final tree.
- Commits `2d88f10b`, `d0de08e5`, `94bc6b83`, `0541677f`, `1ad6c680`: all ancestors of HEAD (`git rev-list --count abbc068e..HEAD` is 5).
- `git status --short` clean apart from this SUMMARY.md, which the orchestrator commits.
