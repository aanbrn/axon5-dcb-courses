---
phase: quick-270101-ka5
plan: 01
subsystem: docs
tags: [skills, upstream, gsd-core]

requires: []
provides:
  - The section "Write an issue" of the skill contribute-to-gsd-core, between the rules of the target and the checks
affects: [the report of UP-0043 to open-gsd/gsd-core]

actuals:
  tokens: 448 # chars/4 over the realized diff of the one commit
  tasks: 1
  commits: 1
commits: 1
plan_head_before: 6992581ff6f962531483c8540e23e632d26dfebe
plan_head_after: d9ed5b2c4b2f878244a86838d3814bc234358ce3

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/contribute-to-gsd-core/SKILL.md

key-decisions: []
patterns-established: []

requirements-completed: [UPS-03]

coverage:
  - id: D1
    description: "The skill holds the section Write an issue with the text of the plan and its two corrections, directly before Checks"
    verification:
      - kind: other
        ref: "comparison of the section with the block text of the plan, on d9ed5b2c, before the two corrections"
        status: pass
    human_judgment: false
  - id: D2
    description: "The rest of the skill is as before, and no other file outside .planning/ changed"
    verification:
      - kind: other
        ref: "SHA-256 of the skill without the section against that of ba70a7d6, on d9ed5b2c"
        status: pass
      - kind: other
        ref: "git diff --exit-code --stat --merge-base origin/main without .planning and the skill, on d9ed5b2c"
        status: pass
    human_judgment: false
  - id: D3
    description: "Each linked report, the form and CONTRIBUTING.md show what the section says about them"
    verification:
      - kind: manual_procedural
        ref: "unauthenticated read of #7321, #7777, #3366 and its comment, bug_report.yml and CONTRIBUTING.md on next"
        status: pass
    human_judgment: false
  - id: D4
    description: "The writer of the next bug report can work from the section and the form"
    verification: []
    human_judgment: true
    rationale: "Only the author confirms that a text is clear. The count was repeated by the plan check and the verification, not here"

duration: 3min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-ka5: The skill contribute-to-gsd-core says how a bug report is written

**`contribute-to-gsd-core` now says, before its checks, how the fields and the title of a bug report for
open-gsd/gsd-core are written with `gh`, and what to name when the problem shows in another program.**

## Performance

- **Duration:** about 3 min from the first check, without the reading before it
- **Started:** 2027-01-01T07:57:25Z
- **Completed:** 2027-01-01T07:59:50Z
- **Tasks:** 1
- **Files changed:** 1 (16 lines added)

## Task Commits

1. **Task 1: Add the section Write an issue to contribute-to-gsd-core** - `d9ed5b2c` (docs)

This SUMMARY is not committed; the orchestrator commits the planning documents.

## Two corrections of the task description

1. That people write each field as a section and keep the choices of a dropdown word for word is not supported as a
   habit. It is the instruction that follows from `CONTRIBUTING.md` and the form, and it holds where a choice fits.
2. "Says why the report goes to GSD" is not what people write. They name the part of GSD that causes the problem, which
   gives the reason, so the section asks for that.

## Decisions Made

None beyond the plan. Two statements of the text changed after the verification, as the next section says.

## Deviations from Plan

- After the verification the orchestrating session corrected two statements of the section, so it differs from the text
  of the plan there. "Each field is a section" was not what #7321 and our #8167 show, which leave out optional fields
  that they have nothing for; it is now each field that the writer fills in, and only an optional field may stay out.
  The count is 97 of 125, as the plan check and the verification both counted it, in place of 96 of 124. Plan check 1
  compares with the text of the plan, so it fails on purpose from here on. Plan checks 2 and 3 hold.
- The lint ran with `--skip shell-tests-and-isolation`, as the dispatch asked, because no script changed. The shell
  tests did not run.
- `spotlessCheck` does not read the changed file: `ExcludedDirectories` leaves `.claude/` out of Spotless. It passed,
  but says nothing about the skill. The Prettier that Spotless installed (3.10.3) was run on the file with
  `.prettierrc.yaml` and the print width of `.editorconfig`, and it passed.
- `gh api` answered `401 Bad credentials` with the token of the session. The three linked reports, the form and
  `CONTRIBUTING.md` are public, so they were read with unauthenticated `curl`. Nothing was written to GitHub.

## Verification

Each check ran on the content of `d9ed5b2c`, before the two corrections.

| Command | Result | Ran on |
| ------- | ------ | ------ |
| section against the block text of the plan (plan check 1) | status 0 (status 1 before the edit) | tree before the commit, again on `d9ed5b2c` |
| SHA-256 of the skill without the section (plan check 2) | status 0 | tree before the commit, again on `d9ed5b2c` |
| `git diff --exit-code --stat --merge-base origin/main -- . ':(exclude).planning' ':(exclude).claude/skills/contribute-to-gsd-core/SKILL.md'` | status 0, no output | tree before the commit, again on `d9ed5b2c` |
| `mise x -- ./gradlew spotlessCheck --console=plain --no-watch-fs` | BUILD SUCCESSFUL, does not cover the skill | tree before the commit, again on `d9ed5b2c` |
| Prettier `--check` on the skill | all matched files use Prettier code style | `d9ed5b2c` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | status 0, 19 passed, 0 failed, 0 skipped, 0 partial | `d9ed5b2c` |

The `renovate` step of the lint printed the warning that RE2 is not usable and then that the configuration is valid; the
task does not change `renovate.json5`. No Qodana, Kover or module `check`, because no Kotlin or build file changed.

## Issues Encountered

None beyond the deviations.

## Next Steps

- REQUIREMENTS.md, STATE.md and ROADMAP.md are untouched.

## Self-Check: PASSED

The skill and this file exist, and `d9ed5b2c` is on the branch.
