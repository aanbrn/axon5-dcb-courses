---
phase: quick-261216-gi1
plan: 01
subsystem: docs
tags: [adr, citations, adr-0029, kotlin-kdoc, governance]
requires: []
provides:
  - "Every citation of ADR-0001, ADR-0003, ADR-0009 or ADR-0022 for a rule that the batch 2 splits moved now names ADR-0036, ADR-0037, ADR-0038 or ADR-0039"
  - "The two pending todos that own the removal of restated copies list every copy the split left behind"
affects: [make-adr-0007-follow-adr-0029, make-docs-tooling-md-follow-adr-0029]
actuals:
  tokens: 9000
  tasks: 3
  commits: 3
plan_head_before: 362c407014b912a94a91e4c053f9741ef996ae86
plan_head_after: 413bc5a84c81cb768737165c645d275636d02dcd
tech-stack:
  added: []
  patterns: ["a citation names the one ADR that owns the rule (ADR-0029 rule 2)"]
key-files:
  created: []
  modified:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
    - docs/event-model/create-course.md
    - docs/event-model/register-student.md
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md
    - docs/adr/0019-prose-linting-and-spell-checking.md
    - docs/tooling.md
    - scripts/lint.sh
    - .planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md
    - .planning/todos/pending/2026-12-14-make-adr-0007-follow-adr-0029.md
    - .planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md
key-decisions:
  - "A plain-text citation stays plain and a link stays a link; only the ID, the target, the text and the old-ADR locator changed"
  - "The three kernel D-13 citations became ADR IDs, because a bare D-13 is ambiguous across phases"
duration: 70min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-gi1 Plan 01: Repoint the citations that the ADR-0029 batch 2 made stale Summary

**Twelve stale citations of ADR-0001, ADR-0003, ADR-0009 and ADR-0022 now name ADR-0036, ADR-0037, ADR-0038 and ADR-0039, with no rule text changed and every restated copy recorded in the two todos that own its removal.**

## Performance

- **Duration:** about 70 min (most of it the full lint and Qodana runs)
- **Started:** 2026-12-16T05:17:01Z
- **Tasks:** 3
- **Files modified:** 11 (nine citation files and two todos appended)

## Accomplishments

- Every citation that named a narrowed ADR for a moved rule names the new owner; the event-model pages show ADR-0022
  under its current title.
- The word guard showed that only citation tokens changed in the nine edited files (see Deviations for the one
  calibration of the guard).
- The ADR-0007 todo and the docs/tooling.md todo record every restated copy with its owner.

## Task Commits

1. **Task 1: Cite ADR-0039 for the course-name normalisation** - `3d979289` (docs)
2. **Task 2: Cite ADR-0036, ADR-0037 and ADR-0038 for the rules they took over** - `35be8bd6` (docs)
3. **Task 3: Record the restated rules in their todos** - `413bc5a8` (docs)

## Citations repointed

| File and line | Old citation | New citation | Owner and the rule it cites |
| --- | --- | --- | --- |
| `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt:11` | `(D-13)` | `(ADR-0039)` | ADR-0039, the one definition of "the same name" |
| `CourseName.kt:20` | `(D-13)` | `(ADR-0039)` | ADR-0039, no ICU4J full case folding (ktfmt reflowed lines 20-22 of the KDoc paragraph, words unchanged) |
| `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt:25` | `(D-13..D-15)` | `(ADR-0022, ADR-0039)` | ADR-0022 (D-14, D-15, the validated name) and ADR-0039 (D-13, the key function) |
| `CourseNameTest.kt:331` | `a limit that ADR-0022 accepts` | `a limit that ADR-0039 accepts` | ADR-0039, lower casing is not case folding |
| `docs/event-model/create-course.md:18` | none (the paragraph cited no owner) | `(ADR-0039)` | ADR-0039, the normalised form of a name |
| `docs/event-model/create-course.md:130-133` | link text `ADR-0022: Command input is valid by construction; course names have one normalisation`, no ADR-0039 in the list | link text `ADR-0022: Command input is valid by construction`, and the `ADR-0039: One normalisation decides when two course names are the same` link appended last | ADR-0022 (validated values), ADR-0039 (normalisation) |
| `docs/event-model/register-student.md:87` | the old ADR-0022 link text | `ADR-0022: Command input is valid by construction` | ADR-0022, the validated student name |
| `.planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md` (`files:` and Solution) | `docs/adr/0022-valid-by-construction-command-values.md`, `amends ADR-0022` | `docs/adr/0039-one-normalisation-for-course-names.md`, `amends ADR-0039` | ADR-0039, the normalised key |
| `docs/adr/0007-kotlin-ids-tags-and-serialization.md:25` | `(ADR-0009)` | `(ADR-0038)` | ADR-0038, the contracts carry no framework at runtime |
| `docs/adr/0007-kotlin-ids-tags-and-serialization.md:118` | `(ADR-0009)` | `(ADR-0038)` | ADR-0038, `ContractsArchitectureTest` keeps Jackson and Axon out of the contracts except as annotations |
| `docs/adr/0019-prose-linting-and-spell-checking.md:113` | `([ADR-0001](0001-workflow-permissions-and-required-checks.md), amendment of 2026-12-10)` | `([ADR-0036](0036-one-lint-script-for-local-and-ci-runs.md))` | ADR-0036, the lint steps that the CI Lint job runs |
| `docs/tooling.md:324` | `(ADR-0001)` | `(ADR-0036)` | ADR-0036, `scripts/lint.sh` holds every check of the CI Lint job |
| `docs/tooling.md:1280-1282` (Branch protection) | `[ADR-0003](adr/0003-governance-gate-trust-boundary.md) (amendment of 2026-12-02)` | `[ADR-0037](adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md)` (bullet rewrapped) | ADR-0037, the reasoning and the consequence for a required check that cannot pass |
| `scripts/lint.sh:3` | `(ADR-0001, amendment of 2026-12-10)` | `(ADR-0036)` | ADR-0036, the one-script decision |

## Citations checked and left

Every hit of `git grep -n -w -F -e ADR-0001 -e ADR-0003 -e ADR-0009 -e ADR-0022` outside the excluded paths was
classified against the planning facts; none was new.

- ADR-0001 stays where it names the required contexts, the token rule or the pinned actions: `.planning/PROJECT.md:148`,
  ADR-0002:41, ADR-0003:84, ADR-0004:121, ADR-0010:152, ADR-0015:196, ADR-0033:37 and :376, ADR-0036:19, :27 and :48,
  ADR-0037:61, `docs/tooling.md:1242` and `:1254`. The citations by file path (`docs/adr/0001-...`) in
  `.github/workflows/ci.yml:5` and `:202`, and in `scripts/ci/functional-test-inputs.sh:10`, name ADR-0001 for the
  required contexts and stay; the word-bounded grep of this list does not reach a path form.
- ADR-0003 stays for the gate residual and its option 3: `.planning/PROJECT.md:137` and `:150`, ADR-0001:71, ADR-0004:122,
  :161 and :507, ADR-0015:143, :194 and :197, ADR-0016:138, ADR-0019:16, ADR-0037:65, `docs/tooling.md:622` and
  `scripts/governance/check-pr.sh:36`.
- ADR-0009 stays for the module layout: ADR-0025:307 and ADR-0038:11 and :61-63 (its origin note).
- ADR-0022 stays for D-14, D-15 and the refused code points: `CourseNameTest.kt:218`, `IgnorableSamples.kt:60`,
  ADR-0023:74, both event-model Decisions lists, ADR-0039:48, :93 and :100 and its origin note.
- Mentions that cite no rule: `.planning/ROADMAP.md:152` and `:187`, `.planning/RETROSPECTIVE.md:122-123`,
  `.planning/v1-phase-02-MILESTONE-AUDIT.md:21`, the two new todos that split ADR-0001 and ADR-0003 (their subject), the
  fixture strings of `AdrCheckFunctionalTest.kt` and `scripts/test-lint.sh:1431`.
- `git grep -n -w 'D-13' -- backend/contracts` finds no hit after the change.
- Excluded planning history, lines that name one of the four ADRs: `.planning/quick` 803, `.planning/quick-batches` 4,
  `.planning/phases` 192, `.planning/todos/completed` 33, `.planning/debug` 54. The generated `.claude/CLAUDE.md`,
  `.planning/codebase/` and STATE.md were not touched.

## Restated copies recorded

- `.planning/todos/pending/2026-12-14-make-adr-0007-follow-adr-0029.md`: `docs/adr/0007-kotlin-ids-tags-and-serialization.md:85-86`
  and `:144` restate the `compileOnly` metadata rule of ADR-0038; D-44 keeps two owners by subject. ADR-0038 added to
  `files:`.
- `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`: the decision text of the Lint section
  (`docs/tooling.md:324-353`, owner ADR-0036, token rule ADR-0001), the Branch protection bullet
  (`docs/tooling.md:1276-1288`, owner ADR-0037), the `scripts/lint.sh:3-4` and `:11-13` header and the
  `.github/workflows/ci.yml:476-480` comment (owner ADR-0036, both governed paths). ADR-0036, ADR-0037,
  `scripts/lint.sh` and `.github/workflows/ci.yml` added to `files:`. No existing line of either todo changed.

## Notes for the orchestrator

- `scripts/lint.sh` is a governed path and changed in one comment line (line 3), so the merge hook asks the author once
  and the pull request needs the `governance-approved` label.
- The normalisation order restated in `docs/event-model/create-course.md` lines 16-18 (owner ADR-0039) has no pending
  todo; the task removed no copy.
- `.planning/PROJECT.md:150` copies the ruleset settings that ADR-0037 owns, as 261216-dob reported, with no pending
  todo.
- `.claude/CLAUDE.md:298` and `.planning/codebase/ARCHITECTURE.md:87` keep the ADR-0009 citation until the codebase map is
  refreshed. STATE.md is unchanged.
- The SUMMARY, PLAN and STATE.md are left uncommitted for the orchestrator.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Word-guard allow lists lacked the two words that ktfmt moved between lines**
- **Found during:** Task 3 (first run of the word-guard gate)
- **Issue:** `spotlessApply` reflowed the KDoc paragraph of `CourseName.kt` (the plan expected a reflow in step 6 of
  Task 1), which moved the words `The` and `because` to other lines. The line-based word diff reported them as removed
  and added, so the guard failed although no rule word changed.
- **Fix:** Checked independently that `CourseName.kt` is identical to the starting commit once the comment markers are
  stripped, the whitespace is collapsed and `(ADR-0039)` is swapped back to `(D-13)`, then added the two reflowed words
  to both allow lists of the guard (a scratch copy of the gate; no repository file changed). The guard then passed.
- **Files modified:** none in the repository
- **Verification:** the guard prints `TASK3 TEXT GATE PASSED`; the normalised comparison printed IDENTICAL.

**Total deviations:** 1 auto-fixed (Rule 3). **Impact on plan:** none on the repository content.

## Issues Encountered

None besides the guard calibration above.

## Known Stubs

None.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| `K=...; grep gates of Task 1` (verify block of Task 1, before its Gradle part) | exit 0 | working tree of `3d979289` |
| `mise x -- ./gradlew spotlessCheck :contracts-kernel:check :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | tree of `3d979289` |
| `mise x -- scripts/lint.sh vale typos link-cycles latin-script` | 4 steps passed | tree of `3d979289` |
| grep gates of Task 2 | exit 0 | tree of `35be8bd6` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | tree of `35be8bd6` |
| `mise x -- scripts/lint.sh shellcheck editorconfig vale typos link-cycles latin-script` | 6 steps passed | tree of `35be8bd6` |
| Task 3 text gate (word guard, citation counts, todo appends, commit count, scope check) | passed after the calibration above | `413bc5a8` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :contracts-kernel:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers --console=plain` | BUILD SUCCESSFUL | `413bc5a8` |
| `mise x -- scripts/lint.sh` | 14 steps, 14 passed, 0 failed | `413bc5a8` |
| `scripts/qodana.sh` (with `QODANA_WORK_DIR` set to a directory of its own) | exit 0, 0 problems detected, printed `analysing the committed HEAD 413bc5a8` | `413bc5a8` |

## Self-Check: PASSED

All eleven files of the plan exist and carry their edits, the three commits `3d979289`, `35be8bd6` and `413bc5a8` are
ancestors of HEAD, and no file outside the plan changed.

---
*Phase: quick-261216-gi1*
*Completed: 2026-12-16*
