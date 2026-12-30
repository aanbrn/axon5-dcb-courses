---
phase: quick-261230-pv0
plan: 01
subsystem: ci
tags: [renovate, mise, lint, cooldown, adr-0046]

requires: []
provides:
  - "Lint step `cooldown`: fails when mise.toml and renovate.json5 hold different numbers of days"
  - "ADR-0046 as the one cited owner of the seven-day cooldown in mise.toml and the update-dependencies skill"
affects: ["unit F10 (trim docs/tooling.md)"]

actuals:
  tokens: 6531
  tasks: 2
  commits: 2
plan_head_before: 72303aea176ffe83b5d25a104de2c0e70f9e0b2b
plan_head_after: 99102e9bd5d2846e8c46c4061154def6f8474b2a

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - scripts/lint/cooldown.sh
    - scripts/lint/test-cooldown.sh
  modified:
    - scripts/lint.sh
    - scripts/lint/harness.sh
    - scripts/test-lint.sh
    - docs/tooling.md
    - mise.toml
    - mise.upstream.toml
    - .claude/skills/update-dependencies/SKILL.md
    - .planning/codebase/INTEGRATIONS.md
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
    - .planning/todos/completed/2026-12-20-make-adr-0046-the-one-owner-of-the-seven-day-cooldown.md

key-decisions:
  - "None beyond the plan: no value, rule or decision changed"

requirements-completed: [CICD-04]

coverage:
  - id: D1
    description: "The lint run fails on a different number of days, on no number and on a missing file, and passes on the committed files"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "mise x -- bash scripts/lint/test-cooldown.sh"
        status: pass
      - kind: other
        ref: "mise x -- bash scripts/test-lint.sh"
        status: pass
      - kind: other
        ref: "mise x -- scripts/lint.sh, step cooldown"
        status: pass
    human_judgment: false
  - id: D2
    description: "mise.toml cites ADR-0046 once, and the update-dependencies skill names no other owner of the cooldown"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "grep of mise.toml and of the skill, task 2 of the plan"
        status: pass
    human_judgment: true
    rationale: "The greps prove that no other owner is named. That every mention of the cooldown in the skill sits in a subsection that names ADR-0046 was checked by reading"

duration: 14min
completed: 2026-12-30
status: complete
---

# Phase quick-261230-pv0 Plan 01: One owner of the seven-day cooldown Summary

**The new lint step `cooldown` fails when `mise.toml` and `renovate.json5` hold different cooldowns, and `mise.toml` and
the update-dependencies skill now cite ADR-0046 as the owner.**

## Performance

- **Duration:** 14 min
- **Started:** 2026-12-30T12:11:11Z
- **Completed:** 2026-12-30T12:25:14Z
- **Tasks:** 2
- **Files changed:** 12

## Task Commits

1. **Task 1: the lint step** - `9f0cfeff` (ci)
2. **Task 2: the citations** - `99102e9b` (docs)

## The failing run of the new test

Before the check existed, `mise x -- bash scripts/lint/test-cooldown.sh` exited 1 with `0 passed, 11 failed`. Every case
failed the same way:

```text
FAIL - cooldown: one number in both files: exit 2, expected 0
       | lint.sh: unknown step or option: cooldown
```

## Verification

| Command | Result | Commit |
|---|---|---|
| `mise x -- bash scripts/lint/test-cooldown.sh` | 11 passed, 0 failed | `9f0cfeff` |
| `mise x -- bash scripts/test-lint.sh` | 177 passed, 0 failed | `9f0cfeff` |
| Task 1: the check on copies of the real files, then with `3d` planted in `mise.toml` | passed, then failed as expected | `9f0cfeff` |
| Task 1: both new scripts are executable | passed | `9f0cfeff` |
| Task 2: `mise.toml` and `mise.upstream.toml` differ from the base in comment lines only | passed | content of `99102e9b` |
| Task 2: one line of `mise.toml` on the cooldown, the citation | passed | content of `99102e9b` |
| Task 2: no `CICD-04` and no "days old" in the skill | passed | content of `99102e9b` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain --no-watch-fs` | `BUILD SUCCESSFUL`, both architecture suites from the build cache | `99102e9b` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 passed, 0 failed, 0 skipped, 0 partial | `99102e9b` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 passed, 0 failed | `99102e9b` |

No Kotlin or Gradle file changed, so Qodana did not run.

## Limit of the check

The check compares numbers of days only. It does not notice when somebody deletes one of the two settings of
`renovate.json5`, or gives the npm rule `null` or a word such as `"one week"`, while the other setting keeps its number.
`renovate.json5` is governed, so the author sees such a change.

## Places of docs/tooling.md that unit F10 can cut

Line numbers are those of `99102e9b`:

- line 249, the plugin update "(7-day cooldown, no automerge)";
- line 567, the bullet "Renovate is the signal" of "GSD updates";
- lines 939, 944 and 949, the three cooldown bullets of "Notes".

## Deviations from Plan

The texts and patches of the plan are applied as they stand. The hunks of `docs/tooling.md` applied two lines below the
numbers in the patch, with the same content.

One order differs from the verify-before-commit skill: Gradle ran once, on `99102e9b`, as the plan says, so
`spotlessCheck` did not run on `9f0cfeff` by itself. `99102e9b` holds every file of `9f0cfeff` unchanged.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The pull request needs the `governance-approved` label: `mise.toml`, `scripts/lint.sh` and `scripts/lint/**` are
  governed.
- `.planning/STATE.md`, the roadmap, the requirements and the work plan are left to the orchestrator.

## Self-Check: PASSED

- Found: `scripts/lint/cooldown.sh`, `scripts/lint/test-cooldown.sh` and the completed todo.
- Found: commits `9f0cfeff` and `99102e9b` in the history of `HEAD`.
