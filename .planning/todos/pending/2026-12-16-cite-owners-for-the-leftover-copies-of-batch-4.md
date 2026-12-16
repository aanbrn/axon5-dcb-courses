---
created: 2026-12-16T16:00:00.000Z
title: Cite owners for the leftover copies found in ADR-0029 batch 4
area: docs
severity: minor
files:
  - .claude/skills/verify-touched-modules/SKILL.md
  - docs/event-model/create-course.md
  - .claude/skills/writing-for-readers/SKILL.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/templates/upstream-record.md
---

## Problem

Quick batch 261216-nec found single leftover copies: `.claude/skills/verify-touched-modules/SKILL.md:78` states the
lint-before-push rule without citing ADR-0036 (261216-nei); `docs/event-model/create-course.md:11-14` restates the
course-name bounds that ADR-0022 owns (261216-nek); the triage sentence after line 111 of
`.claude/skills/writing-for-readers/SKILL.md` still restates the meaning rule of ADR-0044 (the ADR-0044 item of the
batch, whose SUMMARY proposes a rewording); the lifecycle and markers paragraphs of `docs/templates/upstream-record.md`
say what the Lifecycle and Markers bullets of ADR-0013 say, and ADR-0013:44 keeps the clause "which is what the advisory
matches", which may be a reason citation (allowed by ADR-0029 rule 4) or a copy of ADR-0031 (261216-neh SUMMARY gives
both readings).

## Solution

Replace each copy with a citation of its owner. For the template and ADR-0013, decide which one owns the lifecycle
and markers text and make the other cite it; keep the advisory clause if it reads as the reason of the product-key rule.
