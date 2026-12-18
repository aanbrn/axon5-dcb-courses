---
created: 2026-12-18T15:00:00.000Z
title: Check the ADR-0044 glosses in upstream-contribution and the tooling page
area: tooling
severity: minor
files:
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/tooling.md
---

## Problem

`.claude/skills/upstream-contribution/SKILL.md` (lines 18 and 43-44) and `docs/tooling.md` (lines 702 and 727-728)
cite ADR-0044 with a short gloss of its rules (findings judged by their meaning, the author alone confirms clarity).
No pending todo owns them. Found by quick task 261217-kf2.

## Solution

Decide per place, by ADR-0029, whether the gloss is what the reader needs at that point (a citation with a few words
of meaning) or a copy of the rule that can drift. Keep the glosses that only name the rule; cut any that restates its
conditions. If the skill's `description` does not change, `.claude/CLAUDE.md` needs no regeneration. Run the full
lint.
