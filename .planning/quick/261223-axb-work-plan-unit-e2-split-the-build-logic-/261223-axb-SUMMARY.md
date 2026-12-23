---
phase: quick-261223-axb
plan: 01
subsystem: tooling
tags: [build-logic, gradle, kotlin, governance, packaging, adr-0029]

requires:
  - phase: quick-261222-x36
    provides: the lint steps that this task runs, including link-anchors and shell-tests-and-isolation
provides:
  - one build-logic package per concern, with the root package holding only ExecutableOnPath and JavaVersionFile
  - governed-paths.txt and ask rules that list the new packages with the same files governed
  - the Gradle code convention on where task logic goes and when a file needs its own governed entry
affects:
  - the other build-logic todos of the work plan, which now name the new packages

tech-stack:
  added: []
  patterns:
    - "Task classes live in the sub-package of io.github.aanbrn.courses.buildlogic named after their one concern"

key-files:
  created:
    - .planning/todos/completed/2026-12-20-split-the-build-logic-packages-by-concern.md
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/
    - governance/governed-paths.txt
    - .claude/settings.json
    - .gitignore
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/STRUCTURE.md

key-decisions:
  - "images, not compose, names the package of ComposeVersions, ContainerImageArguments and ImageReferenceCheck: all three concern the container images of the version catalog"
  - "ImageReferenceCheck is governed by a file entry because its package also holds ungoverned code"
  - ".gitignore gains an exception for the functional tests of the coverage package, so they stay tracked"

requirements-completed: [INFRA-12, AIDEV-06]

duration: 37min
completed: 2026-12-23
status: complete
actuals:
  tokens: 29311
  tasks: 3
  commits: 3
commits: 3
plan_head_before: 99e92030155f6669f28cfe91a70b1a5c09a088ac
plan_head_after: e8f9b6b995023126f9c5c522a2c64420438af1ad
---

# Quick Task 261223-axb: Split the build-logic packages by concern Summary

**The build-logic task classes now live in one package per concern, the functional tests moved along, and the same
build-logic files stay governed.**

## Performance

- **Duration:** about 37 min
- **Started:** 2026-12-23T02:08:19Z
- **Completed:** 2026-12-23T02:45:04Z
- **Tasks:** 3 of 3
- **Files changed:** 82 (243 insertions, 188 deletions)
- `actuals.tokens` is chars/4 of the realized diff (117245 characters).

## Task Commits

1. **Task 1 (tracer): licence checks into a `licences` package** - `d6819b67` (refactor)
2. **Task 2: the rest of the package split** - `82189230` (refactor)
3. **Task 3: citations, records, work plan and todo** - `e8f9b6b9` (docs)

## Final package set

Under `io.github.aanbrn.courses.buildlogic`, the root package holds only `ExecutableOnPath` and `JavaVersionFile`. The
packages are `buildscripts`, `coverage`, `daemonjvm`, `detekt`, `diagrams`, `documents`, `formatting`,
`generatedfiles`, `governance` (the four change-control types), `images`, `licences`, `qodana` and `testfixtures`.

## Governed entries

All paths are under `build-logic/src/main/kotlin/`. The plugin entries (`courses.governance`, `courses.licences`,
`courses.coverage`, `courses.root`, `courses.settings.settings`, `courses.kotlin-library`) are unchanged.

**Before**, with the package prefix `io/github/aanbrn/courses/buildlogic/` left out:

- `governance/**`
- `coverage/**`
- `GitIgnoredPaths.kt`

**After:**

- `buildscripts/**`, `daemonjvm/**`, `detekt/**`, `documents/**`, `generatedfiles/**`, `governance/**`
- `images/ImageReferenceCheck.kt`, `licences/**`, `qodana/**`, `testfixtures/**`
- `coverage/**`
- `formatting/GitIgnoredPaths.kt`

The governed-status gate compared the status of every build-logic file before and after: 81 files, 36 governed, 0 with a
changed status. `.claude/settings.json` changed only in the matching build-logic ask rules, as the author approved.

The pull request touches governed paths and needs the `governance-approved` label.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The pure-move gate and `spotlessCheck` could not both pass as written**

- **Found during:** Task 2
- **Issue:** The new path of `DetektCompilerErrorGate.kt` is shorter, so ktfmt requires the `GATE_SOURCE` declaration of
  `QualityGatesFunctionalTest.kt` on one line. `spotlessCheck` failed until it was joined, and after that the plan's
  literal pure-move gate reported one removed line, `private const val GATE_SOURCE =`.
- **Fix:** The declaration was joined, and the gate was run again with exactly that one removed line excluded. It
  reported 48 renames and no other changed line. Before the join the literal gate passed with the same counts.
- **Files modified:** `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt`
- **Committed in:** `82189230`

**Total deviations:** 1 (a defect in a verify command; no change of scope).

## Verification

| Command or gate | Result | Commit checked |
| --- | --- | --- |
| `mise x -- ./gradlew --console=plain :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.licences.*' --rerun` | BUILD SUCCESSFUL | `d6819b67` content |
| `mise x -- ./gradlew --console=plain checkNotice --rerun checkClaudeAskRules --rerun :contracts-kernel:checkDependencyLicences --rerun` | exit 0 | `d6819b67` content |
| Task 1 pure-move and governed-status gates of the plan | 6 renames, no other changed line; 81 files, 36 governed, 0 changed | `d6819b67` content |
| `mise x -- ./gradlew :build-logic:check --console=plain` and `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL | `d6819b67` and `82189230` content |
| Task 2 layout, package-line, ignore and governed-status gates of the plan | all pass; 72 Kotlin files, none off its directory; no ignored file | `82189230` content |
| Task 2 pure-move gate | adjusted as in Deviations: 48 renames, no other changed line | `82189230` content |
| `mise x -- ./gradlew --console=plain spotlessCheck checkClaudeAskRules :code-rules:architectureTest --tests '*PackageCycleArchitectureTest' --rerun` | exit 0 | `82189230` content |
| Functional tests in the four lanes of `:build-logic:check` | 325 tests, 0 failures, 0 errors, 0 skipped (90, 102, 49, 84) | `82189230` content |
| Task 3 stale-citation gate | no stale citation | `e8f9b6b9` content |
| Task 3 todo line-citation gate | 114 line citations, none shows moved text | `e8f9b6b9` content |
| Other Task 3 gates of the plan (CLAUDE.md, `STRUCTURE.md`, `STACK.md`, conventions, work plan, todo, UP record) | all pass | `e8f9b6b9` content |
| `mise x -- ./gradlew --console=plain checkUpstreamRecords --rerun checkAdrs --rerun` | BUILD SUCCESSFUL | `e8f9b6b9` |
| `scripts/qodana.sh` (own `QODANA_WORK_DIR`) | 0 problems, exit 0 | `e8f9b6b9` |
| `mise x -- scripts/lint.sh` | 18 steps, 18 passed, 0 failed | `e8f9b6b9` |
| Allowlist gate and clean-tree gate of the plan | exit 0 | `e8f9b6b9` |
| `mise x -- ./gradlew :build-logic:check build --console=plain` | BUILD SUCCESSFUL | `e8f9b6b9` |

## Issues Encountered

None beyond the deviation above.

## Next Phase Readiness

The branch is ready for the orchestrator to merge. The build-logic todos that depend on this split cite the new paths.

## Self-Check: PASSED

- FOUND: `d6819b67`, `82189230`, `e8f9b6b9` are ancestors of HEAD.
- FOUND: `.planning/todos/completed/2026-12-20-split-the-build-logic-packages-by-concern.md`.
- FOUND: the package directories of the final package set under `build-logic/src/main/kotlin/`.
