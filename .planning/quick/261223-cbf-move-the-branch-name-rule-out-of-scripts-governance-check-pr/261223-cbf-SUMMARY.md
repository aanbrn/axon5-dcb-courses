---
phase: quick-261223-cbf
plan: 01
subsystem: ci
tags: [governance, github-actions, shell, renovate, adr]

requires:
  - phase: quick-261223-cbg
    provides: the earlier edits of renovate.json5 that this item edits after
provides:
  - scripts/governance/check-branch-name.sh with its own test, run by its own step of the governance job
  - scripts/governance/check-pr.sh with the governed-file rule only, split into named steps
  - each never-exempt reason written in one place, cited by every other copy
affects: [261223-cbb, governance-gate]

actuals:
  tokens: 11080
  tasks: 3
  commits: 4
commits: 4
plan_head_before: 6d011dfdf7713bcaecd92aff51ec4fceb186c91a
plan_head_after: 296a27056c0d722e8f4e3307794e2203daaf4ce1

key-files:
  created:
    - scripts/governance/check-branch-name.sh
    - scripts/governance/test-check-branch-name.sh
    - .planning/todos/completed/2026-12-20-move-the-branch-name-rule-out-of-check-pr-sh-into-its-own-sc.md
  modified:
    - scripts/governance/check-pr.sh
    - scripts/governance/test-check-pr.sh
    - scripts/governance/test-list-pr-files.sh
    - .github/workflows/governance.yml
    - renovate.json5
    - .claude/skills/update-dependencies/SKILL.md
    - docs/adr/0003-governance-gate-trust-boundary.md

key-decisions:
  - "The governance job keeps one job and has one step per rule; the branch-name step runs after a failed step too"
  - "check-pr.sh keeps its file name (batch coordinator's decision), so no governed file is removed"

requirements-completed: [AIDEV-06, GH-07]

coverage:
  - id: D1
    description: "The branch-name rule runs from check-branch-name.sh with the same verdicts and messages"
    requirement: GH-07
    verification:
      - kind: unit
        ref: "/bin/bash scripts/governance/test-check-branch-name.sh (12 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D2
    description: "check-pr.sh decides only the governed-file rule, in named steps with one author comparison"
    requirement: AIDEV-06
    verification:
      - kind: unit
        ref: "/bin/bash scripts/governance/test-check-pr.sh (165 passed, 0 failed, with the BOT_AUTHOR mutation)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The governance job runs both checks as two steps in the pull request's own run"
    verification: []
    human_judgment: true
    rationale: "The new workflow steps run only on the batch pull request; locally they are checked by structure gates, actionlint and zizmor"

duration: 22min
completed: 2026-12-23
status: complete
---

# Quick task 261223-cbf: one script per rule of the pull request governance gate

**The branch-name rule of the governance gate now runs from `check-branch-name.sh` in its own workflow step, and
`check-pr.sh` holds only the governed-file rule, split into named steps.**

## Performance

- **Duration:** 22 min
- **Started:** 2026-12-23T03:48:57Z
- **Completed:** 2026-12-23T04:10:45Z
- **Tasks:** 3
- **Files:** 10 (323 insertions, 217 deletions; `actuals.tokens` is chars/4 of that diff)

## Accomplishments

- `scripts/governance/check-branch-name.sh` holds the branch-name rule; its test starts it with `env -i` and a PATH that
  links only `bash`, and passes the twelve moved cases under /bin/bash.
- The governance job has the steps `Check the governed files` and `Check the branch name`; `governance-success` still
  needs only that job.
- `check_governed_files` is `read_records`, then `classify_file` per record, then `report_verdict`; the author is compared
  with `renovate[bot]` once.
- The never-exempt reasons are written only in the case arms of `never_exempt_reason` (and, as rationale, in the ADRs).
- ADR-0003 names the gate scripts by their directory, with a dated note; the todo is completed with an Outcome.

## Task Commits

1. **Task 1: branch-name rule in its own script** - `c2bd6009` (refactor)
2. **Task 2: named steps and each reason once** - `18d0a7a2` (refactor)
3. **Task 3: other readers of the gate** - `bd005b0b` (docs)
4. **Task 3: close the todo** - `296a2705` (docs)

## Verification

Each verify block was extracted verbatim from the plan and run with /bin/bash.

| Block | Ran on | Result |
|-------|--------|--------|
| Task 1 (both tests, case-name checksums, workflow structure, mutation, lint steps, `spotlessCheck`) | the content committed as `c2bd6009` | first run failed at the gate `test-check-pr.sh passes` (see Issues Encountered); second run `verify: every gate passed`, exit 0 |
| Task 2 (test, named steps, reason counts, BOT_AUTHOR mutation, lint steps with `renovate`, `spotlessCheck`) | the content committed as `18d0a7a2` | `verify: every gate passed`, exit 0 |
| Task 3 (ADR-0003, `run_gate`, todo, full `mise x -- scripts/lint.sh`, `checkAdrs`, `spotlessCheck`, both architecture suites) | `296a2705` | `verify: every gate passed`, exit 0 |

Qodana was not run, because no Kotlin or Gradle file changed.

## Places that cite a never-exempt reason or the moved rule

`git grep -l never_exempt_reason -- . ':!.planning'`:

- `.claude/skills/update-dependencies/SKILL.md` (sections `The GSD pin` and `The Axon Framework IntelliJ plugin`)
- `docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md` (the rationale)
- `docs/tooling.md`
- `governance/governed-paths.txt`
- `renovate.json5` (two comments)
- `scripts/governance/check-pr.sh` (the owner of the rule)
- `scripts/governance/test-check-pr.sh`

No file outside `.planning/` and `docs/adr/` other than `check-pr.sh` states a reason. No file outside `.planning/` other
than `check-branch-name.sh` holds `check_branch_name` or a branch pattern. The branch naming itself is also summarised,
as before this item, in the header comment of `governance.yml`, in the Working Rules of `.claude/CLAUDE.md` (Branches)
and, as a branch name to create, in the `ship-pull-request` and `orchestrate-gsd` skills.

## ADR-0029 review

Questions: 1 one purpose, 2 each rule written only here, 3 links point to owners, 4 the name states the purpose.

| Artifact | 1 | 2 | 3 | 4 |
|----------|---|---|---|---|
| `check-pr.sh` | yes | yes | yes | **no** |
| `check-branch-name.sh` | yes | yes | yes | yes |
| `test-check-pr.sh` | yes | yes | yes | **no** (follows the script) |
| `test-check-branch-name.sh` | yes | see below | yes | yes |
| the governance job | yes | yes | yes | yes |

- **Question 4, `check-pr.sh` and its test.** The name does not state the governed-file rule. It is not fixed here,
  because the batch coordinator decided to keep the name so that no governed file is removed. No pending todo covers it,
  and none was filed.
- **Question 2, the test harness.** `test-check-branch-name.sh` has its own `run_case` and pass/fail reporting, shaped like
  that of `test-check-pr.sh`; a few other shell tests define their own `run_case` too. It is read here as the
  repository's self-contained test layout, which the plan asks for, and not as a copied rule. No pending todo covers it.

## Decisions Made

None beyond the plan's planning decisions.

## Deviations from Plan

No change to a target_text block and no auto-fix under the deviation rules. Two notes:

- The first paragraph of `The GSD pin` in the `update-dependencies` skill already cited `never_exempt_reason` at this base
  (changed by an earlier item of the batch) and still restated a reason. Block K's first and last words matched, so it was
  replaced as planned.
- `gsd-tools` ran from the main checkout's `.claude/gsd-core/bin/`, because the worktree has none (planning decision 12).

**Total deviations:** 0 auto-fixed.

## Issues Encountered

- Task 1: the Edit tool's empty `replace_all` of the head-ref arguments also removed the line break after each one, which
  joined lines of `test-check-pr.sh` (136 passed, 5 failed). The breaks were restored with the Edit tool before any
  commit, and the file was then compared with an expected copy built from HEAD in the scratchpad: no difference.

## Outside this item

- `run_case` of `test-check-pr.sh` and `run_gate` of `test-list-pr-files.sh` still pass the inherited PATH, which the
  tightened Build Rule on shell tests does not allow. Planning decision 10 leaves this to the batch coordinator.

## User Setup Required

None. The batch pull request touches governed paths, so it needs the `governance-approved` label.

## Next Phase Readiness

The batch pull request's own governance run is the first run of the two new workflow steps.

## Self-Check: PASSED

The four task commits are ancestors of HEAD, and the two new scripts and the completed todo exist.
