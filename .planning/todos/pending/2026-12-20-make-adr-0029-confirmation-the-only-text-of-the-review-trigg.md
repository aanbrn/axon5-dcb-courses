---
created: 2026-12-20T12:00:00.000Z
title: Make ADR-0029 Confirmation the only text of the review trigger
area: docs
severity: minor
files:
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:248-274
  - docs/tooling.md:629-630
  - docs/templates/doc-page.md:18
---

## Problem

ADR-0029 Confirmation says the review question is "written only here", yet `docs/tooling.md:629-630` and
`docs/templates/doc-page.md:18` restate when to ask it (`AGENTS.md` copies it on purpose). This breaks question 2 of
ADR-0029. ADR-0029 audit T-26.

## Solution

Drop both sentences; the Working Rules of `.claude/CLAUDE.md` already reach every agent.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size S.
