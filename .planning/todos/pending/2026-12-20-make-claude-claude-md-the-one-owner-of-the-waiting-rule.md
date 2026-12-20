---
created: 2026-12-20T12:00:00.000Z
title: Make .claude/CLAUDE.md the one owner of the waiting rule
area: tooling
severity: major
files:
  - .claude/CLAUDE.md:528-530
  - .claude/skills/verify-touched-modules/SKILL.md:98-122
  - .claude/skills/verify-touched-modules/SKILL.md:112
  - .claude/skills/update-dependencies/SKILL.md:32
---

## Problem

Two texts own how an agent waits, and they contradict each other (question 2 of ADR-0029). `.claude/CLAUDE.md:528-530`
(Working Rule "Operating a tool") says "Wait with the tool's own blocking command (`gh pr checks --watch`, `gh run watch
--exit-status`), never with a sleep loop". Section 4 of `verify-touched-modules` ("Wait for a gate without hanging",
`SKILL.md:98-122`) prescribes bounded wait loops: "Give every wait loop an upper bound" (`:112`). And
`update-dependencies/SKILL.md:32` relies on the skill for a wait that has no blocking command, a Renovate rebase: "with
a loop that has an upper bound (`verify-touched-modules`, section 4)". So the absolute "never with a sleep loop" is
false for a real case the repository meets. ADR-0029 audit T-03.

## Solution

The author decided on 2026-12-20 that `.claude/CLAUDE.md` owns the rule, because waiting applies to every session and
not only to gates: "wait with the tool's blocking command; else a loop with an upper bound". Rewrite the "Operating a
tool" sentence to that rule. Reduce section 4 of the verification skill to the gate-specific mechanics (logging the exit
status, matching the process) and cite the CLAUDE.md rule for the rule itself; `update-dependencies` cites the CLAUDE.md
rule instead of the skill section.

Verification: `mise x -- scripts/lint.sh` (claude-md and link-cycles steps); read the three texts together and check
that only CLAUDE.md states when a loop is allowed. Size S.
