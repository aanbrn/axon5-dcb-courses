---
phase: quick-261221-k4z
plan: 01
subsystem: agent-guidance
tags: [claude-md, project-skills, codebase-map, adr-0029, adr-0035, ownership]
requires: []
provides:
  - "One owner for how an agent waits: the Working Rule Operating a tool of .claude/CLAUDE.md"
  - "One owner for the lint, Qodana and evidence procedure: verify-before-commit, sections 3 and 6"
  - "One cited owner for the suppression rule: ADR-0035"
affects: [verify-before-commit, update-dependencies, codebase map, .claude/CLAUDE.md]
actuals:
  tokens: 6700
  tasks: 3
  commits: 3
plan_head_before: 2c8f6ebe0b430eba257ea28748e9aa14b13b1c3c
plan_head_after: 0c9f6885d082ff380377392acaad559b13f85be6
tech-stack:
  added: []
  patterns: ["cite the owner, never restate its rule", "one-direction link between CLAUDE.md and a skill"]
key-files:
  created:
    - .planning/todos/completed/2026-12-20-make-the-pre-commit-verification-skill-the-one-owner-of-its.md
    - .planning/todos/completed/2026-12-20-make-claude-claude-md-the-one-owner-of-the-waiting-rule.md
    - .planning/todos/completed/2026-12-20-make-adr-0035-the-cited-owner-of-the-suppression-rule.md
  modified:
    - .claude/CLAUDE.md
    - .claude/skills/verify-before-commit/SKILL.md
    - .claude/skills/update-dependencies/SKILL.md
    - .planning/codebase/TESTING.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/ARCHITECTURE.md
    - .planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md
    - .planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md
    - .planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md
key-decisions:
  - "Section 4 of verify-before-commit neither states nor cites the waiting rule (planning decision 1, settled by the orchestrator)"
  - "The pre-push lint step moved from section 2 into section 3 of the skill, whose heading now names both duties"
  - "The map cites ADR-0035 in one line and names the skill nowhere"
requirements-completed: [AIDEV-02]
duration: 12 min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-k4z Plan 01: Give the verification, waiting and suppression rules one owner Summary

**The waiting rule lives only in the Working Rule "Operating a tool", the lint, Qodana and evidence procedure only in `verify-before-commit`, and the suppression rule is cited from ADR-0035 everywhere else, with no link cycle and a regenerated `.claude/CLAUDE.md`.**

## Performance

- **Duration:** about 12 min of edits and gates, plus a 5 min full lint run
- **Tasks:** 3
- **Files modified:** 12 (three todos moved to `completed`)

## Accomplishments

- The Working Rule "Lint before every push" is one line that cites `verify-before-commit` and names no command. Section 3
  of the skill (heading "Run Qodana once per unit of work and lint before every push") holds the lint and Qodana steps
  before a push; section 2 no longer does; section 6 stays the only home of the evidence rule.
- The Working Rule "Operating a tool" says how an agent waits. Section 4 of the skill keeps only the gate mechanics.
  `update-dependencies` step 3 cites the Working Rule.
- Both touched skills cite ADR-0035 for the suppression rule. CONVENTIONS.md cites it in one line, ARCHITECTURE.md lost
  the routing line, TESTING.md and CONVENTIONS.md no longer restate the evidence rule or name the skill.
- The three todos are closed with an Outcome section, and the line references of three other pending todos point at
  their text again.

## Task Commits

1. **Task 1 (tracer): the verification skill owns its rules** - `3ea9450c` (docs)
2. **Task 2: the Working Rule owns the waiting rule, both skills cite ADR-0035** - `104888e4` (docs)
3. **Task 3: ADR-0035 cited in the map, CLAUDE.md regenerated, references fixed** - `0c9f6885` (docs)

The orchestrator commits this SUMMARY, the PLAN and STATE.

## The three waiting texts side by side (human-check of Task 2)

Working Rule "Operating a tool" of `.claude/CLAUDE.md` (the only text that says when a loop is allowed and that it has
an upper bound):

> Wait with the tool's own blocking command (`gh pr checks --watch`, `gh run watch --exit-status`) or, for a command
> that the shell tool runs in the background, with the tool's report of its end. Where neither exists, such as for a
> Renovate rebase, wait with a loop that has an upper bound.

Section 4 of `verify-before-commit` (gate mechanics only, nothing on loops or bounds):

> Run a gate in the background only when it can outlast the longest timeout that the shell tool allows, and launch it
> so that its exit status survives. When the shell tool runs the command in the background, its report of the end
> carries the exit status (the Claude Code Bash tool with `run_in_background` does).
>
> Otherwise launch the command so that its log ends with its exit status, for example
> `scripts/qodana.sh >"$log" 2>&1; echo "exit $?" >>"$log"`, and read that last line. Or keep the process id from `$!`
> and check it with `kill -0`, because `wait` works only in the shell that started the process. Section 3 decides on
> the exit status, so a wait that loses it is not enough, and a wait that ends without it leaves the status `blocked`
> (section 6).

Step 3 of "A Renovate pull request merged by hand" in `update-dependencies` (cites the owner, says nothing about a bound):

> Wait until the head commit differs from the one of step 1, as the Working Rule "Operating a tool" of
> `.claude/CLAUDE.md` says. Renovate acts on its next run. Never merge on the checks of the head from before its
> rebase, because they ran on the old base.

## Why section 4 does not cite the Working Rule

The waiting-rule todo asked section 4 to cite the CLAUDE.md rule, and the verification todo asked the Working Rule
"Lint before every push" to cite the skill. Together they close a two-artifact link cycle. The planner measured it with
the repository's own `link-cycles` step on a scratch copy at faf2d97d: one added line in the skill naming `.claude/CLAUDE.md`
in a code span gives "cycle of 2 artifacts". A plain-text citation would hide the same two-way use from the check, which
ADR-0029 rule 3 forbids. So the skill states no waiting rule and does not cite it; every session loads the Working Rule
anyway. The orchestrator settled this before execution. After the edits `link-cycles` reports "146 dependencies from 261
links between 91 artifacts, no cycle". `update-dependencies` does cite `.claude/CLAUDE.md` in a code span, in one direction
only, because `.claude/CLAUDE.md` does not link to that skill.

## Owner of each rule this change touches

| Rule | Owner after this change |
|---|---|
| How an agent waits (blocking command, else a bounded loop) | Working Rule "Operating a tool" of `.claude/CLAUDE.md` |
| Gate exit status, process matching, the `blocked` status of a lost wait | `verify-before-commit`, sections 4 and 6 |
| When to verify and lint | Working Rules "Verify after every fix round" and "Lint before every push" |
| Lint and Qodana procedure, evidence rule | `verify-before-commit`, sections 3 and 6; `scripts/lint.sh`: ADR-0036 |
| Fix a finding, never silence it | ADR-0035 (D-27); agent procedure: `verify-before-commit`, section 5 |
| Which checks the pre-commit hook runs | `lefthook.yml` |
| Generated sections of `.claude/CLAUDE.md` | their sources, written by `generate-claude-md` (ADR-0028) |
| How a map document is edited by hand | `codebase-map-citations` |
| No link cycles | ADR-0029, `link-cycles` step |

## ADR-0029 review questions per touched artifact

Q1 one purpose, Q2 every rule written only here, Q3 links point to owners and none back, Q4 the name states the purpose.

| Artifact | Q1 | Q2 | Q3 | Q4 | Covering todo for a "no" |
|---|---|---|---|---|---|
| `.claude/CLAUDE.md` | no | no | yes | yes | T-12 "Drop the routing line and restated decisions from .claude/CLAUDE.md"; "Give the shell-test isolation rule one owner and a named step"; "Move the two amendments of ADR-0010 to their owners"; "Split shipping, CI triage and outside changes out of orchestrate-gsd" |
| `verify-before-commit` skill | yes | yes for the rules of this change (waiting, evidence, suppression, lint) | yes, no link back to `.claude/CLAUDE.md` | yes | none |
| `update-dependencies` skill | no | no | yes | yes | "Make update-dependencies the one owner of the Axon plugin checksum steps"; "Make ADR-0046 the one owner of the seven-day cooldown" |
| `TESTING.md` | yes | no (versions) | yes | yes | "Name catalog keys and pin files instead of versions in map documents" |
| `CONVENTIONS.md` | yes | yes for the evidence and suppression rules | yes | yes | none |
| `ARCHITECTURE.md` | yes | no | yes | yes | T-12 todo; "Move STATE_CHANGING_COMMANDS into its own file" |

Planning decisions 4 and 5 listed the "no" answers found in planning (the suppression bullet of CONVENTIONS.md and the
routing line of ARCHITECTURE.md, section 5 of the skill and the Qodana image step of `update-dependencies`); this change
fixed all four. No "no" outside the covering todos was found.

## Deviations from Plan

None - plan executed exactly as written. Line references were taken from the files (`grep -n`), not from the plan's
numbers: the T-12 todo now points at `.claude/CLAUDE.md:538` (the plan's `537` plus the net growth of the Working Rules
before it), the slice-packages todo at `CONVENTIONS.md:20-22` and the results todo at `CONVENTIONS.md:76`.

## Issues Encountered

None. The proof `git grep -n 'never enough evidence'` finds only the plan and the completed todo; the skill's own sentence
says "never enough" without the word "evidence", so it does not match that phrase (the `rg` gate of Task 1 on
`never enough` finds exactly one line, in section 6 of the skill).

## Known Stubs

None.

## Threat Flags

None. No network endpoint, auth path or file access pattern changed.

## Verification

Commands ran from the worktree root; "ran on" is the commit that was HEAD or just created.

- `mise x -- scripts/lint.sh claude-md link-cycles` (Task 1): both steps ok, ran on the Task 1 content before `3ea9450c`.
- Task 1 gates (lint trigger, section 2 and 3 text, map copies, todo, `rg 'never enough'`): all passed, `3ea9450c`.
- `mise x -- scripts/lint.sh claude-md link-cycles` (Task 2): both steps ok ("no cycle"), before `104888e4`.
- Task 2 gates (19 checks on the three waiting texts, ADR-0035 citations, 349 lines of `update-dependencies`): all
  passed, `104888e4`.
- `mise x -- scripts/lint.sh claude-md link-cycles` (Task 3): both steps ok, before `0c9f6885`.
- Task 3 gates (map citations, generated sections, todos, three reference checks, line-width ceilings 2, 13, 19, 20, 0):
  all passed, `0c9f6885`.
- `mise x -- scripts/lint.sh` (all steps): `lint summary: 15 steps, 15 passed, 0 failed, 0 skipped, 0 partial`, on `0c9f6885`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL`, on `0c9f6885`.
- `git status --porcelain` after the last commit: empty. Qodana and the module checks did not run: no Kotlin or Gradle
  file changed (planning decision 8).

## Next Phase Readiness

Branch commits are ready for the orchestrator to commit the plan, this SUMMARY and STATE, then ship.

## Self-Check: PASSED

- All three completed todos exist and the pending copies are gone.
- Commits `3ea9450c`, `104888e4` and `0c9f6885` are on the branch.

## Change after execution

The orchestrator removed the citation of `.claude/CLAUDE.md` from step 3 of `update-dependencies` after the merge. The
author decided on 2026-12-21 that a skill never cites a rule of `.claude/CLAUDE.md`: the file is loaded into every
session, so the rule already reaches every agent, and the citation only adds a back reference. Step 3 now says what to
wait for and that no command blocks until then; how to wait is the Working Rule "Operating a tool". The rule itself,
the rewording of the remaining citations in `orchestrate-gsd` and `reconcile-knowledge` and a lint step are the todo
"A skill never cites a rule of .claude/CLAUDE.md" (work plan unit C4a). The quotes of step 3 above show the text before
this change.
