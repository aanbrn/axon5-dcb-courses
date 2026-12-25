---
phase: quick-261225-ky8
plan: 01
subsystem: infra
tags: [gradle, build-logic, markdown, testkit]

requires: []
provides:
  - "MarkdownOutline is the one owner in build-logic of what a Markdown heading is, over any lines with a start line"
  - "checkPrTemplate, checkAdrs and checkUpstreamRecords read headings through it"
affects: [build-logic document checks, shared task helper todo]

actuals:
  tokens: 4156
  tasks: 1
  commits: 1
plan_head_before: 2651acfdd1456074c8ac970d576945be68023a4e
plan_head_after: f6979c0913ec0abe7b203a4992fb2c0b7c2fd935

tech-stack:
  added: []
  patterns:
    - "A check of a Markdown document gets its headings from MarkdownOutline and only filters them"

key-files:
  created: []
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheckFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt

key-decisions:
  - "MarkdownOutline.headings takes the lines and their start line, with no default, and returns heading text without its marker"
  - "PrTemplateCheck keeps only the level-2 filter; the fence and comment rules live in MarkdownOutline"

patterns-established: []

requirements-completed: [INFRA-12, GH-08]

coverage:
  - id: D1
    description: "MarkdownOutline.kt is the only main source of build-logic that parses headings, code fences or HTML comment blocks"
    verification:
      - kind: other
        ref: "grep gate of the plan's verify block over build-logic/src/main/kotlin"
        status: pass
    human_judgment: false
  - id: D2
    description: "A heading inside a longer code fence or an HTML comment of the pull request template does not count, and the headings after the fence still count"
    requirement: "GH-08"
    verification:
      - kind: integration
        ref: "PrTemplateCheckFunctionalTest#a longer fence hides a heading behind a shorter fence line and a comment opener"
        status: pass
      - kind: integration
        ref: "PrTemplateCheckFunctionalTest#a heading inside an HTML comment or a code fence does not count"
        status: pass
    human_judgment: false
  - id: D3
    description: "A required ADR section that stands only inside an HTML comment is reported as missing"
    requirement: "INFRA-12"
    verification:
      - kind: integration
        ref: "AdrCheckFunctionalTest#a heading inside an HTML comment is not a section"
        status: pass
    human_judgment: false
  - id: D4
    description: "The ADR and the upstream record checks report an empty section on its line in the file"
    verification:
      - kind: integration
        ref: "AdrCheckFunctionalTest#an empty required section fails and the optional sections are not required"
        status: pass
      - kind: integration
        ref: "UpstreamRecordCheckFunctionalTest#a record with a missing or empty required section fails"
        status: pass
    human_judgment: false
  - id: D5
    description: "checkPrTemplate, checkAdrs and checkUpstreamRecords pass on the documents of the repository"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew ... checkAdrs checkUpstreamRecords checkPrTemplate spotlessCheck --console=plain"
        status: pass
    human_judgment: false

duration: 30min
completed: 2026-12-25
status: complete
---

# Quick item 261225-ky8: one Markdown heading reader for the three document checks

**`PrTemplateCheck` dropped its own heading scanner; `MarkdownOutline` now reads headings for the pull request template,
the ADRs and the upstream records, and skips code fences and HTML comments for all three.**

## Performance

- **Duration:** about 30 min
- **Started:** 2026-12-25T10:29:10Z
- **Completed:** 2026-12-25T10:59:02Z
- **Tasks:** 1 of 1
- **Files modified:** 7

## Accomplishments

- One heading rule in build-logic. A template with a fence of four backticks no longer loses the headings after it.
- A commented-out ADR or upstream record section no longer counts as present.
- The line number of an empty section is now asserted by a test for both record checks.

## Task Commits

1. **Task 1: Make MarkdownOutline the one heading reader of the three document checks** - `f6979c09` (refactor)

## RED run (step 2 of the task)

Run with only the tests changed, on `2651acfd` plus the three test files: 66 tests, 2 failed, both new ones.

- `PrTemplateCheckFunctionalTest`, longer fence: the check printed `actual:   Summary, Changes, Requirements Addressed`
  and lost `Key Decisions`. That is the planned reason: the old scanner ended the fence at the three-backtick line.
- `AdrCheckFunctionalTest`, commented heading: `UnexpectedBuildSuccess` of `checkAdrs`. That is the planned reason: the
  old outline counted the commented heading.

The two assertions that now name a line (`0001-a.md:17`, `0002-b.md:14`) passed already, as planned.
`gsd_run check tdd-red-evidence` was not run. The plan does not ask for it, `.planning/config.json` sets no TDD mode, and
the worktree holds no GSD install.

## Verification

All on the content of commit `f6979c09` (the first four before the commit, on the same staged content).

- `test "$(grep -rlE ... build-logic/src/main/kotlin)" = .../MarkdownOutline.kt` (the plan's grep gate): pass, run
  before and after the commit.
- `mise x -- ./gradlew :build-logic:functionalTest --tests '*AdrCheckFunctionalTest' --tests '*UpstreamRecordCheckFunctionalTest' --tests '*PrTemplateCheckFunctionalTest' checkAdrs checkUpstreamRecords checkPrTemplate spotlessCheck --console=plain`:
  `BUILD SUCCESSFUL`; 26 + 29 + 11 = 66 tests, 0 failures.
- `mise x -- ./gradlew :build-logic:check --console=plain`: `BUILD SUCCESSFUL in 4m 3s`.
- `mise x -- ./gradlew build --console=plain`: `BUILD SUCCESSFUL in 3m 38s`, both `architectureTest` suites ran.
- `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-ky8" scripts/qodana.sh`: exit 0, 0 problems, HEAD
  `f6979c09`. The work directory is removed.
- pre-commit hook (format, gitleaks, reuse, typos, editorconfig): pass.
- `mise x -- scripts/lint.sh`: not run; the plan leaves it to the orchestrator before the push of the batch branch.

## Decisions Made

None beyond the planning decisions of the plan.

## Deviations from Plan

None in the code: the plan was executed as written.

- **Commit trailer.** The batch brief asks for `Co-Authored-By: Claude Opus 5.6`. The commit says
  `Claude Sonnet 5.6`, the model that ran this item and the line of the session's attribution instruction.
- **Plan ledger.** It was not written into the shared `.git`; `plan_head_before` and the commit count are measured from
  the base SHA of the worktree branch check.

## Places for the follow-up task

Nothing is needed in `governance/governed-paths.txt` or `.claude/settings.json`.

To change, in `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md` (front
matter and text):

- `PrTemplateCheck.kt:52-60` becomes `PrTemplateCheck.kt:55-63`.
- `PrTemplateCheck.kt:81` becomes `PrTemplateCheck.kt:84`.

For the orchestrator after the merge: the todo of this item
(`.planning/todos/pending/2026-12-20-make-prtemplatecheck-read-headings-through-markdownoutline.md`, listed at line 188
of `.planning/STATE.md`) moves out of `pending`.

Still current, no change: the line citations of the numbered-record todo (`AdrCheck.kt` and `UpstreamRecordCheck.kt`
keep their line counts) and line 113 of `.planning/codebase/STRUCTURE.md`.

Heading readers outside build-logic that keep their own rules, named for completeness and not for a change, because they
cannot use a class of the included build: `EventModelPageArchitectureTest.kt` (lines 315 to 322), `scripts/doctor.sh`
(lines 978 and 979) and `scripts/lint/link-anchors.sh`.

## Issues Encountered

None. The shell tool moved the three long runs to the background after 180 s; each had ended with exit 0 before the next
step.

## User Setup Required

None.

## Self-Check: PASSED

The seven files exist, and `f6979c09` is an ancestor of HEAD.
