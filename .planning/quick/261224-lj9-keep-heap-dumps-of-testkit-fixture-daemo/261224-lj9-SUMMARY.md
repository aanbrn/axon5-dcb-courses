---
phase: quick-261224-lj9
plan: 01
subsystem: testing
tags: [gradle-testkit, heap-dump, jvm-flags, build-logic, adr]

requires:
  - phase: quick-261224-jk2
    provides: GradleFixture as the owner of the fixture daemon JVM arguments and ADR-0033's amendment of 2026-12-24
provides:
  - "TestKit fixture daemons write no heap dump on OutOfMemoryError, so an exhaustion leaves no .hprof in build-logic/"
  - "ADR-0033's amendment of 2026-12-24 records the dump left out and why it is not moved"
affects: [build-logic functional tests]

actuals:
  tokens: 4101
  tasks: 2
  commits: 2

commits: 2
plan_head_before: d5c1b06c305eb3ca40495852f5cd9371623f8646
plan_head_after: ac96bd06c7322ab891106b0cca7f5ae62ff3a2c3

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureDaemonJvmFunctionalTest.kt
    - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
    - .planning/codebase/TESTING.md
    - .planning/codebase/CONCERNS.md
    - .planning/quick/261224-jk2-raise-the-metaspace-of-the-testkit-fixtu/deferred-items.md

key-decisions:
  - "The fixture daemons leave the heap dump out instead of moving it into a git-ignored directory (D-01)"
  - "No .gitignore entry: after D-01 no JVM that the builds start asks for a heap dump (D-02)"

requirements-completed: [INFRA-12, DOC-03]

coverage:
  - id: D1
    description: "A fixture daemon asks for no heap dump and keeps the raised ceiling, the heap defaults and the exit flag"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "build-logic GradleFixtureDaemonJvmFunctionalTest"
        status: pass
    human_judgment: false
  - id: D2
    description: "A test's own daemon JVM arguments still reach its daemon"
    verification:
      - kind: integration
        ref: "build-logic ExecutableOnPathFunctionalTest"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0033, TESTING.md, CONCERNS.md and the jk2 deferred item describe the fixture daemon arguments as they are"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "The text gates only prove that the expected words are present or gone; whether the text is right is read by a reviewer"

duration: 28min
completed: 2026-12-24
status: complete
---

# Quick Task 261224-lj9: Heap dumps of TestKit fixture daemons Summary

**TestKit fixture daemons no longer write a heap dump, so a daemon that runs out of memory leaves no file of a few hundred MB as an untracked file in `build-logic/`**

## Performance

- **Duration:** 28 min
- **Started:** 2026-12-24T08:50:42Z
- **Completed:** 2026-12-24T09:18:50Z
- **Tasks:** 2
- **Files modified:** 6

## Accomplishments

- `FIXTURE_DAEMON_JVM_ARGUMENTS` in `GradleFixture` holds the heap, the class-metadata ceiling and the exit flag only; its
  KDoc says why the dump is left out.
- `GradleFixtureDaemonJvmFunctionalTest` reads `HeapDumpOnOutOfMemoryError` as `false` from inside a fixture daemon.
- ADR-0033, `TESTING.md` and `CONCERNS.md` match the code, and the deferred item of quick task 261224-jk2 is resolved.

## RED evidence

After the test change and before the code change, the focused run failed with one test completed and one failed, at
`GradleFixtureDaemonJvmFunctionalTest.kt:60`:

`org.opentest4j.AssertionFailedError: expected:<false> but was:<true>`

The same command passed after the flag was removed.

## Task Commits

1. **Task 1: Leave the heap dump out of every fixture daemon** - `aa6d47c2` (fix)
2. **Task 2: Record the decision, update the map, close the deferred item** - `ac96bd06` (docs)

The plan asked for one commit for Task 1, so the red state has no commit of its own.

## Why the CONCERNS.md entry was removed

The Known Bugs entry on the out-of-memory errors of `:build-logic:functionalTestLane2` is gone.

- The cause is identified for two occurrences only: quick task 261222-nt3 and CI run 51528835720 ran out of Metaspace in a
  fixture daemon, and ADR-0033 raised that ceiling.
- The 2026-12-05 occurrence (quick task 261205-k9d) and the 261220-b9r occurrence never had their memory area identified.
- A recurrence of either memory area now ends the fixture daemon at its first OutOfMemoryError, which meets ADR-0033's
  trigger for a fixture daemon that disappears during a build.
- The side issue of the entry, the untracked dump, is resolved by this task.
- The entry also advised `maxHeapSize` on the lane tasks if the lane JVM ran out. ADR-0033's trigger covers fixture
  daemons only.

## Decisions Made

None beyond the plan's D-01 to D-07.

## Deviations from Plan

**1. Commit trailer.** The dispatch prompt asked for `Co-Authored-By: Claude Opus 5.5`. Both commits carry
`Co-Authored-By: Claude Sonnet 5.6`, the model that wrote them and the line the harness asks for.

Otherwise the plan was executed as written. The first run of the Task 1 verify block failed on `spotlessKotlinCheck`
(KDoc line wrapping). `spotlessApply` fixed it, as the plan says, and the whole block ran again.

## Issues Encountered

- The closing Qodana run used a work directory of its own, so it downloaded every dependency again and took about 13
  minutes. The directory (3.1 GB under `~/.cache/axon5-dcb-courses/`) was removed afterwards.

## Verification

| Command | Result | Commit |
|---|---|---|
| `mise x -- ./gradlew :build-logic:functionalTest --tests "*.GradleFixtureDaemonJvmFunctionalTest" --console=plain` | RED as above, then `BUILD SUCCESSFUL` | content of `aa6d47c2` |
| `mise x -- ./gradlew :build-logic:functionalTest --tests "*.GradleFixtureDaemonJvmFunctionalTest" --tests "*.ExecutableOnPathFunctionalTest" --console=plain` | `BUILD SUCCESSFUL` | content of `aa6d47c2` |
| `mise x -- ./gradlew :build-logic:check :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | content of `aa6d47c2` |
| `mise x -- ./gradlew build --console=plain` | `BUILD SUCCESSFUL` | content of `aa6d47c2` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL` | `ac96bd06` |
| `scripts/qodana.sh` | exit 0, 0 problems, analysed HEAD `ac96bd06` | `ac96bd06` |
| `mise x -- scripts/lint.sh` | 18 steps passed, 0 failed, 0 skipped | `ac96bd06` |

The four lanes executed in the first run of the Task 1 block: 326 tests, no failure, no error, none skipped. That content
differs from `aa6d47c2` only in KDoc line wrapping, so the lanes were `UP-TO-DATE` in the passing run. No `.hprof` file
exists in the worktree.

The Task 2 verify block, with its text gates and the check of the generated-section sources, ran after the last commit
and printed `ALL GATES PASSED`.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- At ship, the pull request's `Functional tests (build-logic)` job runs the suite, as the plan's verification says.
- The evidence dump of quick task 261222-nt3 under `build-logic/build/tmp/nt3-evidence/` of the main checkout is
  git-ignored and was not touched.

## Self-Check: PASSED

- `aa6d47c2` and `ac96bd06` are ancestors of HEAD.
- The six modified files and this SUMMARY exist.
