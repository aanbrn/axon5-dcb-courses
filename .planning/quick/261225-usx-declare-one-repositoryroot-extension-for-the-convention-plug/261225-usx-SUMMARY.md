---
phase: quick-261225-usx
plan: 01
subsystem: infra
tags: [gradle, build-logic, isolated-projects, convention-plugins]

requires: []
provides:
  - Four build scripts that read root files through Gradle's `layout.settingsDirectory`, without a declaration of the root
  - The closed todo with the reason why no extension was written
affects: [build-logic, architecture-rules, planning-todos]

actuals:
  tokens: 3434
  tasks: 2
  commits: 2
commits: 2
plan_head_before: 3b92ad4c1e3617dd884bf3135f9b26dcc63d213d
plan_head_after: d33011a444dcf9e1a8b8a780174e90928bd52c48

tech-stack:
  added: []
  patterns:
    - "A convention plugin or module build script reads a root file through `layout.settingsDirectory`, inline, with no local value"

key-files:
  created:
    - .planning/todos/completed/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md
  modified:
    - build-logic/src/main/kotlin/courses.licences.gradle.kts
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
    - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
    - backend/architecture-rules/build.gradle.kts
    - .planning/todos/pending/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md
    - .planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md

key-decisions:
  - "Gradle's `layout.settingsDirectory` replaces the four declarations of the repository root; no `Project.repositoryRoot` extension was written, unlike the text of the todo"

patterns-established:
  - "Root files are read through `layout.settingsDirectory`"

requirements-completed: [INFRA-10, INFRA-12]

coverage:
  - id: D1
    description: "The three convention plugins and the :architecture-rules build script declare no repository root and suppress nothing for it"
    requirement: "INFRA-10"
    verification:
      - kind: other
        ref: "git grep -l -e 'isolated\\.rootProject' -e 'rootProject\\.layout' -e 'rootProject\\.file' -e 'rootProject\\.projectDir' -e rootDir -- '*.kts' '*.kt' (exit 1, no match)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Every task gets the same root files as before, with the configuration cache and isolated projects on"
    requirement: "INFRA-10"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew :build-logic:check --console=plain"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew build --console=plain"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew :architecture-rules:generateCatalogues --rerun --console=plain && git diff --exit-code -- docs/catalogues"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo is closed with the reason for the other solution, and two pending todos cite the lines that hold the code"
    verification:
      - kind: other
        ref: "verify block of task 2 (front matter and Outcome grep, sed line checks, old-citation count 0)"
        status: pass
    human_judgment: false

duration: 14min
completed: 2026-12-25
status: complete
---

# Quick Task 261225-usx: Read root files through Gradle's settings directory Summary

**The four copies of the repository root declaration, with their comments and `UnstableApiUsage` suppressions, are
gone; the scripts read `layout.settingsDirectory` inline.**

## Performance

- **Duration:** 14 min
- **Started:** 2026-12-25T15:45:44Z
- **Completed:** 2026-12-25T16:00:29Z
- **Tasks:** 2
- **Files modified:** 7

## Accomplishments

- `courses.licences` (1 use), `courses.kotlin-library` (4), `courses.architecture-tests` (2) and
  `backend/architecture-rules/build.gradle.kts` (3) use `layout.settingsDirectory`; 12 lines added, 31 removed.
- The todo is in `completed/` with the reason for the different solution.
- The two pending todos cite the new lines of `courses.kotlin-library.gradle.kts`: `53-57`, `153-167`, `59-189`, `69`,
  `191-232`, `201`.

## Difference from the todo (planning decision 1)

The todo asked for `val Project.repositoryRoot: Directory` in build-logic. There is no extension. The reason for one was
that the expression was long, incubating and explained in four copies. `ProjectLayout.getSettingsDirectory()` gives the
same directory, is safe under isolated projects, exists since Gradle 8.13 and is not incubating, so Gradle owns where
the root is. A wrapper around one stable call would only add a file, an entry in the governed list and an ask rule.

## Task Commits

1. **Task 1: Read the root files through layout.settingsDirectory** - `2bbcb872` (refactor)
2. **Task 2: Close the todo and repoint two pending todos** - `d33011a4` (docs)

## Verification

| Command | Result | Ran on |
|---|---|---|
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL in 7s | staged content of `2bbcb872` |
| `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL in 6m 58s, four functional-test lanes ran | staged content of `2bbcb872` |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL in 3m 27s, 311 actionable tasks | staged content of `2bbcb872` |
| `mise x -- ./gradlew :architecture-rules:generateCatalogues --rerun --console=plain` and `git diff --exit-code -- docs/catalogues` | BUILD SUCCESSFUL in 14s, diff exit 0 | staged content of `2bbcb872` |
| `git grep -l ... -- '*.kts' '*.kt'` (task 1 verify) | exit 1, no match (before the edit: the four scripts) | `2bbcb872` |
| Tracer gate: `:build-logic:check`, `build`, `generateCatalogues --rerun`, catalogue diff | BUILD SUCCESSFUL (6s, 16s, 3s), diff exit 0 | `2bbcb872` |
| `mise x -- ./gradlew :architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun --init-script <scratch probe>` | BUILD SUCCESSFUL in 44s | `2bbcb872` |
| Task 2 verify: todo state, `sed` line checks, old-citation count | pass, pass, 0 | staged content of `d33011a4` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL in 2s | staged content of `d33011a4` |

Not run here, by the brief and the plan: `scripts/qodana.sh` and `mise x -- scripts/lint.sh`; the orchestrator runs
them on the merged branch. `:koverVerify :checkCoverageTiers` does not apply, because no main or test Kotlin source
changed.

**The threat T-usx-02 (empty input trees).** The root `build` took both `architectureTest` results from the build cache,
so both suites were run again with `--rerun`. A probe outside the repository counted the inputs of each task: 264
`.kt` and `.kts` files, equal to the 264 tracked files outside hidden and build directories, 22 catalogue and Event
Modeling pages, and `.planning/REQUIREMENTS.md`.

## Decisions Made

None beyond the planning decisions of the plan.

## Deviations from Plan

None in the code or the records: the plan was executed as written. The forced rerun of the architecture suites with the
input probe is extra evidence.

The commit messages end with `Co-Authored-By: Claude Sonnet 5.6`, the model that made them, not with the `Opus 5.6`
line of the executor brief.

## Follow-up places

These places are stale after this item and were closed to this lane; none was changed. The line numbers are those of
b016fc60.

1. `.planning/codebase/CONVENTIONS.md:402-403`: root files are read through `layout.settingsDirectory` in place of
   `isolated.rootProject.projectDirectory`. The reason in that sentence stays.
2. `.planning/codebase/CONVENTIONS.md:142-145`: `Project.isolated` leaves the list of incubating Gradle types, and
   `backend/architecture-rules/build.gradle.kts` leaves the examples, because it suppresses nothing any more. What
   remains are the JVM test suites (`courses.test-suites.gradle.kts`) and the repositories block
   (`courses.settings.settings.gradle.kts`).
3. `.planning/codebase/CONCERNS.md:193`: `courses.licences.gradle.kts:30-39` becomes `:25-34`, and
   `courses.kotlin-library.gradle.kts:66-77,142` becomes `:64-75,180`. The second citation is wrong at b016fc60 already:
   the code it was written for on 2026-12-06 stands at `:69-80,183` there.
4. `.claude/CLAUDE.md:229` is generated from the first line of the bullet of place 1. Run `generate-claude-md` after the
   edits; the line stays as it is when that first line stays.

`.planning/STATE.md:162` lists the todo as pending. The orchestrator removes the line when it closes the batch.

The pull request needs the `governance-approved` label, because `courses.licences` and `courses.kotlin-library` are
governed paths.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

- The seven files of `key-files` exist in the worktree.
- Commits `2bbcb872` and `d33011a4` are ancestors of HEAD.
