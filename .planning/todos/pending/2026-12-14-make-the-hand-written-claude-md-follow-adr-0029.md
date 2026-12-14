---
created: 2026-12-14T16:03:19.000Z
title: Make the hand-written part of .claude/CLAUDE.md follow ADR-0029
area: docs
severity: minor
files:
  - .claude/CLAUDE.md
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The full-read audit of quick task 261214-ssv found that the Build Rules section of `.claude/CLAUDE.md` (lines 465-468)
restates, nearly word for word, the test-fixtures rule that ADR-0010 owns (ADR-0010:343-347), and that its rule about
Working Rules routing (line 509) restates the frequency rule that ADR-0004 and the `reconcile-knowledge` skill state.
The Build Rules exist so that every plan sees these rules from the start, so the decision is whether a short pointer
with the check name keeps that purpose.

## Solution

After ADR-0029 merges, in its own change: reduce each restated rule to a pointer to its owner and the check that
enforces it, keeping the sentence a plan needs. Review the change with the review question of ADR-0029.
