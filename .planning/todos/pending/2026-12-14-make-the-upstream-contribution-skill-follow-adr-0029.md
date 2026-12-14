---
created: 2026-12-14T15:40:54.706Z
title: Make the upstream-contribution skill follow ADR-0029
area: tooling
severity: minor
files:
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The audit of quick task 261214-ssv found that `.claude/skills/upstream-contribution/SKILL.md` breaks rule 2 of ADR-0029
(one owner, no copy). Line 20 says the skill "never repeats" the documents it points to, but it does:

- Lines 38-45 restate the review brief of an upstream issue draft: check the facts, cut what a user who hit the problem
  would not write, add only what makes the meaning fuller or clearer, and the meaning criterion with its reasons. The
  rule is owned by ADR-0013 (amendment of 2026-12-12, lines 331-342). Three more artifacts hold the same sentences:
  `docs/tooling.md` lines 640-645 and 696-712, and `docs/templates/upstream-issue.md` lines 8-12.
- Lines 46-48 restate the reader pass and the rule that the author alone confirms clarity. The owners are ADR-0013
  (second amendment of 2026-12-12) and the skill `writing-for-readers`.
- Lines 35-37 restate the plain issue text of ADR-0013 (amendment of 2026-12-11), which the template
  `docs/templates/upstream-issue.md` lines 13-17 also states.

Rule 1 holds: the seven sections follow the lifecycle of one upstream text, so one purpose. Links go from the skill to
its owners only (lines 14-19), so rule 3 holds.

## Solution

After ADR-0029 merges, in its own change: choose one owner of the review brief together with the other four holders (see
the todos for `docs/tooling.md`, `docs/templates/upstream-issue.md` and ADR-0013), keep in the skill only the working
details no other artifact holds (the reasons with their UP records, the CLA or DCO step, the self-contained text rule,
the footer), and replace each copy with a pointer to the owner. Review the change with the review question of ADR-0029.

## Full-read audit findings (2026-12-14)

The full read of ADR-0013 confirms more copies of its rules here: the local CodeRabbit finding rule (SKILL.md:89-95),
the meaning criterion (SKILL.md:39-41) and the findings-only clarity rule (SKILL.md:47-48). Replace them with citations
of the ADR that owns them after the ADR-0013 split.
