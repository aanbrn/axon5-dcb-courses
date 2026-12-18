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

## Outcome

2026-12-18, quick task 261218-ts9: checked the five ADR-0044 glosses by ADR-0029. The two in the
`upstream-contribution` skill (the Start here bullet and the Writing the text bullet) and the two triage glosses in
`docs/tooling.md` (the second opinion and the first sentence of the reader pass) name the rule or the question that
ADR-0044 answers, so they stay. The last sentence of the reader-pass paragraph in `docs/tooling.md` also restated what
the two reader passes return, a condition that ADR-0044 and the reader-pass brief of `writing-for-readers` hold. That
clause is cut, and the sentence keeps that the author alone confirms the clarity of a text (ADR-0044). The skill did
not change, so `.claude/CLAUDE.md` was not regenerated.
