---
phase: quick-261225-9th
plan: 01
subsystem: ci
tags: [governance, github-actions, shell, adr, conventional-commits, renovate]

requires:
  - phase: quick-261223-cbf
    provides: one script and one step per rule of the governance job
provides:
  - scripts/governance/check-pr-title.sh with its env -i test, run by the governance job
  - ADR-0049 as the one owner of the pull request title rule
  - a written way to retitle a phase pull request that /gsd-ship opened
affects: [governance-gate, phase-ship, GH-05]

actuals:
  tokens: 5867
  tasks: 3
  commits: 3
commits: 3
plan_head_before: 2aee4456acb9026766dbaf707c6f4382e964f854
plan_head_after: 539d43ec3bbe06ff735e4be5a965fc4bd85d7332

tech-stack:
  added: []
  patterns:
    - "A rule on event data lives in its own tested script that receives the value through env and never prints it"

key-files:
  created:
    - scripts/governance/check-pr-title.sh
    - scripts/governance/test-check-pr-title.sh
    - docs/adr/0049-pull-request-titles-in-the-conventional-commits-form.md
    - .planning/todos/completed/2026-12-23-give-the-pull-request-title-rule-one-owner-and-a-check.md
  modified:
    - .github/workflows/governance.yml
    - .github/CONTRIBUTING.md
    - .claude/skills/ship-pull-request/SKILL.md
    - .claude/skills/merge-pull-request/SKILL.md
    - renovate.json5

key-decisions:
  - "ADR-0049 owns the title form, the nine types, the reference suffix and the check; other texts cite it"
  - "The check reads type, scope, ! and description, not the reference suffix, which stays a review duty"

requirements-completed: [GH-07]

coverage:
  - id: D1
    description: "A pull request title without an allowed type fails the check script; Renovate title forms pass"
    requirement: GH-05
    verification:
      - kind: unit
        ref: "/bin/bash scripts/governance/test-check-pr-title.sh (29 passed, 0 failed; fails under three mutations)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The governance job runs the check as its last step on the pull request's own run"
    requirement: GH-05
    verification: []
    human_judgment: true
    rationale: "The step runs only on GitHub; locally it is covered by structure gates, actionlint and zizmor"
  - id: D3
    description: "ADR-0049 owns the rule and the contributing guide, both skills and the Renovate comment cite it"
    verification:
      - kind: other
        ref: "Task 2 verify block of 261225-9th-PLAN.md (verify: every gate passed)"
        status: pass
    human_judgment: true
    rationale: "Gates check citations and the single backticked type list; clarity is the author's to confirm (ADR-0044)"
  - id: D4
    description: "The todo on the title rule is completed with an Outcome"
    verification:
      - kind: other
        ref: "Task 3 verify block of 261225-9th-PLAN.md (verify: every gate passed)"
        status: pass
    human_judgment: false

duration: 24min
completed: 2026-12-25
status: complete
---

# Quick task 261225-9th: one owner and a check for the pull request title rule

**The governance job now fails a pull request title without a Conventional Commits type, and ADR-0049 is the one place
that states the title rule.**

## Performance

- **Duration:** 24 min
- **Started:** 2026-12-25T00:36:04Z
- **Completed:** 2026-12-25T00:59:56Z
- **Tasks:** 3 of 3
- **Files:** 9 in the diff (the todo move counts once), 286 insertions, 11 deletions

## For the pull request

- Title: `ci(governance): check that every pull request title starts with a Conventional Commits type (quick task 261225-9th)`
- It touches governed paths (`scripts/governance/`, `.github/`, `renovate.json5`), so it needs the
  `governance-approved` label.
- Its own governance run should show the step `Check the pull request title` with the line
  `governance: the pull request title starts with an allowed Conventional Commits type`.
- GH-05 must stay Pending: this item brings only its pull request title part forward, and Phase 12 owns the rest.

## Accomplishments

- `scripts/governance/check-pr-title.sh` matches `PR_TITLE` against the nine types, prints fixed text only, and fails
  closed on an empty title. Its test starts it with `env -i` and a PATH that links bash alone.
- The step `Check the pull request title` is the last step of the governance job and also runs after a failed step.
- ADR-0049 states the form, the types, the reference suffix and why `style` and `revert` are left out. Its figures were
  recounted at 58b5f183: 289 subjects, ten outside the form, no `perf`, `style` or `revert`.
- The `renovate.json5` comment now gives the real Renovate title types. Its non-comment lines are identical to before.

## Task Commits

1. **Task 1: check script, test and workflow step** - `e4e01148` (ci)
2. **Task 2: ADR-0049 and the citing texts** - `d1dc4992` (docs)
3. **Task 3: close the todo** - `539d43ec` (docs)

Task 1 was test-first: the test ran red (0 passed, 29 failed) before the script existed. The plan orders one commit,
so there is no separate RED commit. The tracer gate re-ran the Task 1 verify block on `e4e01148` before Task 2.

## Verification

| Command | Result | Ran on |
| ------- | ------ | ------ |
| `/bin/bash scripts/governance/test-check-pr-title.sh` | 29 passed, 0 failed | `e4e01148`, `539d43ec` |
| Task 1 verify block of the PLAN | `verify: every gate passed` | staged content of `e4e01148`, then `e4e01148` |
| `mise x -- scripts/lint.sh actionlint zizmor shellcheck editorconfig reuse typos latin-script shell-tests-and-isolation` | every step ok | `e4e01148` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | `e4e01148` |
| Task 2 verify block of the PLAN | `verify: every gate passed` | content of `d1dc4992` |
| Task 3 verify block of the PLAN | `verify: every gate passed` | `539d43ec` |
| `mise x -- scripts/lint.sh` | all 18 steps ok | `539d43ec` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | `539d43ec` |
| `mise x -- renovate --platform=local --dry-run=extract` (and `lookup`), no token | both exit 0; 193 dependencies extracted | `539d43ec` |

Qodana did not run, because no Kotlin or Gradle file changed. Vale in the Task 2 lint run printed three warnings in
`docs/agent-skills-survey.md`, which this item does not touch.

The lookup dry run had no GitHub token and logged a host error of the `java-version` datasource, and it proposed no
update, so it says little about grouping. That no setting changed rests on the identical non-comment lines.

## Deviations from Plan

The target_text blocks were applied unchanged. No auto-fixes were needed.

1. **[Rule 2] Renovate dry runs added.** The plan's blocks run only the validator, while `verify-before-commit` also
   asks for extract and lookup dry runs after a change to `renovate.json5`. No file changed for this.
2. **The todo Outcome names one more citing place** than the plan lists: the header comment of
   `.github/workflows/governance.yml`, which block C adds.
3. **`requirements-completed` lists GH-07 only**, although the plan's `requirements` also names GH-05. The plan says
   GH-05 stays pending.
4. **One ADR-0029 "no" is not fixed** (the test harness, below), against planning decision 14: a shared harness would
   add a file outside the planned paths and change the sibling tests.

## ADR-0029 review

The questions: 1 one purpose, 2 each rule written only here, 3 links point to owners, 4 the name states the purpose.

| Artifact | 1 | 2 | 3 | 4 | Evidence for a note |
| -------- | - | - | - | - | ------------------- |
| ADR-0049 | yes | yes | yes | yes | The type list also lives in the script, its test and the `type:` labels, which its Confirmation names to change together. The Renovate title types are a fact that the `renovate.json5` comment also gives. |
| `check-pr-title.sh` | yes | yes | yes | yes | Its failure message repeats the form and the retitle-not-rerun fact for the reader of the log (block A). |
| `test-check-pr-title.sh` | yes | no | yes | yes | The `env -i` setup, its comment and the `run_case` shape repeat `test-check-branch-name.sh`, as every self-contained governance test does. Not fixed (deviation 4). |
| `governance.yml` and its new step | yes | yes | yes | yes | The header comment summarises each of the three rules in one clause and cites ADR-0049 for the new one. |
| `merge-pull-request` skill | yes | yes | yes | yes | The new bullet says a rerun replays the old title, which the Consequences of ADR-0049 also say; here it is a step of the procedure. |
| `ship-pull-request` skill | yes | yes | yes | yes | Cites ADR-0049 only. |

## Places that cite ADR-0049

`git grep -l ADR-0049 -- . ':!.planning'`: `.claude/skills/merge-pull-request/SKILL.md`,
`.claude/skills/ship-pull-request/SKILL.md`, `.github/CONTRIBUTING.md`, `.github/workflows/governance.yml`,
`docs/adr/0049-pull-request-titles-in-the-conventional-commits-form.md`, `renovate.json5` and
`scripts/governance/check-pr-title.sh`.

## Left for the Phase 4 map refresh

`.planning/codebase/ARCHITECTURE.md` (line 247) and `.planning/codebase/INTEGRATIONS.md` (lines 137-140) name the
governance rules without the title rule, and so does the line of `.claude/CLAUDE.md` generated from the first.
`/gsd-map-codebase` at the start of Phase 4 refreshes them (ADR-0004).

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

---
*Quick task: 261225-9th*
*Completed: 2026-12-25*

## Self-Check: PASSED

The created files exist, and `e4e01148`, `d1dc4992` and `539d43ec` are ancestors of HEAD.
