---
phase: quick-261227-q0j
plan: 01
subsystem: infra
tags: [gradle, build-logic, convention-plugins, spotless, konsist, governance]

requires:
  - phase: quick-261227-m9k
    provides: the base branch, merged as pull request 347
provides:
  - courses.formatting, courses.diagrams and courses.compose-versions in place of courses.root
  - ExcludedDirectories as the one list of excluded directory names
  - the Kotlin scripts of the architecture rules handed over by the build
affects: [work plan units E9, E10 and E11]

actuals:
  tokens: 13071
  tasks: 3
  commits: 5
plan_head_before: 3015c0accbcc1acbbfbfde80a68bcf8091816bf2
plan_head_after: 72dab9f7d0e7f23a4e60ef4184090477963a58f3

tech-stack:
  added: []
  patterns:
    - "A CommandLineArgumentProvider hands the files of a declared task input to the test JVM, so no test walks the repository a second time"

key-files:
  created:
    - build-logic/src/main/kotlin/courses.diagrams.gradle.kts
    - build-logic/src/main/kotlin/courses.compose-versions.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ExcludedDirectories.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/architecturetests/KotlinScriptArguments.kt
  modified:
    - build-logic/src/main/kotlin/courses.formatting.gradle.kts
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
    - build.gradle.kts
    - backend/architecture-rules/build.gradle.kts
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
    - governance/governed-paths.txt
    - .claude/settings.json
    - scripts/governance/test-check-pr.sh

key-decisions:
  - "The root build.gradle.kts, not a plugin, makes check depend on the check of build-logic"
  - "updateDaemonJvm stands in courses.governance right after checkDaemonJvm"
  - ":code-rules gets the Kotlin scripts through the system property courses.kotlinScripts and keeps no directory list"

patterns-established:
  - "A scan of the build excludes ExcludedDirectories.PATTERNS and states only what it leaves out on its own"

requirements-completed: [INFRA-12]

coverage:
  - id: D1
    description: "One plugin per concern replaces courses.root, with the same tasks, the same task graph and the same scanned files"
    requirement: "INFRA-12"
    verification:
      - kind: integration
        ref: "before and after capture, then bash compare.sh with the two sources of Task 2 as the only added files"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew build --console=plain"
        status: pass
    human_judgment: false
  - id: D2
    description: "The excluded directories are written once, and checkBuildScripts skips a gradle-profiler directory"
    verification:
      - kind: integration
        ref: "BuildScriptLintCheckFunctionalTest#generated and tool-owned directories are not scanned"
        status: pass
    human_judgment: false
  - id: D3
    description: "The architecture rules read the Kotlin scripts that their task declares as inputs"
    verification:
      - kind: integration
        ref: "ArchitectureTestInputsFunctionalTest#the rules get the Kotlin scripts outside hidden, build and profiler directories"
        status: pass
      - kind: integration
        ref: "ArchitectureTestInputsFunctionalTest#editing a Kotlin script outside the module runs the architecture tests again"
        status: pass
    human_judgment: false
  - id: D4
    description: "The three new plugins and ExcludedDirectories.kt are governed"
    verification:
      - kind: other
        ref: "mise x -- scripts/governance/test-check-pr.sh"
        status: pass
    human_judgment: false
  - id: D5
    description: "ADRs, codebase map, verify-before-commit, work plan and the two closed todos name what holds what now"
    verification:
      - kind: other
        ref: "git grep gate for the old plugin name over the living files"
        status: pass
    human_judgment: true
    rationale: "A grep proves that the old name is gone, not that the new wording is right and clear"

duration: 72min
completed: 2026-12-27
status: complete
---

# Quick task 261227-q0j: split courses.root Summary

**`courses.root` is now `courses.formatting`, `courses.diagrams` and `courses.compose-versions`, the excluded directory
names are written once in `ExcludedDirectories`, and the architecture rules take their Kotlin scripts from the build.**

## Performance

- **Duration:** 72 min
- **Started:** 2026-12-27T13:17:55Z
- **Completed:** 2026-12-27T14:29:51Z
- **Tasks:** 3
- **Files changed:** 42

## Task Commits

1. **Task 1, the split:** `4fdf0f6c` (refactor)
2. **Task 2, the one list:** `34cca89d` (refactor, tests and code in one commit)
3. **Task 3, ADRs:** `71ce8d2d` (docs)
4. **Task 3, planning and skill:** `b0c2979c` (docs)
5. **Head comment of courses.architecture-tests:** `72dab9f7` (docs)

## Verification

Task 1, on the content of `4fdf0f6c`:

- `mise x -- ./gradlew :build-logic:check --console=plain`: exit 0.
- `mise x -- ./gradlew build --console=plain`: exit 0, after a first run failed `spotlessKotlinCheck` on one KDoc.
- `mise x -- ./gradlew :build-logic:check build --console=plain` (tracer gate): exit 0.
- Before and after capture, `bash compare.sh`: exit 0.
- `mise x -- scripts/governance/test-check-pr.sh`: exit 0, 167 passed.
- `mise x -- scripts/ci/test-functional-test-inputs.sh`: exit 0, 162 passed.

Task 2, on the content of `34cca89d`:

- The new tests before the change (`:build-logic:functionalTest` with the two classes): 14 tests, 2 failed, as
  expected. They were the profiler-directory case of `checkBuildScripts` and the test of the script property. The test
  of an edited script passed already, because the old input tree held the scripts.
- `mise x -- ./gradlew :build-logic:check :code-rules:check :architecture-rules:check --console=plain` (`--continue` on
  the rerun): exit 0, after detekt reported `StringShouldBeRawString` in the new test.
- `mise x -- ./gradlew build --console=plain`: exit 0, after a first run failed `spotlessKotlinCheck` on three KDocs.
- `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain && git diff --exit-code -- docs/catalogues`:
  exit 0.
- Fresh after capture, `bash compare.sh` with `ExcludedDirectories.kt` and `KotlinScriptArguments.kt`: exit 0.
- `git grep` for the literals `"**/build/**"` and `"**/node_modules/**"` in `*.kts` and `*.kt`: no line.
- `git ls-files` below `.gsd`, `gradle-user-home` and `profile-out*`: no file.
- `mise x -- scripts/governance/test-check-pr.sh`: exit 0, 168 passed.
- `QODANA_WORK_DIR="$HOME/.cache/261227-q0j-qodana" mise x -- scripts/qodana.sh`: exit 0, 0 problems.

Task 3 and the closing gates:

- `mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords checkClaudeGovernanceSettings checkGsdConfigPolicy
checkToolingInventory --console=plain`: exit 0, before `71ce8d2d`.
- `mise x -- ./gradlew build --console=plain`: exit 0, on the content of `72dab9f7`.
- `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: exit 0, 17 steps passed, on `72dab9f7`.
- `mise x -- scripts/lint.sh shell-tests-and-isolation`: exit 0, 1 step passed, on `72dab9f7`.
- `QODANA_WORK_DIR="$HOME/.cache/261227-q0j-qodana" mise x -- scripts/qodana.sh`: exit 0, 0 problems, on `72dab9f7`.
- The three gates of Task 3 (old plugin name, `GeneratedFileCheck` lines of the codebase map, both todos completed):
  pass, on `72dab9f7`.

## Decisions Made

Followed the planning decisions. In ADR-0033 the sentence that lane 1 holds the two included-mode classes is gone, because
one class is left.

## Deviations from Plan

**1. [Rule 1] A fifth commit for the head comment**

- **Found during:** Task 3, rereading the plan for the todo outcome.
- **Issue:** the plan asks for two reasons why the input tree may leave out the profiler directories. The comment in
  `34cca89d` gave only one (git tracks nothing there).
- **Fix:** added that no `.kt` file lies below a `src` directory there.
- **Commit:** `72dab9f7`. Build, both lint halves and Qodana ran again on it.

**2. The ADR commit was made twice**

- **Issue:** the first `docs(adr)` commit also took the two todo renames that `git mv` had staged.
- **Fix:** `git reset --soft HEAD~1` on the unpushed commit of this worktree branch, then a commit of the two ADRs by
  path. The renames went into the planning commit.

**3. The work plan entry**

The `Files` list of unit E8 now names the files that changed, as the entry of E7 does, besides the done mark.

## Issues Encountered

- Gradle prints three deprecation warnings for `by configurations.creating` in
  `backend/architecture-rules/build.gradle.kts` when the script recompiles. The line is older than this task and was not
  changed.

## Not Checked

- CI: nothing was pushed. The pull request needs the `governance-approved` label.
- `updateDaemonJvm`, `generateComposeVersions` and `renderDiagrams` were not run. Their tasks are listed, and the checks
  beside them ran in the build.
- The claim that no `.kt` file lies below a `src` directory of a gradle-profiler directory rests on the planning
  measurement. This worktree has no such directory.
- The lane times on CI after `DiagramsFunctionalTest` left the included mode.

## Known Stubs

None.

## User Setup Required

None.

## Self-Check: PASSED

The commits `4fdf0f6c`, `34cca89d`, `71ce8d2d`, `b0c2979c` and `72dab9f7` are ancestors of `HEAD`. The created files and
the two completed todos exist, `courses.root.gradle.kts` does not, and `git status --short` was empty before this file.
