---
phase: quick-270101-i7b
plan: 01
subsystem: ci
tags: [vale, adr, documentation]

requires: []
provides:
  - "ADR-0019 decides against IgnoredPaths and against a digest-pinned package, each with its reason"
affects: [GH-03, vendored Google style updates]

actuals:
  tokens: 2273
  tasks: 1
  commits: 1
plan_head_before: f0e5f08718f1bce3ca7466e8048d1f038f78f287
plan_head_after: 4ccdb70c0f9ba0ed1f07a4eb88521021ec70b0f4

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-30-decide-on-vale-s-ignoredpaths-key-and-digest-pinned-packages.md
  modified:
    - docs/adr/0019-prose-linting-and-spell-checking.md
    - .claude/skills/update-dependencies/SKILL.md

key-decisions:
  - "Vale's IgnoredPaths key is not used; revisit it when a text that must not be linted has to live in a directory that the section header selects"
  - "A digest-pinned Vale package is not used, neither instead of the vendored Google style nor beside it"

requirements-completed: [CICD-08, DOC-03]

coverage:
  - id: D1
    description: "ADR-0019 holds both decisions with their reasons and the dated note of 2027-01-01"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "grep for the three sentences of the decisions and the dated note in docs/adr/0019-prose-linting-and-spell-checking.md"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck architectureTest --console=plain --no-watch-fs"
        status: pass
    human_judgment: true
    rationale: "The checks prove that the sentences exist and that the record is well formed, not that the reasons convince. The executor compared the text with the table of trials in the plan and did not run the trials again."
  - id: D2
    description: "The update-dependencies skill names ADR-0019 for the reason why no manager tracks the Google style"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "grep -q 'in ADR-0019 for the$' .claude/skills/update-dependencies/SKILL.md"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo is closed with its outcome and no live text announces the review"
    verification:
      - kind: other
        ref: "git ls-files and test on the completed and pending paths, grep for '## Outcome', git grep for 'holds their review'"
        status: pass
    human_judgment: false
  - id: D4
    description: "The configuration of Vale and its style are unchanged, and the whole lint passes"
    requirement: CICD-08
    verification:
      - kind: other
        ref: "git diff --exit-code --stat --merge-base origin/main -- .vale.ini config/vale"
        status: pass
      - kind: other
        ref: "scripts/lint.sh in two halves, --skip shell-tests-and-isolation and shell-tests-and-isolation"
        status: pass
    human_judgment: false

duration: 10min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-i7b: ADR-0019 decides on two features of Vale Summary

**ADR-0019 now says that neither `IgnoredPaths` nor a digest-pinned Vale package is used, and why; no configuration
changes.**

## Performance

- **Duration:** about 10 minutes
- **Started:** 2027-01-01T06:29:03Z
- **Completed:** 2027-01-01T06:38:44Z
- **Tasks:** 1
- **Files modified:** 3

## Accomplishments

- The Decision Outcome of ADR-0019 answers both questions with their reasons, and a dated note holds what the trial
  showed.
- The consequence on the scope no longer says that the community files of GH-03 make the section header grow.
- The update-dependencies skill sends the reader to ADR-0019 for the Google style, and the todo is closed with its
  outcome.

## Task Commits

1. **Task 1: Record both decisions in ADR-0019 and close the todo** - `4ccdb70c` (docs)

The SUMMARY is left uncommitted for the orchestrator.

## Files Created/Modified

- `docs/adr/0019-prose-linting-and-spell-checking.md` - both decisions, their reasons and the dated note
- `.claude/skills/update-dependencies/SKILL.md` - one line that names ADR-0019 for the Google style
- `.planning/todos/completed/2026-12-30-decide-on-vale-s-ignoredpaths-key-and-digest-pinned-packages.md` - moved from
  `pending/` with `gsd-tools todo complete`, section Outcome appended

## Decisions Made

None beyond the plan. The texts of the plan were applied as they stand, the diff with `git apply`.

## Deviations from Plan

None in the content. Two commands ran in another form, as the dispatch asked: every Gradle call took `--no-watch-fs`, and
the lint ran as two halves side by side instead of one call.

## Verification

Every command ran from the worktree root.

| Command | Result | Ran on |
| --- | --- | --- |
| `mise x -- ./gradlew checkAdrs spotlessCheck architectureTest --console=plain --no-watch-fs` | `BUILD SUCCESSFUL` | the staged content, then again on `4ccdb70c` |
| grep for the three sentences in ADR-0019 | exit 0 | the staged content and `4ccdb70c` |
| grep for `in ADR-0019 for the$` in the skill | exit 0 | the staged content and `4ccdb70c` |
| `git ls-files --error-unmatch` on the completed todo | exit 0 | the staged content and `4ccdb70c` |
| `test ! -e` on the pending todo | exit 0 | the staged content and `4ccdb70c` |
| `grep -qx '## Outcome'` on the completed todo | exit 0 | the staged content and `4ccdb70c` |
| `git grep` for `holds their review` | no match, exit 1 as expected | the staged content and `4ccdb70c` |
| `git diff --exit-code --stat --merge-base origin/main -- .vale.ini config/vale` | exit 0 | the staged content and `4ccdb70c` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps passed, 0 failed, 0 skipped, 0 partial | `4ccdb70c` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step passed (515 s) | `4ccdb70c` |

- In the Gradle run on the staged content the three `architectureTest` tasks came from the build cache, and in the run on
  the commit they were up to date.
- The `vale` step reported 0 errors and 5 warnings, all in files that this task did not touch (ADR-0030, ADR-0050 and
  `docs/agent-skills-survey.md`).
- Qodana did not run: no Kotlin or Gradle file changed.

## Issues Encountered

None.

## User Setup Required

None.

## Next Phase Readiness

The orchestrator removes the line of this todo from Pending Todos of `.planning/STATE.md`.

## Self-Check: PASSED

- FOUND: `docs/adr/0019-prose-linting-and-spell-checking.md`
- FOUND: `.claude/skills/update-dependencies/SKILL.md`
- FOUND: `.planning/todos/completed/2026-12-30-decide-on-vale-s-ignoredpaths-key-and-digest-pinned-packages.md`
- FOUND: commit `4ccdb70c`, an ancestor of HEAD
