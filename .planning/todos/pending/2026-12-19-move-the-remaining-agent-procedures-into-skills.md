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
