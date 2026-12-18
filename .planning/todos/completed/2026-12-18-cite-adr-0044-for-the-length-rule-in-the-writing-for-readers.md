---
created: 2026-12-18T15:00:00.000Z
title: Cite ADR-0044 for the length rule in the writing-for-readers skill
area: tooling
severity: minor
files:
  - .claude/skills/writing-for-readers/SKILL.md
  - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
---

## Problem

The "Not this skill" section of `.claude/skills/writing-for-readers/SKILL.md` (about line 122) restates the
no-length-norm clause that ADR-0044 owns ("No length norms: no counts of words, sentences or paragraphs, in either
direction"). Lines 105 and 111, also named in the review of quick task 261217-kf0, already cite ADR-0044 after commit
47271156; check them again before editing.

## Solution

Write "No length norms (ADR-0044)" and keep the sentence on the about 5-7 points of the detail tree, which only this
skill states. Check that the skill's `description` does not change, so `.claude/CLAUDE.md` needs no regeneration. Run
the full lint.

## Outcome

2026-12-18, quick task 261218-ts5: the first bullet of Not this skill in the writing-for-readers skill now reads "No
length norms (ADR-0044)." and cites ADR-0044 for the length rule instead of restating it. It keeps the sentence on the
about 5-7 points of the detail tree, which only the skill states. Lines 105 and 111 were checked again and stay: line 111
cites ADR-0044 for the meaning rule, and line 105 belongs to the reader-pass brief, whose reader has no access to an ADR.
The skill's `description` did not change, so `.claude/CLAUDE.md` needed no regeneration.
