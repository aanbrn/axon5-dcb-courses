---
created: 2026-12-23T07:59:08.035Z
title: Rename check-pr.sh after the governed-file rule it holds
area: ci
severity: minor
files:
  - scripts/governance/check-pr.sh
  - scripts/governance/test-check-pr.sh
  - .github/workflows/governance.yml:49
completed: 2027-01-01
status: completed
---

## Problem

Since quick task 261223-cbf, `scripts/governance/check-pr.sh` holds only the governed-file rule; the branch-name rule
is in `check-branch-name.sh`. Neither its name nor the name of its test says so, a "no" to question 4 of ADR-0029. The
batch coordinator kept the name then, so that no governed file was removed (see the Outcome of the completed todo on
the branch-name rule).

## Solution

End state: the script has a name that states the rule, for example `check-governed-files.sh` after its workflow step
`Check the governed files`, its test is `test-<name>.sh`, and `git grep check-pr` finds it only in records. Proof: the
renamed test passes with the same case count, `mise x -- scripts/lint.sh` passes, and `governance-success` runs the
renamed script on the pull request.

Live citations to change, as found on 2026-12-23:

- `.github/workflows/governance.yml:49`
- `scripts/governance/governed-paths.sh:4`, `scripts/governance/test-check-pr.sh`,
  `scripts/governance/test-list-pr-files.sh:11`, the `check-pr-records` temporary file name in
  `scripts/governance/check-pr.sh:186` and `test-check-pr.sh:717`
- `governance/governed-paths.txt:4`, `renovate.json5:370,425`
- `.claude/skills/merge-pull-request/SKILL.md:31`, `.claude/skills/update-dependencies/SKILL.md:197`
- the KDoc of `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPathsFormatFunctionalTest.kt:16-17`
- the map documents under `.planning/codebase/` (`CONVENTIONS.md:36` feeds `.claude/CLAUDE.md`, so regenerate it)

ADRs 0003, 0015, 0018 and 0041 name the script: decide per ADR whether it needs a dated note. The change touches
governed paths, so the pull request needs the label. Size M.

## Outcome

Closed in quick task 270101-ikk on 2027-01-01.

- The script is `scripts/governance/check-governed-files.sh`, after its workflow step, and its test is
  `scripts/governance/test-check-governed-files.sh`. Both texts are unchanged except for the names, and the test passes
  the same 172 cases.
- Every live text follows. Four places of the list above no longer named the script: `governed-paths.sh`,
  `governance/governed-paths.txt`, the merge-pull-request skill and `GovernedPathsFormatFunctionalTest.kt`. One was new:
  `test-governed-paths.sh`.
- ADR-0015, ADR-0018 and ADR-0041 name the script in their text, so each got a dated note. ADR-0003 names it only in its
  note of 2026-12-23, which stays.
