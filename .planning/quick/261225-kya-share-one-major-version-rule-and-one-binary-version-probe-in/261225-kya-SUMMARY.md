---
phase: quick-261225-kya
plan: 01
subsystem: infra
tags: [gradle, build-logic, testkit, nodejs, java-version]

requires: []
provides:
  - "majorVersionOrNull in MajorVersion.kt, the one rule for the major version of a version text"
  - "ExecOperations.binaryVersion in formatting/BinaryVersion.kt, the one --version probe"
affects: [build-logic, governance]

actuals:
  tokens: 4400
  tasks: 1
  commits: 1
plan_head_before: 2651acfdd1456074c8ac970d576945be68023a4e
plan_head_after: 65f7a582fa4935eb8b329220cfc0875e0ad64993

tech-stack:
  added: []
  patterns: ["a shared probe throws and each task gives it its own message"]

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmCheckFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt
    - docs/upstream/0016-detekt-compiler-plugins.md

key-decisions:
  - "VerifyNodeVersion stays a task of its own; only the probe is shared (plan decision 1)"
  - "Each rule gets a file of its own, MajorVersion.kt and BinaryVersion.kt, instead of JavaVersionFile.kt and VerifyFormatterBinary.kt as the item names them (plan decision 5)"
  - "JavaVersionFile.kt and MajorVersion.kt belong on the governed list; the follow-up task of the batch adds them (plan decision 6)"

requirements-completed: [INFRA-09, INFRA-12]

coverage:
  - id: D1
    description: "Only MajorVersion.kt cuts a version text at its first dot in the main sources of build-logic"
    requirement: INFRA-09
    verification:
      - kind: other
        ref: "test \"$(grep -rlF \"substringBefore('.')\" build-logic/src/main)\" = .../buildlogic/MajorVersion.kt"
        status: pass
    human_judgment: false
  - id: D2
    description: "Only BinaryVersion.kt runs a binary with --version in the main sources of build-logic"
    requirement: INFRA-12
    verification:
      - kind: other
        ref: "test \"$(grep -rlF '\"--version\"' build-logic/src/main)\" = .../formatting/BinaryVersion.kt"
        status: pass
    human_judgment: false
  - id: D3
    description: "verifyNodeVersion fails on another major in .nvmrc and on a .nvmrc without a major version"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "FormattingFunctionalTest#a Node major different from nvmrc fails verifyNodeVersion naming nvmrc"
        status: pass
      - kind: integration
        ref: "FormattingFunctionalTest#an nvmrc without a major version fails verifyNodeVersion with its text"
        status: pass
    human_judgment: false
  - id: D4
    description: "verifyNodeVersion and verifyTaplo fail with their own mise install hint when the binary is missing or exits with an error"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "ExecutableOnPathFunctionalTest#a node and a taplo that exit with an error fail their checks with a mise install hint"
        status: pass
      - kind: integration
        ref: "ExecutableOnPathFunctionalTest#without node on PATH configuration succeeds and verifyNodeVersion fails before Prettier"
        status: pass
      - kind: integration
        ref: "FormattingFunctionalTest#a missing taplo fails the TOML tasks with a mise install hint but not configuration"
        status: pass
    human_judgment: false
  - id: D5
    description: "checkDaemonJvm reports a non-numeric .java-version with the message of readJavaMajorVersion"
    requirement: INFRA-09
    verification:
      - kind: integration
        ref: "DaemonJvmCheckFunctionalTest#a non-numeric java-version fails naming the file"
        status: pass
    human_judgment: false
  - id: D6
    description: "UP-0016 lists BinaryVersion.kt as the one probe with its marker"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkUpstreamRecords --console=plain"
        status: pass
    human_judgment: false
  - id: D7
    description: "The governed entries and ask rules of JavaVersionFile.kt and MajorVersion.kt are handed to the follow-up task of the batch"
    verification: []
    human_judgment: true
    rationale: "A hand-over in this SUMMARY; the follow-up task has to add the entries before the pull request of the batch merges"

duration: 53min
completed: 2026-12-25
status: complete
---

# Quick 261225-kya: One major-version rule and one binary-version probe in build-logic

**`MajorVersion.kt` now holds how a major version is read and `formatting/BinaryVersion.kt` how a binary is asked for its
version; `checkDaemonJvm`, `verifyNodeVersion` and the formatter guards use them and repeat neither.**

## Performance

- **Duration:** 53 min, of which Qodana took about 40 min (a fresh work directory downloads every dependency)
- **Started:** 2026-12-25T09:33:54Z
- **Completed:** 2026-12-25T10:27:14Z
- **Tasks:** 1 of 1
- **Files:** 10 (2 created, 8 modified)

## Accomplishments

- `JavaVersionFile.kt` keeps only the reading of `.java-version`; `VerifyFormatterBinary.kt` only its task.
- `verifyNodeVersion` and the formatter guards turn "no binary", "does not start" and "exits with an error" into one
  failure each, and keep the cause of a failed start.
- Two new TestKit cases pin behavior that no test covered: a `.nvmrc` without a major version, and a binary that exits
  with an error.

## Task Commits

1. **Task 1: Read major versions through MajorVersion.kt and binary versions through BinaryVersion.kt only** -
   `65f7a582` (refactor)

This SUMMARY.md is not committed; PLAN.md came with the base commit and STATE.md was not touched.

## RED evidence

Before the change, `:build-logic:functionalTest` with the three filters of step 1 ran 12 tests and 1 failed,
`DaemonJvmCheckFunctionalTest > a non-numeric java-version fails naming the file()`, on the changed message. The two new
cases passed before the change, as the plan expects. Plan decision 8 asks for one commit, so there is no `test(...)`
commit.

## Verification

All on the content of commit `65f7a582`. The first five ran on the staged content before the commit; nothing changed
between them and the commit.

| Command | Result |
|---|---|
| `test "$(grep -rlF "substringBefore('.')" build-logic/src/main)" = build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt && echo ...` | pass, printed its `verify:` line |
| `test "$(grep -rlF '"--version"' build-logic/src/main)" = build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt && echo ...` | pass, printed its `verify:` line |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords checkBuildScripts checkDaemonJvm verifyNodeVersion :build-logic:functionalTest --tests '*DaemonJvmCheckFunctionalTest' --tests '*FormattingFunctionalTest' --tests '*ExecutableOnPathFunctionalTest' --tests '*ConventionsFunctionalTest*java-version*' --console=plain` | first run failed (`spotlessKotlinCheck`, see Issues); second run `BUILD SUCCESSFUL in 1m 40s`, 32 tests, 0 failed, 0 skipped |
| `mise x -- ./gradlew :build-logic:check --console=plain` | `BUILD SUCCESSFUL in 6m 14s` |
| `mise x -- ./gradlew build --console=plain` | `BUILD SUCCESSFUL in 2m 26s`, 311 actionable tasks |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-kya" scripts/qodana.sh` | exit 0, `0 problem detected`, `analysing the committed HEAD 65f7a582` |

The Qodana work directory of this item is removed. `scripts/lint.sh` was not run here; the plan leaves it to the
orchestrator before the push of the batch branch.

## Decisions Made

- **Plan decision 5, a departure from the file names of the item.** The item names `JavaVersionFile` and
  `VerifyFormatterBinary` as the owners. `VerifyNodeVersion` uses both rules, so each rule has a file of its own:
  `MajorVersion.kt` in the root package, `BinaryVersion.kt` in the formatting package. No file is renamed.
- **Plan decision 6.** `JavaVersionFile.kt` and `MajorVersion.kt` belong on the governed list, because the governed
  `checkDaemonJvm` now reads `.java-version` through them. This item does not write the entries, because
  261225-ky7 edits the governed list. The cost: every later edit of either file asks the author and needs the
  `governance-approved` label.

## Deviations from Plan

The plan's steps were followed. Two points differ from what the dispatch or the plan says:

- **Commit attribution.** The executor brief asks for `Co-Authored-By: Claude Opus 5.6`. The commit carries
  `Claude Sonnet 5.6`, the model that wrote it and the line that the session's attribution instruction gives.
- **One edge of `.nvmrc`.** `v 24`, with a space after the prefix, now reads as 24; before it failed. The shared rule
  trims its text, and the plan asks `nodeMajor` to remove the prefix and call it. No other input reads differently.

## Issues Encountered

- `spotlessKotlinCheck` failed once on `BinaryVersion.kt` (a KDoc line wrap and a missing trailing comma). Fixed with the
  Edit tool; no `spotlessApply` ran.

## Left for the follow-up task of the batch

1. `governance/governed-paths.txt`, next to the entry of `SecureXml.kt` that 261225-ky7 adds:

   ```
   build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt
   build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt
   ```

   The comment of that section (the lines above `courses.governance.gradle.kts`) names the files that are listed by file,
   so it gains both names.

2. `.claude/settings.json`, in the same commit, at the matching place:

   ```
   "Edit(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt)",
   "Edit(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt)",
   ```

   `./gradlew checkClaudeAskRules` proves the pairs.

3. The two new entries move the lines below them by two, so the line citations in the two todos that the plan of
   261225-ky7 names for its own shift move on by two more.

## Places outside the item's files that cite or copy a moved rule

No other place copies the major-version rule or the probe. `git grep` finds `substringBefore('.')` in
`backend/architecture-rules/.../SliceArchitectureTest.kt` (lines 43 and 136), which cuts package names, not versions.

- `.planning/codebase/STRUCTURE.md:113` says the root package of build-logic holds only the shared helpers
  `ExecutableOnPath.kt` and `JavaVersionFile.kt`. `MajorVersion.kt` joins them. **This line is now wrong.**
- `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`, front matter and
  text:
  - `DaemonJvmConsistencyCheck.kt:60-61` (`existing`) is now `61-62`.
  - Its list of report writers lacks `DaemonJvmConsistencyCheck.kt:55-58`, `formatting/VerifyFormatterBinary.kt:49-52`
    and `formatting/VerifyNodeVersion.kt:55-58` (lines as of `65f7a582`).
- `.planning/todos/pending/2026-12-20-share-one-major-version-rule-and-one-binary-version-probe-in.md` is the todo of this
  item; its line citations describe the code before the change.
- `.planning/codebase/CONVENTIONS.md` (lines 296-298 and 408-423), `.planning/codebase/STACK.md` (lines 41-46) and the
  generated `.claude/CLAUDE.md` cite the existing files; what they say stays true.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` (line 323), the files of phases 01 and 02, ADR-0033 and
  `.planning/debug/` cite the files as planning or history records; they stay.

The pull request of the batch needs the `governance-approved` label, because `DaemonJvmConsistencyCheck.kt` is governed.

## Known Stubs

None.

## User Setup Required

None.

---
*Quick task: 261225-kya*
*Completed: 2026-12-25*

## Self-Check: PASSED

`MajorVersion.kt` and `formatting/BinaryVersion.kt` exist and are part of commit `65f7a582`, which is `HEAD`.
`git status --porcelain` listed nothing after the last gate.
