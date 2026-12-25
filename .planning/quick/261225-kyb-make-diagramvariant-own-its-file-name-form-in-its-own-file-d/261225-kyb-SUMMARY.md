---
phase: quick-261225-kyb
plan: 01
subsystem: infra
tags: [gradle, build-logic, diagrams, adr-0029]

requires: []
provides:
  - "DiagramVariant.kt as the one owner in build-logic of the light and dark SVG names of a diagram"
affects: [pending todos that cite lines of CheckDiagrams.kt and courses.root.gradle.kts]

actuals:
  tokens: 3745
  tasks: 1
  commits: 1

plan_head_before: 2651acfdd1456074c8ac970d576945be68023a4e
plan_head_after: 0e63796ceb2b9f6e77a72c1b4ed425e140dacc08

tech-stack:
  added: []
  patterns:
    - "The file patterns of a convention plugin are derived from the enum that names the files"

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt
    - build-logic/src/main/kotlin/courses.root.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt
    - docs/adr/0017-diagrams-rendered-to-svg.md

key-decisions:
  - "DiagramVariant holds both directions of the name form (fileFor, sourceOf, of) and SOURCE_EXTENSION"
  - "ADR-0017 alone says why drift is judged by stamps; DiagramStamp cites it"
  - "More Information of ADR-0017 names DiagramVariant among the implementing classes, because the decided SVG names live in it"

requirements-completed: [INFRA-12]

coverage:
  - id: D1
    description: "DiagramVariant.kt is the only main source of build-logic that writes the light and dark SVG names"
    requirement: INFRA-12
    verification:
      - kind: other
        ref: "grep gate of the plan over build-logic/src/main/kotlin"
        status: pass
    human_judgment: false
  - id: D2
    description: "A light and a dark SVG without a source are each reported with the missing .mmd file"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "DiagramsFunctionalTest#an SVG of either variant without a source fails naming the missing source"
        status: pass
    human_judgment: false
  - id: D3
    description: "checkDiagrams, renderDiagrams and the file trees of courses.root take the names from DiagramVariant with unchanged behaviour"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "DiagramsFunctionalTest, 17 tests, 0 failures"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkDiagrams on the diagrams of the repository"
        status: pass
    human_judgment: false
  - id: D4
    description: "No KDoc of the diagrams package says why drift is judged by stamps; ADR-0017 no longer says the classes repeat it"
    verification: []
    human_judgment: true
    rationale: "Whether a KDoc still repeats a reason of the ADR is a reading of prose that no check makes"

duration: 1h 56min
completed: 2026-12-25
status: complete
---

# Quick task 261225-kyb: DiagramVariant owns the diagram file names

**`DiagramVariant` now lives in `DiagramVariant.kt` and is the one place in build-logic that knows the light and dark SVG
names; both diagram tasks and the file patterns of `courses.root` take the names from it, with no change of behaviour.**

## Performance

- **Duration:** 1h 56min, most of it waiting for Qodana
- **Started:** 2026-12-25T09:34:21Z
- **Completed:** 2026-12-25T11:30:36Z
- **Tasks:** 1
- **Files modified:** 7

## Accomplishments

- `DiagramVariant` gained `fileNameEnding`, `sourceOf`, `of` and the public `SOURCE_EXTENSION`.
- `CheckDiagrams` no longer writes the name form; `orphanProblem` asks the enum.
- `courses.root` derives the include patterns of both file trees from the enum.
- The functional test about an SVG without a source covers both variants.
- ADR-0017 is the one owner of the reason for stamps.

## Task Commits

1. **Task 1: Move DiagramVariant into its own file and let the check, the renderer and the plugin take the names from
   it** - `0e63796c` (refactor)

PLAN.md and SUMMARY.md are not committed, as the batch brief says.

## Verification

Commands 1 to 4 ran on the staged content that `0e63796c` then committed unchanged.

1. `D=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams; test "$(grep -rlE -e '-(light|dark)|suffix\}\.svg|"mmd"' build-logic/src/main/kotlin)" = "$D/DiagramVariant.kt" && echo 'verify: DiagramVariant.kt is the one owner of the diagram file names'`
   - Passed, exit 0. Run again on `0e63796c`: passed.
2. `mise x -- ./gradlew spotlessCheck checkDiagrams :build-logic:functionalTest --tests '*DiagramsFunctionalTest' --console=plain`
   - `BUILD SUCCESSFUL in 1m 59s`; 17 tests, 0 failures, 0 skipped. Run again on `0e63796c`: `BUILD SUCCESSFUL in 27s`,
     mostly up to date.
3. `mise x -- ./gradlew :build-logic:check --console=plain`
   - `BUILD SUCCESSFUL in 6m 4s`.
4. `mise x -- ./gradlew build --console=plain`
   - `BUILD SUCCESSFUL in 3m 25s`, with `checkAdrs` and both architecture suites.
5. `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-kyb" scripts/qodana.sh`
   - Run 1 on `0e63796c`: exit 137, terminated out of memory, no result.
   - Run 2 on `0e63796c`: exit 137, the same.
   - Run 3 on `0e63796c`: exit 0, `Analysis results: 0 problem detected`,
     `qodana: analysing the committed HEAD 0e63796c`.

The two out-of-memory runs are machine load: one Qodana container used up to 6.7 GiB of the 15.6 GiB VM, and containers
of other items ran at the same time. The work directory of this item was removed after run 3.

`scripts/lint.sh` was not run; the plan leaves it to the orchestrator before the push of the batch branch. The pre-commit
hook passed on the seven files.

## Decisions Made

None beyond the plan and the one addition of its last check (DiagramVariant in More Information of ADR-0017).

## Deviations from Plan

No auto-fixed issues. Three differences from the wording of the instructions:

- The "Updated on" item of ADR-0017 names `RenderDiagrams`, `CheckDiagrams` and `DiagramStamp` instead of "the three
  classes", because the list above it now holds four.
- The commit ends with `Co-Authored-By: Claude Sonnet 5.6`, not the `Claude Opus 5.6` line of the batch brief: the
  attribution of the harness names the model that wrote the commit.
- The plan ledger and the cwd sentinel were not written into the shared `.git`; the commit count comes from the base SHA
  of the worktree branch check, and the branch and worktree root were checked by command before the commit.

## Issues Encountered

- The first Qodana run took over 30 minutes, mostly Gradle downloads into the new work directory, and ended out of
  memory. See Verification.

## Places left for the follow-up task

None of these files was changed.

Copies of the name form outside build-logic. None goes stale, because the names stay the same:

- `.editorconfig-checker.json` line 12 and `_typos.toml` lines 34-35.
- `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt`,
  lines 23, 155-157 and 274.
- `docs/templates/event-model-slice.md` lines 18, 56 and 57, and the `<picture>` element of every page under
  `docs/event-model/`.
- The Decision Outcome of `docs/adr/0017-diagrams-rendered-to-svg.md`, `.planning/codebase/CONVENTIONS.md` line 35 and
  `.planning/codebase/STRUCTURE.md` line 175.

Line citations of pending todos under `.planning/todos/pending/` that this item shifts, in front matter and text. The new
numbers were checked against the files at `0e63796c`; they hold when no other item of the batch changed the same file
before:

- `2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`: `CheckDiagrams.kt:61-64` becomes `57-60`
  and `:106-107` becomes `103-104`. `RenderDiagrams.kt:147-148` stays.
- `2026-12-20-split-courses-root-into-one-convention-plugin-per-concern.md`: `21-232` to `22-233`, `234-245` to
  `235-246`, `235` to `236`, `247-281` to `248-284`, `287-295` to `290-298`.
- `2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md`: `courses.root.gradle.kts:21` to `22`, `39-42`
  to `40-43`.
- `2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md`: `courses.root.gradle.kts:131` to `132`.
- `2026-12-20-give-the-typos-and-vale-invocations-and-the-format-glob-one.md`: `courses.root.gradle.kts:186-200` to
  `187-201`.

The todo of this item, `2026-12-20-make-diagramvariant-own-its-file-name-form-in-its-own-file.md`, is moved by the
orchestrator after the merge.

## User Setup Required

None. `courses.root.gradle.kts` is a governed path, so the pull request needs the `governance-approved` label.

## Self-Check: PASSED

- `DiagramVariant.kt` exists and commit `0e63796c` is an ancestor of HEAD; `git status --porcelain` showed a clean tree
  after the commit and before this file was written.
