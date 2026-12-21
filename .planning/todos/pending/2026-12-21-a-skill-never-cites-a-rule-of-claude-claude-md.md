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
