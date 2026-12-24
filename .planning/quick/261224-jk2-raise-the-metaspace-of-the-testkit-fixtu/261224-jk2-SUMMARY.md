---
phase: quick-261224-jk2
plan: 01
subsystem: testing
tags: [gradle-testkit, metaspace, jvm-flags, build-logic, ci, adr]

requires:
  - phase: quick-261202-ov2
    provides: the TestKit lanes, the hang diagnostics and the ADR-0033 trigger for a higher ceiling
provides:
  - "Every TestKit fixture daemon runs with a 768 MiB class-metadata ceiling and exits at its first OutOfMemoryError"
  - "GradleFixture owns the fixture daemon JVM arguments; a test adds its own through daemonJvmArguments"
  - "ADR-0033 amendment of 2026-12-24 with the fired trigger, the derived ceiling and the next trigger"
affects: [build-logic functional tests, CI functional-test job]

actuals:
  tokens: 5217
  tasks: 2
  commits: 4

commits: 4
plan_head_before: a910f6570100d64787bfd78bd56ed75c63be5de9
plan_head_after: 4716a0e4c33f4672799d31214115e5acb432fa68

tech-stack:
  added: []
  patterns:
    - "Fixture daemon JVM arguments go on the command line as -Dorg.gradle.jvmargs, which outranks any gradle.properties"

key-files:
  created:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureDaemonJvmFunctionalTest.kt
  modified:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt
    - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md

key-decisions:
  - "Ceiling 768 MiB with -XX:+ExitOnOutOfMemoryError, passed on the command line by GradleFixture (D-01, D-02, D-04)"
  - "New trigger: OutOfMemoryError: Metaspace, a daemon that disappears during a build, or 75 percent of the ceiling at a build start (D-07)"

requirements-completed: [INFRA-12, CICD-01, DOC-03]

coverage:
  - id: D1
    description: "A fixture daemon runs with a class-metadata ceiling above 384 MiB, TestKit's heap defaults, the heap dump and the exit flag"
    requirement: CICD-01
    verification:
      - kind: integration
        ref: "build-logic GradleFixtureDaemonJvmFunctionalTest"
        status: pass
    human_judgment: false
  - id: D2
    description: "A test's own daemon JVM arguments reach its daemon"
    verification:
      - kind: integration
        ref: "build-logic ExecutableOnPathFunctionalTest#a node switched on PATH between builds of one daemon is the node verifyNodeVersion checks"
        status: pass
    human_judgment: false
  - id: D3
    description: "A fixture daemon that runs out of class metadata fails its build within seconds"
    verification:
      - kind: manual_procedural
        ref: "one-off local probe, three runs, not committed by design (D-04)"
        status: pass
    human_judgment: true
    rationale: "No committed test holds this; D-04 keeps the probe out of the suite because the exhaustion point depends on Gradle internals."
  - id: D4
    description: "ADR-0033 amendment of 2026-12-24"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "checkAdrs and the four presence greps of the Task 2 verify block"
        status: pass
    human_judgment: true
    rationale: "Presence checks do not judge the content against D-07."
  - id: D5
    description: "The pull request's Functional tests job passes in CI without diagnostics"
    requirement: CICD-01
    verification: []
    human_judgment: true
    rationale: "Belongs to the orchestrator at ship; the executor ran no CI job."

duration: 42min
completed: 2026-12-24
status: complete
---

# Quick task 261224-jk2: Raise the metaspace of the TestKit fixture daemons - Summary

**Every TestKit fixture daemon now runs with a 768 MiB class-metadata ceiling and exits at its first OutOfMemoryError,
and ADR-0033 records why.**

## Performance

- **Duration:** 42 min
- **Started:** 2026-12-24T07:30:53Z
- **Completed:** 2026-12-24T08:13:44Z
- **Tasks:** 2 of 2
- **Files modified:** 4

## Task Commits

1. **Task 1: raise and own the fixture daemon JVM** - `5f3e3ea1` (fix)
2. **Task 2: amend ADR-0033** - `4a78bab1` (docs)
3. **Qodana finding in the Task 1 change** - `1c748510` (refactor)
4. **ADR count of the local runs** - `4716a0e4` (docs)

The SUMMARY, STATE.md and the plan are not committed here; the orchestrator owns the docs commit.

## RED evidence (Task 1)

- **Command:** `mise x -- ./gradlew :build-logic:functionalTest --tests "*.GradleFixtureDaemonJvmFunctionalTest" --console=plain`,
  exit 1, on the unchanged `GradleFixture`.
- **Target:** `GradleFixtureDaemonJvmFunctionalTest`, one test, one failure:
  `org.opentest4j.AssertionFailedError: 402653184 should be > 402653184`.
- **Semantic assessment:** the target executed and failed on the planned assertion, the ceiling equal to TestKit's
  384 MiB. The assertion stops there, so the missing exit flag was confirmed from the log of that daemon, whose JVM
  options held no `-XX:+ExitOnOutOfMemoryError`.
- The plan is `type: execute` with no `tdd="true"` task, so no separate RED commit and no classifier run.

## Exhaustion probe (D-04, not committed)

A throwaway `MetaspaceExhaustionProbeFunctionalTest` gave its daemon a 256 MiB ceiling and defined proxy classes in new
class loaders until it ran out. It ran three times, not once: the second run added the cause chain, the third sent the
JVM's console output to a file. The probe file is deleted.

- The call threw after 10.4, 10.1 and 9.5 seconds: `IllegalStateException`, caused by `GradleConnectionException`, caused
  by `DaemonDisappearedException: Gradle build daemon disappeared unexpectedly`. The daemon processes were gone.
- The daemon log ends with the task's own output. It holds no `OutOfMemoryError` line and, for a daemon in its first
  build, no health line.
- The JVM's output read `java.lang.OutOfMemoryError: Metaspace`, `Dumping heap to java_pid98847.hprof`,
  `Heap dump file created [187393256 bytes in 0.154 secs]`, `Terminating due to java.lang.OutOfMemoryError: Metaspace`.
- Each run left a heap dump of about 187 MB in `build-logic/`, untracked and not git-ignored. All three are deleted.

## Full runs of the four lanes (D-06)

Three runs with `--rerun`, one on the first Task 1 content, one on the committed Task 1 content and one after the
`buildList` change. Each started 5 daemons, all with `-XX:MaxMetaspaceSize=768m` and `-XX:+ExitOnOutOfMemoryError`, and
no daemon log of a run held `java.lang.OutOfMemoryError`.

- Highest non-heap reading at a build start: 44, 42 and 40 percent of 768 MiB.
- Second run: the lanes took 2 min 47 s; lane 1 90 tests (130 s), lane 2 102 (166 s), lane 3 49 (104 s), lane 4 85
  (60 s); none failed or skipped. The busiest daemon served 207 builds, and no heap reading passed 2 percent.
- Third run: 3 min 1 s, the same test counts, none failed or skipped.

## Decisions Made

None beyond the plan's D-01 to D-08.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Qodana rejected the fixture argument list**
- **Found during:** Task 2, closing gates
- **Issue:** `CollectionConcatenationToBuildCollection` at `GradleFixture.kt:82`, because the Task 1 change made the list
  a chain of two concatenations. `:build-logic:check` and detekt do not report it.
- **Fix:** `buildList`, same arguments in the same order. All Task 1 gates, then Qodana and lint, ran again.
- **Committed in:** `1c748510`

**2. ADR text follows the probe where it differs from the plan's expectation**
- The plan expected the daemon log's last health line to be the evidence and did not mention a heap dump. The ADR says
  the health line exists only if the daemon had run a build before, that the log never names the error, and that the
  heap-dump flag still writes a dump into `build-logic/` before the exit.
- The ADR names the logs that the 75 percent leg of the trigger is read from (checker advisory).

---

**Total deviations:** 1 auto-fixed (blocking), 1 adjustment of the ADR wording.
**Impact on plan:** no scope change.

## Issues Encountered

- detekt reported `MagicNumber` for the 512 and 256 in the new test; they are now named constants (before the commit).
- Vale rejected `JVM's` in the ADR; the two sentences are reworded (before the commit).

## Observations for follow-up

- A fixture daemon that runs out of memory leaves a `java_pid<pid>.hprof` of some hundred MB in `build-logic/`, which git
  does not ignore. TestKit's default arguments already had the heap-dump flag, so this predates the task. Logged in
  `deferred-items.md`.

## Verification

Final content is HEAD `4716a0e4`. The code is unchanged since `1c748510`.

- `mise x -- ./gradlew spotlessCheck :build-logic:detektFunctionalTest` - BUILD SUCCESSFUL, content of `1c748510`.
- `mise x -- ./gradlew :build-logic:functionalTest --tests "*.GradleFixtureDaemonJvmFunctionalTest" --tests
  "*.ExecutableOnPathFunctionalTest"` - BUILD SUCCESSFUL, content of `1c748510`.
- `mise x -- ./gradlew :build-logic:functionalTestLane1 --rerun ... :build-logic:functionalTestLane4 --rerun` - BUILD
  SUCCESSFUL, content of `1c748510`; daemon log checks passed.
- `mise x -- ./gradlew :build-logic:check :architecture-rules:architectureTest :code-rules:architectureTest
  spotlessCheck` - BUILD SUCCESSFUL, content of `1c748510`.
- `mise x -- ./gradlew build` (regression gate) - BUILD SUCCESSFUL, content of `1c748510`.
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` -
  BUILD SUCCESSFUL, `4716a0e4`.
- `scripts/qodana.sh` - first run on `4a78bab1`: exit 255, 1 problem. On `4716a0e4`: exit 0, 0 problems.
- `mise x -- scripts/lint.sh` - exit 0, 18 steps passed, 0 failed, `4716a0e4`.

## Known Stubs

None.

## User Setup Required

None.

## Next Readiness

Ready to ship. At ship the orchestrator checks that the `Functional tests (build-logic)` job passes, that its diagnostics
upload step is skipped and that the run has no `functional-test-diagnostics` artifact.

## Self-Check: PASSED

- The four files exist and the four commits are ancestors of HEAD.
- `MetaspaceExhaustionProbeFunctionalTest.kt` does not exist, and no `*.hprof` file is left in `build-logic/`.
