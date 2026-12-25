---
phase: quick-261225-qlf
plan: 01
subsystem: infra
tags: [governance, build-logic, testkit, documentation]

requires:
  - phase: quick-batch-261225-ky6
    provides: the moved rules of build-logic whose copies and citations this task repoints
provides:
  - JavaVersionFile.kt and MajorVersion.kt as governed paths with their ask rules
  - a current build-logic entry in STRUCTURE.md, a current citation in CONCERNS.md and ADR-0012 without copied counts
  - current line citations in eleven pending todos
  - a Node.js mismatch assertion that fails on a broken version probe and a test of the comment rule of MarkdownOutline
affects: [governed-paths, pending todos of ADR-0029, quick-batch-261225-ky6 pull request]

actuals:
  tokens: 9154
  tasks: 3
  commits: 3

commits: 3
plan_head_before: ccca50a440a8393a417e49fcbe41ebb1f62bf4b3
plan_head_after: a9ac44c9fc761f8fdfd848edf7bcb22b1b2f8d29

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - governance/governed-paths.txt
    - .claude/settings.json
    - .planning/codebase/STRUCTURE.md
    - .planning/codebase/CONCERNS.md
    - docs/adr/0012-dependency-licence-policy.md
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt

key-decisions:
  - "The two files from which checkDaemonJvm takes its rule are governed one by one, not by a glob of the root package"

requirements-completed: [AIDEV-06, INFRA-12, CICD-09]

coverage:
  - id: D1
    description: "JavaVersionFile.kt and MajorVersion.kt are governed paths, and Claude Code asks before an edit of each"
    requirement: "AIDEV-06"
    verification:
      - kind: other
        ref: "exact-line gate of task 1 in 261225-qlf-PLAN.md"
        status: pass
      - kind: integration
        ref: "scripts/governance/test-check-pr.sh"
        status: pass
      - kind: other
        ref: "./gradlew checkClaudeAskRules spotlessCheck"
        status: pass
    human_judgment: false
  - id: D2
    description: "STRUCTURE.md names the files of the build-logic root package, CONCERNS.md cites lines 30-39 of the licence plugin, and CLAUDE.md equals the generator output"
    verification:
      - kind: other
        ref: "second content gate of task 2 in 261225-qlf-PLAN.md"
        status: pass
      - kind: other
        ref: "scripts/lint.sh editorconfig typos vale claude-md link-cycles link-anchors"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0012 states no number of test cases and no number or list of the artifacts with an exception"
    requirement: "CICD-09"
    verification:
      - kind: other
        ref: "second content gate of task 2 in 261225-qlf-PLAN.md"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest"
        status: pass
    human_judgment: false
  - id: D4
    description: "The 39 citation rows of the pending todos name the lines that hold the cited code"
    verification:
      - kind: other
        ref: "citation gate of task 2 in 261225-qlf-PLAN.md"
        status: pass
    human_judgment: false
  - id: D5
    description: "The wrong-.nvmrc case fails when the version probe always fails"
    requirement: "INFRA-12"
    verification:
      - kind: integration
        ref: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt#a Node major different from nvmrc fails verifyNodeVersion naming nvmrc"
        status: pass
      - kind: other
        ref: "planted-fault gate of task 3 in 261225-qlf-PLAN.md"
        status: pass
    human_judgment: false
  - id: D6
    description: "A case fails when MarkdownOutline lets a fence line inside an HTML comment open a fence"
    verification:
      - kind: integration
        ref: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt#a fence line inside an HTML comment does not hide the headings after it"
        status: pass
      - kind: other
        ref: "planted-fault gate of task 3 in 261225-qlf-PLAN.md"
        status: pass
    human_judgment: false

duration: 24min
completed: 2026-12-25
status: complete
---

# Quick task 261225-qlf: repoint the copies and citations that batch 261225-ky6 left stale

**The two files behind `checkDaemonJvm` are governed, the map, ADR-0012 and eleven pending todos point at the current code, and two weak build-logic tests now fail when their behaviour breaks.**

## Performance

- **Started:** 2026-12-25T12:31:34Z
- **Completed:** 2026-12-25T12:55:30Z
- **Tasks:** 3
- **Files modified:** 18

## Task Commits

1. **Task 1: govern the two files from which checkDaemonJvm takes its rule** - `f8acde64` (chore)
2. **Task 2: repoint the map, ADR-0012 and the pending todos** - `6be75e4f` (docs)
3. **Task 3: let the two weak tests hold their behaviour** - `a9ac44c9` (test)

The task 1 verify block ran again on `f8acde64` as the tracer feedback gate and passed. The two governed files changed
through the Edit tool, one edit per file. No file under `build-logic/src/main` differs from 140733e8.

## Red run of task 3

Both faults were planted in a temporary clone that the gate deleted: the version probe always failed
(`BinaryVersion.kt`) and a fence line inside a comment opened a fence (`MarkdownOutline.kt`).

```text
PrTemplateCheckFunctionalTest > a fence line inside an HTML comment does not hide the headings after it() FAILED
    org.gradle.testkit.runner.UnexpectedBuildFailure at PrTemplateCheckFunctionalTest.kt:116
FormattingFunctionalTest > a Node major different from nvmrc fails verifyNodeVersion naming nvmrc() FAILED
    org.opentest4j.AssertionFailedError at FormattingFunctionalTest.kt:80
13 tests completed, 2 failed
```

## Verification

| Command | Result | Commit |
|---|---|---|
| exact-line gate of task 1 (plan, task 1, first command) | `verify: both files are governed and asked for` | `f8acde64` |
| `scripts/governance/test-check-pr.sh` | 165 passed, 0 failed | `f8acde64` |
| `mise x -- ./gradlew checkClaudeAskRules spotlessCheck --console=plain` | BUILD SUCCESSFUL | `f8acde64` |
| citation gate (plan, task 2, first command) | `verify: 39 citations hold` | `6be75e4f` |
| map and ADR gate (plan, task 2, second command) | `verify: the map and ADR-0012 agree with the code` | `6be75e4f` |
| `mise x -- scripts/lint.sh editorconfig typos vale claude-md link-cycles link-anchors` | 6 passed, 0 failed; Vale reported 3 warnings in `docs/agent-skills-survey.md`, a file this task does not change | `6be75e4f` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL; `checkAdrs` and both architecture suites came from the build cache | `6be75e4f` |
| `git diff --quiet 140733e8 -- build-logic/src/main && mise x -- ./gradlew :build-logic:functionalTest --tests '*FormattingFunctionalTest.a Node major different*' --tests '*PrTemplateCheckFunctionalTest' spotlessCheck --console=plain` | BUILD SUCCESSFUL, 13 tests, 0 failures | `a9ac44c9` |
| planted-fault gate (plan, task 3, second command) | `verify: each planted fault fails its own test and no other` | `a9ac44c9` |
| `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL, the four TestKit lanes executed | `a9ac44c9` |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL, 311 tasks: 70 executed, 193 from cache, 48 up to date | `a9ac44c9` |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-qlf" scripts/qodana.sh` | exit 0, 0 problems, analysed HEAD `a9ac44c9` | `a9ac44c9` |

The work directory of the Qodana run is removed. The full `mise x -- scripts/lint.sh` did not run here: the
orchestrator runs it after the merge of `main` (planning decision 11).

## Decisions Made

None beyond the planning decisions of the plan.

## Deviations from Plan

None - plan executed exactly as written.

## Places to report

- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` still cites lines from before the batch: line 334
  `courses.governance.gradle.kts:183` (now 184), line 342 `courses.governance.gradle.kts:186-237` (now 188-238), line
  356 `courses.governance.gradle.kts:42,106-107` (now 43, 107-108) and line 365 `governance/governed-paths.txt:221`
  (now 225).
- The helper-file todo misses five tasks that write a report the same way: `StaleSuppressionCheck.kt`,
  `QodanaProfileCheck.kt`, `DaemonJvmConsistencyCheck.kt`, `VerifyFormatterBinary.kt` and `VerifyNodeVersion.kt`.
- The pull request of the lane needs the `governance-approved` label, because two governed files change.
- Found during execution: `.planning/todos/pending/2026-12-19-close-the-milestone-with-archive-quick.md` cites
  `.planning/STATE.md:179` for the quick task table. The table heading stood on line 180 when the todo was written, on
  257 when the batch started and stands on 249 now. The citation was stale before the batch, so it did not change.

## Next Phase Readiness

The branch is ready for the orchestrator to merge. This task changed neither STATE.md nor ROADMAP.md, and SUMMARY.md is
not committed.

## Self-Check: PASSED

- The commits `f8acde64`, `6be75e4f` and `a9ac44c9` are ancestors of HEAD.
- The 18 files of `files_modified` are the files that the three commits change.
- `git status --porcelain` was empty after the last commit, before this file was written.

## Gap fix after the first verification

The verifier sampled the line citations of every pending todo and found wrong ones in three todos that the plan's table
did not hold. None came from the batch, and all are corrected: `.planning/codebase/CONCERNS.md:148` is now `:142`,
`.planning/STATE.md:179` lost its line number because the table moves with every quick task, and the two amendments of
ADR-0010 are cited at lines 93 and 110, where pull request #310 moved them. This replaces the remark above that the
STATE.md citation stays.
