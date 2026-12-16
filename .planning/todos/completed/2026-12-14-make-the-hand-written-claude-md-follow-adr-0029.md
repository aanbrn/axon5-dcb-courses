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

## Outcome

2026-12-16, quick task 261216-nei: each rule of the hand-written part of `.claude/CLAUDE.md` that another artifact
owns is now the short sentence a session needs plus a citation of its owner. The Build Rules bullet on test fixtures
keeps one sentence with `checkTestFixtures` and links ADR-0010, amendment of 2026-12-05. The opening of Working Rules
no longer restates the frequency rule and links ADR-0032, which names the `reconcile-knowledge` skill as the owner of
the routing. The planning audit of the task found four more places in the same part and fixed them the same way: the
hook mechanics in the bullet on governed paths now stay in ADR-0015, the list of sections and the reason for the
placeholder profile in the bullet on generated sections stay in ADR-0028, the lint-before-push rule cites ADR-0036, and
the pull-request rule at the top of Agent Git Workflow cites GH-06. The list in Decision Precedence now names
requirements too, because its MapStruct bullet comes from `.planning/REQUIREMENTS.md`. The SUMMARY of the quick task
lists every rule of the hand-written part with its owner.
