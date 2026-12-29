---
created: 2026-12-20T12:00:00.000Z
title: Make the shell governed-paths grammar the only implementation
area: ci
severity: minor
files:
  - scripts/governance/governed-paths.sh:9-19
  - governance/governed-paths.txt:10-15
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPaths.kt:7-9
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPaths.kt:46-48
completed: 2026-12-29
status: completed
---

## Problem

The grammar of `governance/governed-paths.txt` is implemented twice: in `scripts/governance/governed-paths.sh:9-19`,
which the hooks and `check-pr.sh` use, and in `GovernedPaths.kt` of build-logic (`:7-9`, `:46-48`), which
`ClaudeSettingsGovernanceCheck` uses; twin tests and a review rule keep them equal. The list header restates the grammar
(`governance/governed-paths.txt:10-15`). This breaks question 2 of ADR-0029. ADR-0029 audit T-41.

## Solution

The author decided on 2026-12-20: one implementation, the shell one; the Gradle check runs it. `ClaudeSettingsGovernanceCheck`
launches `governed-paths.sh` through the `ExecutableOnPath` value source with the file as a task input,
and `GovernedPaths.kt` and its twin tests go. The list header and the task KDoc cite the shell file.

Verification: `./gradlew :build-logic:functionalTest` for the cases of `checkClaudeGovernanceSettings` and `check` with the configuration cache;
the shell test of `governed-paths.sh`; `mise x -- scripts/lint.sh`. Governed paths: the pull request needs the label.
Size M.

## Outcome

Closed in quick task 261229-qay on 2026-12-29.

- `checkClaudeGovernanceSettings` runs `governed_globs` and `first_governed_glob` of `scripts/governance/governed-paths.sh`
  through `ExecutableOnPath`. The library and the list are inputs of the task.
- `GovernedPaths.kt` and `GovernedPathsFormatFunctionalTest` are gone. The case of two equal entries and one malformed list
  stay in the functional tests of the check, and the cases of the grammar stay in `test-check-pr.sh`.
- A missing, broken or silent library, a missing list and a missing `bash` fail the check, each with a test.
