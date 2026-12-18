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
