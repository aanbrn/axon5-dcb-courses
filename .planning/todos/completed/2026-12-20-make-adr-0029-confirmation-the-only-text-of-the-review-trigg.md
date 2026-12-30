---
created: 2026-12-20T12:00:00.000Z
title: Make ADR-0029 Confirmation the only text of the review trigger
area: docs
severity: minor
files:
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:248-274
  - docs/tooling.md:629-630
  - docs/templates/doc-page.md:18
completed: 2026-12-30
status: completed
---

## Problem

ADR-0029 Confirmation says the review question is "written only here", yet `docs/tooling.md:629-630` and
`docs/templates/doc-page.md:18` restate when to ask it (`AGENTS.md` copies it on purpose). This breaks question 2 of
ADR-0029. ADR-0029 audit T-26.

## Solution

Drop both sentences; the Working Rules of `.claude/CLAUDE.md` already reach every agent.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size S.

## Outcome

Closed in quick task 261230-8si on 2026-12-30.

- The section Reviews of `docs/tooling.md` and `docs/templates/doc-page.md` no longer say when to ask the review
  questions.
- The same sentence stood in two places that this todo misses, `docs/templates/adr.md` and the sixth step of the skill
  that adds a project skill. Both are gone too. All four date from quick task 261214-ssv, when only four reviews asked
  the question. Since 2026-12-19 ADR-0029 has every agent ask it in every kind of work.
- What stays brings the question to an agent or applies it: the Working Rules of `.claude/CLAUDE.md`, `AGENTS.md` for
  Codex (ADR-0055), the briefs of the independent reviews, the upstream work, and the review of the author in ADR-0043.
