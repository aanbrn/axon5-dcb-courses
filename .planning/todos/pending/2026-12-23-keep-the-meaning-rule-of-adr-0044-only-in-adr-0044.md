---
created: 2026-12-23T07:59:08.035Z
title: Keep the meaning rule of ADR-0044 only in ADR-0044
area: docs
severity: minor
files:
  - .claude/skills/independent-reviews/SKILL.md:46-51
  - .claude/skills/writing-for-readers/SKILL.md:56-58
  - .claude/skills/writing-for-readers/SKILL.md:85
  - .claude/skills/writing-for-readers/SKILL.md:113-116
  - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:41-48
---

## Problem

ADR-0044 owns the rule that a finding on a text counts when the change makes the meaning fuller or clearer, with no
length norm. It is restated (question 2 of ADR-0029) in:

- `.claude/skills/independent-reviews/SKILL.md:47-49`, the brief of the fact pass, although `:14` and `:51` cite the ADR
- `.claude/skills/writing-for-readers/SKILL.md:56-58`, point 5 of the pattern
- `.claude/skills/writing-for-readers/SKILL.md:85`, check question 5
- `.claude/skills/writing-for-readers/SKILL.md:113-116`, the triage bullets, to the extent that they repeat the rule
  and add no case of their own

A completed todo of 2026-12-18 judged the short glosses in `upstream-contribution` and `docs/tooling.md`; it did not
cover these places.

## Solution

End state: the rule is written in ADR-0044 alone. A skill keeps what is its own, a writing instruction, a check
question or a triage case, and cites the ADR where the finding rule is meant. A brief that goes to a reviewer who
cannot read the repository may need the words; decide that case and record why it is or is not a copy. Proof: each
listed place is either a citation or a named instruction of the skill, and `mise x -- scripts/lint.sh` passes. Size S.
