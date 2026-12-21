---
created: 2026-12-21T09:00:00.000Z
title: A skill never cites a rule of .claude/CLAUDE.md
area: tooling
severity: major
files:
  - .claude/skills/orchestrate-gsd/SKILL.md:14
  - .claude/skills/orchestrate-gsd/SKILL.md:24
  - .claude/skills/orchestrate-gsd/SKILL.md:124
  - .claude/skills/orchestrate-gsd/SKILL.md:240
  - .claude/skills/orchestrate-gsd/SKILL.md:250
  - .claude/skills/orchestrate-gsd/SKILL.md:298
  - .claude/skills/reconcile-knowledge/SKILL.md:99
  - scripts/lint.sh
completed: 2026-12-21
status: completed
---

## Problem

`.claude/CLAUDE.md` is loaded into every session, so every agent already has its rules. A skill that cites or points
back to one of those rules adds nothing and turns the one-way relation (a general rule may point to the skill that
holds its procedure) into a two-way one. Several skills do it today, as of main `faf2d97d`:
`.claude/skills/orchestrate-gsd/SKILL.md` lines 14, 24, 124, 240, 250 and 298, and
`.claude/skills/reconcile-knowledge/SKILL.md` line 99. No rule forbids it and no check catches it: the todo of the
waiting rule asked for such a citation in `verify-before-commit`, and quick task 261221-k4z planned one in
`update-dependencies`. The author asked on 2026-12-21 how a skill can cite CLAUDE.md at all.

A skill naming `.claude/CLAUDE.md` as a file it works on is a different case and stays allowed: regenerating it,
editing it as ADR-0028 allows, the map documents that feed it (`reconcile-knowledge`, `update-dependencies`,
`codebase-map-citations`).

## Solution

The author decided on 2026-12-21:

- The owner ADR of where texts belong (ADR-0048, or ADR-0029 if the planner shows that it owns the direction of links)
  states the rule: a skill never cites or points back to a rule of `.claude/CLAUDE.md`; naming the file as something the
  skill works on is allowed.
- Every current rule citation is reworded so the skill states its own procedure without the back reference.
- A `scripts/lint.sh` step, or an extension of `link-cycles`, fails when a file under `.claude/skills/` cites a rule or
  section of `.claude/CLAUDE.md`, with shell tests under `env -i`, and passes on the cleaned tree.

Runs after C4 (261221-k4z), which drops its own planned citation, and before C5. Verification:
`mise x -- scripts/lint.sh`, a planted citation that the new step reports. Size M.

## Outcome

Done in quick task 261221-nx7 (2026-12-21) on the branch `gsd/phase-4-skill-claude-md-direction`.

- ADR-0029 owns the rule, in the amendment of "Choosing the direction of a link", and the contract of the check, in the
  new section "What the citation check reads". ADR-0029 and not ADR-0048, because ADR-0029 already decides the direction
  of links from how Claude Code loads a text, and the rule is the same kind of decision for the file that every session
  loads. ADR-0048 owns placement and is unchanged.
- The `claude-md-citations` step of `scripts/lint.sh` reads the names from the hand-written part of `.claude/CLAUDE.md`,
  reuses the splitter of the `claude-md` step through an optional fourth argument, and fails on a name in straight double
  quotes in a tracked file under `.claude/skills/`. Its fixture cases in `scripts/test-lint.sh` run under `env -i`: a
  planted citation, a wrapped name, the bold names, a generated name and the allowed mentions of the file.
- The nine citations (eight in `orchestrate-gsd`, one in `reconcile-knowledge`) are reworded. The one that planning
  found beyond this todo's list is the quote of "Coupling and cohesion" in the quick-task steps, which had no file name
  on its line. Each skill now states its own step or names the skill that owns the procedure.
- The project note of `spring-context-di-reasoning` pointed to the file; it is reworded, and the upstream bytes keep the
  pinned blob `35c1f55c72ca404342f81a2d736708f81a05a949`.
- The mentions that remain name a file the skill works on: `codebase-map-citations` 2, `independent-reviews` 1,
  `orchestrate-gsd` 1, `reconcile-knowledge` 3 and `update-dependencies` 1.
- `.claude/CLAUDE.md` has no section "Agent Git Workflow" any more (ADR-0048, update of 2026-12-19). The two Reason lines
  of `orchestrate-gsd` that name the agent git workflow of 2026-11-22 cite a date and a pull request, as ADR-0029 rule 4
  allows, next to steps that the skill states itself, so they stay.
- The two pending todos that asked a skill to cite `.claude/CLAUDE.md` carry a note of 2026-12-21: "Split shipping, CI
  triage and outside changes out of orchestrate-gsd" and "Drop the routing line and restated decisions from
  .claude/CLAUDE.md".

The plan and the summary are in `.planning/quick/261221-nx7-a-skill-never-cites-a-rule-of-claude-cla/`.
