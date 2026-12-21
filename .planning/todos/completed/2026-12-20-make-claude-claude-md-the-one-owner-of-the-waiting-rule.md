---
created: 2026-12-20T12:00:00.000Z
title: Make .claude/CLAUDE.md the one owner of the waiting rule
area: tooling
severity: major
files:
  - .claude/CLAUDE.md:528-530
  - .claude/skills/verify-before-commit/SKILL.md:98-122
  - .claude/skills/verify-before-commit/SKILL.md:112
  - .claude/skills/update-dependencies/SKILL.md:32
completed: 2026-12-21
status: completed
---

## Problem

Two texts own how an agent waits, and they contradict each other (question 2 of ADR-0029). `.claude/CLAUDE.md:528-530`
(Working Rule "Operating a tool") says "Wait with the tool's own blocking command (`gh pr checks --watch`, `gh run watch
--exit-status`), never with a sleep loop". Section 4 of `verify-before-commit` ("Wait for a gate without hanging",
`SKILL.md:98-122`) prescribes bounded wait loops: "Give every wait loop an upper bound" (`:112`). And
`update-dependencies/SKILL.md:32` relies on the skill for a wait that has no blocking command, a Renovate rebase: "with
a loop that has an upper bound (`verify-before-commit`, section 4)". So the absolute "never with a sleep loop" is
false for a real case the repository meets. ADR-0029 audit T-03.

## Solution

The author decided on 2026-12-20 that `.claude/CLAUDE.md` owns the rule, because waiting applies to every session and
not only to gates: "wait with the tool's blocking command; else a loop with an upper bound". Rewrite the "Operating a
tool" sentence to that rule. Reduce section 4 of the verification skill to the gate-specific mechanics (logging the exit
status, matching the process) and cite the CLAUDE.md rule for the rule itself; `update-dependencies` cites the CLAUDE.md
rule instead of the skill section.

Verification: `mise x -- scripts/lint.sh` (claude-md and link-cycles steps); read the three texts together and check
that only CLAUDE.md states when a loop is allowed. Size S.

## Outcome

Done in quick task 261221-k4z (2026-12-21) on the branch `gsd/phase-4-rule-owners`. The Working Rule "Operating a tool"
says how an agent waits: with the tool's own blocking command, or the shell tool's report of the end of a background
command, and with a loop that has an upper bound where neither exists, such as for a Renovate rebase. Section 4 of
`verify-before-commit` keeps the gate mechanics and does not cite the rule, because `.claude/CLAUDE.md` links to the
skill and a link back would close a cycle. `update-dependencies` cites the Working Rule. The plan is in
`.planning/quick/261221-k4z-give-the-verification-waiting-and-suppre/`.

Change of 2026-12-21: `update-dependencies` does not cite the Working Rule after all. The author decided that a skill
never cites a rule of `.claude/CLAUDE.md`, which every session loads; step 3 says what to wait for and leaves how to wait
to the Working Rule. Todo "A skill never cites a rule of .claude/CLAUDE.md" covers the remaining citations.
