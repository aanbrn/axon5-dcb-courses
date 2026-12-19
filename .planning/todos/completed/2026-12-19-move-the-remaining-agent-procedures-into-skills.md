---
created: 2026-12-19T12:00:00.000Z
title: Move the remaining agent procedures into skills
area: docs
severity: minor
files:
  - docs/tooling.md
  - .claude/skills/dynamic-consistency-boundaries/README.md
  - renovate.json5
  - .github/CONTRIBUTING.md
---

## Problem

Batch 261219-gtj moved most agent procedures out of documentation for people (ADR-0048), and its executors found a
few that no item covered: the MCP servers update bullet, the "Adding a project skill" paragraph and the Upstream test
suites section of `docs/tooling.md`; the Update section of the README of the DCB skill; the `prBodyNotes` of the
CodeRabbit and MCP Renovate rules; and the rules that "Requirements for a contribution" of `.github/CONTRIBUTING.md`
restates instead of citing their owners.

## Solution

Sort each passage by kind of text as ADR-0048 does, move the agent procedures into the skill that owns the topic,
leave a plain-words start line for people, cite owners instead of restating them, and update the Bad consequence of
ADR-0048 once nothing remains.

## Outcome

Done in quick batch 261219-p70 on 2026-12-19. Quick task 261219-p71 moved the Renovate pull request notes and the
matching passages of the tooling page into the update-dependencies skill. Quick task 261219-p72 moved the update steps
of the vendored copies there too. Quick task 261219-p73 moved the Upstream test suites into upstream-contribution, the
steps of adding a project skill into reconcile-knowledge and the order of resolving a prose finding into
verify-touched-modules, and made the contributing guide cite its owners. The final sweep found no agent procedure
left, and ADR-0048 records the result.
