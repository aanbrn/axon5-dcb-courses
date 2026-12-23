---
phase: quick-261223-cbe
plan: 01
subsystem: tooling
tags: [adr, shell, naming, adr-0029, adr-0044]

requires: []
provides:
  - "The ADR subsection check and its shell test under names that state their one purpose"
affects: [ADR authoring, Phase 13 documentation site]

actuals:
  tokens: 25995
  tasks: 2
  commits: 3

commits: 3
plan_head_before: c5f515c5809ee8283798d44e581a464e878f88eb
plan_head_after: 35762c218d60b20a104713838c7c178da98a72a5

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - scripts/adr/check-coming-from-aggregates.sh
    - scripts/adr/test-check-coming-from-aggregates.sh
    - .planning/todos/completed/2026-12-20-rename-scripts-adr-shape-check-sh-to-check-coming-from-aggre.md
  modified:
    - docs/templates/adr.md
    - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
    - .planning/PROJECT.md
    - .planning/ROADMAP.md
    - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md

key-decisions:
  - "The rename changes names only: checks, output lines, the last line `shape: PASS` or `shape: FAIL (<count>)` and exit codes are unchanged."

patterns-established: []

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "The check and its shell test carry the new name as git renames with mode 100755, with unchanged behaviour"
    requirement: DOC-03
    verification:
      - kind: unit
        ref: "scripts/adr/test-check-coming-from-aggregates.sh (72 passed, 0 failed under /bin/bash)"
        status: pass
      - kind: other
        ref: "scripts/adr/check-coming-from-aggregates.sh over ADR-0020, 0021, 0023, 0024, 0026 and 0039 (six times shape: PASS)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Every current text that cites the check names it by the new name; only the planning history keeps the old one"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "Task 2 gate `current files` (git grep -l -F for the old name, history excluded): no hit"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0044 carries the commit day and one dated note; the todo is completed with an Outcome"
    verification:
      - kind: other
        ref: "Task 2 gates `ADR-0044 date and note`, `ADR-0044 cksum` and `todo`; checkAdrs"
        status: pass
    human_judgment: false

duration: 17min
completed: 2026-12-23
status: complete
---

# Quick task 261223-cbe: name the ADR subsection check after the subsection it checks

**`scripts/adr/shape-check.sh` is now `scripts/adr/check-coming-from-aggregates.sh`, with its shell test, and every
current text cites the new name.**

## Performance

- **Duration:** about 17 min
- **Started:** 2026-12-23T03:03:23Z
- **Completed:** 2026-12-23T03:19:55Z
- **Tasks:** 2 of 2
- **Files:** 8 (two renamed scripts, five edited texts, the moved todo)
- **Tokens:** 25995 by chars/4 over the changed files; the realized diff alone is about 4970.

## Task Commits

1. **Task 1 (tracer): rename the script and its test, repoint the template** - `4d11d079` (refactor)
2. **Task 2: cite the new name in ADR-0044 and the planning texts** - `f741979f` (docs)
3. **Task 2: close the todo** - `35762c21` (docs)

The tracer gate ran again after commit 1 (`Task 1 verify: rc=0`) before Task 2 started.

Paths of the commits, as the Task 2 verify block printed them:

```text
R053  .planning/todos/pending/2026-12-20-rename-...aggre.md -> .planning/todos/completed/2026-12-20-rename-...aggre.md
M     .planning/PROJECT.md
M     .planning/ROADMAP.md
M     .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md
M     docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
M     docs/templates/adr.md
R097  scripts/adr/shape-check.sh -> scripts/adr/check-coming-from-aggregates.sh
R091  scripts/adr/test-shape-check.sh -> scripts/adr/test-check-coming-from-aggregates.sh
```

## Measured gate values

- Renamed test: exit 0, `72 passed, 0 failed`.
- Six ADRs with the subsection: 6 of 6 end with `shape: PASS`.
- The cksum gates of the script, the test, the template, ADR-0044 and the path-only guards of PROJECT.md, ROADMAP.md and
  the seed all passed, as did the width, mode and index gates.
- Current files that name the old script: 0.
- Before the commits of Task 2, only the gates `todo`, `current files` (the pending todo) and `uncommitted` printed
  `FAIL`, as the plan expects.

## Verification

| Command | Result | Commit |
|---------|--------|--------|
| Task 1 verify block, with `mise x -- scripts/lint.sh shellcheck editorconfig reuse typos vale latin-script` | 6 steps passed, `rc=0` | tree of `4d11d079`, before and after the commit |
| `mise x -- ./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | `4d11d079` |
| `mise x -- scripts/lint.sh` | 18 steps, 18 passed, 0 failed, 0 skipped | `35762c21` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL` | `35762c21` |

In the last Gradle run all four tasks were `UP-TO-DATE`. The run before the Task 2 commits, on the same ADR and
template content, executed `checkAdrs` and `spotlessCheck` and took both architecture suites `FROM-CACHE`. Qodana did
not run, because no Kotlin or Gradle file changed. Vale printed three `Google.FirstPerson` warnings in
`docs/agent-skills-survey.md`, which this item does not touch.

## ADR-0029 review

Each artifact was asked the four questions of ADR-0029 Confirmation (purpose, one owner, links, name).

| Artifact | Purpose | Owner | Links | Name |
|----------|---------|-------|-------|------|
| `scripts/adr/check-coming-from-aggregates.sh` | yes | yes | yes | yes |
| `scripts/adr/test-check-coming-from-aggregates.sh` | yes | yes | yes | yes |
| `docs/templates/adr.md` (with its Coming from aggregates paragraph) | yes | **no** | yes | yes |
| `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md` | yes | **no** | yes | yes |

- **Script and test, note on Owner:** their header comments list the rules they check or prove and cite the template as
  the owner. This was judged a description of the check, not a second owner.
- **Template, Owner "no":** the DOC-03 row of Cross-Cutting Conventions in `.planning/ROADMAP.md` restates the whole
  `Coming from aggregates` subsection rule of the template. No pending todo covers it.
- **ADR-0044, Owner "no":** the meaning rule is restated in `.claude/skills/independent-reviews/SKILL.md` (the brief of
  the fact pass, which cites ADR-0044) and in check question 5 of `.claude/skills/writing-for-readers/SKILL.md`. No
  pending todo covers it.

Neither "no" is caused by this change, so neither was fixed and no todo was filed (plan decision 11).

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

None - plan executed exactly as written. The two verify blocks were extracted from the plan into scratch scripts and run
with `/bin/bash`.

## Issues Encountered

None.

## User Setup Required

None.

## Next Phase Readiness

`.planning/STATE.md` was not edited. Its Pending Todos entry for this todo is left for the batch coordinator.

## Self-Check: PASSED

The two renamed files, the completed todo and this summary exist, and commits `4d11d079`, `f741979f` and `35762c21` are
ancestors of HEAD.

---
*Quick task: 261223-cbe*
*Completed: 2026-12-23*
