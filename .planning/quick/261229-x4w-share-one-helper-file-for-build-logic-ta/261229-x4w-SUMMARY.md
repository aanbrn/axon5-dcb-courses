---
phase: quick-261229-x4w
plan: 01
subsystem: infra
tags: [gradle, build-logic, testkit, governance, qodana]

requires:
  - phase: quick-261229-x4w plan
    provides: the texts S1 to S3, T1 and the comparison script P1
provides:
  - one implementation of the problem report and of the failure of the build-logic checks (ProblemReport.kt)
  - one implementation of the lookup of a missing input file and of the JSON read error (InputFiles.kt)
affects: [build-logic checks, governed paths]

estimate:
  tokens: 45000
actuals:
  tokens: 17130
  tasks: 3
  commits: 4
commits: 4
plan_head_before: 3df69b1301dd1b7979de95344ec1912e6063742b
plan_head_after: 4563969b889955dded7a6e8b27917dfe5a5f99ab

tech-stack:
  added: []
  patterns:
    - "A check reports through reportProblems, or fails through failOnProblems when it writes no report"
    - "A task reads a declared input that can be missing or malformed through requiredFile and parseJson"

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ProblemReport.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/InputFiles.kt
  modified:
    - governance/governed-paths.txt
    - .claude/settings.json
    - scripts/governance/test-check-pr.sh
    - .planning/codebase/STRUCTURE.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "failOnProblems builds its lines with buildList, not with list concatenation as in text S1, because Qodana
    reports the concatenation (CollectionConcatenationToBuildCollection)"

requirements-completed: [INFRA-12, AIDEV-06]

coverage:
  - id: D1
    description: "One function writes the problem report of a check and one builds its failure"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "NoticeCheckFunctionalTest#every problem stands in the report and in the failure, which ends with the way to
          fix them"
        status: pass
      - kind: other
        ref: "git grep -l -e 'fun failureMessage' -e 'fun existing' -- build-logic/src/main (no match)"
        status: pass
    human_judgment: false
  - id: D2
    description: "A missing input file and invalid JSON each fail with one wording from one function"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "DependencyLicenceCheckFunctionalTest#an SBOM or a policy that is not valid JSON fails naming the file"
        status: pass
    human_judgment: false
  - id: D3
    description: "Every changed task fails and reports as before, on planted defects and on the clean tree"
    requirement: INFRA-12
    verification:
      - kind: other
        ref: "python3 -I compare-reports.py <clone> 42dffe8c 4563969b (42 cases, the same at every commit)"
        status: pass
    human_judgment: false
  - id: D4
    description: "Inputs, outputs and cacheability of every task are unchanged"
    requirement: INFRA-12
    verification:
      - kind: other
        ref: "git diff --exit-code --stat -G'^ *@[A-Za-z]' 8396ff1f HEAD -- build-logic/src/main (empty)"
        status: pass
    human_judgment: false
  - id: D5
    description: "Both helper files are governed: an ask rule each and the governance-approved label for a change"
    requirement: AIDEV-06
    verification:
      - kind: other
        ref: "mise x -- bash scripts/governance/test-check-pr.sh (172 passed, 0 failed)"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkClaudeGovernanceSettings"
        status: pass
    human_judgment: false
  - id: D6
    description: "The map names the helpers, the todo is closed and unit E12 is marked as done"
    verification:
      - kind: other
        ref: "git ls-files '.planning/todos/*share-one-helper-file*' (one path, under completed/)"
        status: pass
    human_judgment: false

duration: 114min
completed: 2026-12-30
status: complete
---

# Quick Task 261229-x4w: Shared reports and file reads of the build-logic checks Summary

**The build-logic checks write their reports, build their failures and read their input files through
`ProblemReport.kt` and `InputFiles.kt`, with the same failure and report text as before in all 42 compared cases.**

## Performance

- **Duration:** 114 min, mostly Gradle, Qodana and lint runs on a loaded machine
- **Started:** 2026-12-29T23:15:11Z
- **Completed:** 2026-12-30T01:09:46Z
- **Tasks:** 3
- **Files changed:** 30, without this summary (302 insertions, 365 deletions)

`actuals.tokens` is the character count of `git diff 3df69b13 4563969b` divided by four.

## Accomplishments

- Two helper files in the root package of build-logic hold the report and failure form, the lookup of a missing input
  file and the JSON error. Sixteen classes call them. `GeneratedFileCheck` and `RenderDiagrams` changed only their
  repository-relative path, which now comes from the Kotlin standard library.
- Both files are governed, with an ask rule each and a boundary case in `test-check-pr.sh`.
- Two new functional tests pin the whole form of a report with two problems and the failure for invalid JSON.

## Task Commits

1. **Task 1: the licence checks and the daemon JVM check, with both helpers** - `f790d733` (refactor)
2. **Task 2: the other checks** - `a7ea0ba3` (refactor)
3. **Task 3: the map, the todo and the work plan** - `d15f3c2f` (docs)
4. **Qodana fix found in task 3** - `4563969b` (refactor)

## Decisions Made

None beyond the plan, except the list builder of the deviation below.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Qodana reported a finding in the text S1 of `failOnProblems`**

- **Found during:** Task 3, the first Qodana run, on `d15f3c2f` (exit 255, 1 problem, Moderate).
- **Issue:** `CollectionConcatenationToBuildCollection` at `ProblemReport.kt:34:21`.
- **Fix:** the lines of the failure are built with `buildList`. The text of the failure is the same. `ProblemReport.kt`
  therefore differs from text S1 in this one statement. No check, profile or baseline changed.
- **Committed in:** `4563969b`
- **Verification:** `:build-logic:check`, the build, Qodana, both lint halves and P1 ran again on this content.

**Total deviations:** 1 auto-fixed. **Impact on plan:** one statement of S1 differs.

## Issues Encountered

- The first `:build-logic:check` of task 1 failed with a `TimeoutException` of the 8-minute test timeout in
  `CiMavenMirrorFunctionalTest` (`with the init script the declared repositories follow the mirror in their original
  order`, lane 1, 1 of 95 tests) at a load average near 80. The test uses none of the changed code. The same command on
  the same content passed afterwards (BUILD SUCCESSFUL in 1m 14s, 95 tests, 0 failures). No test or timeout changed.

## Places left on purpose

- `CoverageSummary`, `GenerateUpstreamIndex`, `ExportUpstreamRecords`, `ComposeVersions`, `VerifyFormatterBinary`,
  `VerifyNodeVersion`, `QodanaConfigurationCheck`, `DaemonJvmConsistencyCheck`, `StaleSuppressionManifest` and
  `GeneratedFileCheck` write a text of their own and no list of problems, so they keep their own write.
- `StaleSuppressionManifest` reads JSON that the build itself wrote, so it needs no message for invalid JSON.
- `StaleSuppressionCheck` looks up a report that may be absent, which is no missing file.
- "must hold a JSON object" and "is not a JSON object" stay different, because this task changes no message.

## Changes after the verification

The verifier passed the task 6 of 6. Three remarks were taken: a fifth path built by hand in `StaleSuppressionVariants`
now uses `invariantSeparatorsPathString`, a comment in `test-check-pr.sh` no longer says that every check goes through
the helpers, and unit E12 of the work plan names the files as they are.

## Verification

Every Gradle call also had `--no-watch-fs --console=plain`.

| Command | Result | Commit or content |
| ------- | ------ | ----------------- |
| `mise x -- ./gradlew :build-logic:functionalTest --tests '*NoticeCheckFunctionalTest' --tests '*DependencyLicenceCheckFunctionalTest' --tests '*DaemonJvmCheckFunctionalTest'` | BUILD SUCCESSFUL, 35 tests, 0 failures | `3df69b13` with the new tests, old production code |
| `mise x -- bash scripts/governance/test-check-pr.sh` | exit 1, 170 passed, 2 failed (the two new boundary cases) | `3df69b13` with the new cases, old list |
| `mise x -- bash scripts/governance/test-check-pr.sh` | exit 0, 172 passed, 0 failed | `f790d733` |
| `mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | first run BUILD FAILED (the timeout above), second run BUILD SUCCESSFUL | `f790d733` |
| `mise x -- ./gradlew build` | BUILD SUCCESSFUL | `f790d733` |
| `mise x -- ./gradlew :build-logic:functionalTest --tests '*DiagramsFunctionalTest'` | BUILD SUCCESSFUL, 17 tests, 0 failures | `f790d733` with the sharper assertion |
| `mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | BUILD SUCCESSFUL, 344 functional tests, 0 failures | `a7ea0ba3` |
| `mise x -- ./gradlew build` | BUILD SUCCESSFUL | `a7ea0ba3` |
| `mise x -- ./gradlew spotlessCheck` | BUILD SUCCESSFUL | `d15f3c2f` |
| `python3 -I compare-reports.py <clone> 42dffe8c d15f3c2f` | exit 0, "42 cases, the same at every commit" | `d15f3c2f` |
| `scripts/qodana.sh` | exit 255, 1 problem, HEAD `d15f3c2f` | `d15f3c2f` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 18 passed | `d15f3c2f` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0, 1 passed | `d15f3c2f` |
| `mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | BUILD SUCCESSFUL, 344 functional tests, 0 failures | `4563969b` |
| `mise x -- ./gradlew build` | BUILD SUCCESSFUL | `4563969b` |
| `scripts/qodana.sh` | exit 0, 0 problems, HEAD `4563969b` | `4563969b` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 18 passed | `4563969b` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0, 1 passed | `4563969b` |
| `python3 -I compare-reports.py <clone> 42dffe8c 4563969b` | exit 0, "42 cases, the same at every commit" | `4563969b` |

P1 compared with `42dffe8c`, the merge base with `origin/main`, because `main` moved past `8396ff1f`.

The acceptance criteria of tasks 2 and 3 hold on `4563969b`: no `failureMessage` or `existing` function is left,
`JsonSlurper()` stands in `InputFiles.kt` and `StaleSuppressionManifest.kt` only, no annotation changed, the todo lies
under `completed/`, and the work plan entry names this task. `generate-claude-md` left `.claude/CLAUDE.md` unchanged.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- `.planning/STATE.md` line 185 still links the todo under `pending/`. The orchestrator updates it, as the plan says.
- STATE.md, ROADMAP.md and the requirement marks are untouched.
- The pull request changes governed files, so it needs the `governance-approved` label.

## Self-Check: PASSED

`ProblemReport.kt`, `InputFiles.kt` and the completed todo exist. The commits `f790d733`, `a7ea0ba3`, `d15f3c2f` and
`4563969b` are ancestors of `HEAD`.

---
*Quick task: 261229-x4w*
*Completed: 2026-12-30*
