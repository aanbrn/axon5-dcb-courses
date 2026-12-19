---
created: 2026-12-19T03:45:00.000Z
title: Record the documentation boundary between people and agents
area: docs
severity: major
files:
  - .planning/notes/documentation-boundary-between-people-and-agents.md
  - .github/CONTRIBUTING.md
---

## Problem

The author decided on 2026-12-19 that contributors work through Claude Code and that agent procedures live in skills
while documentation for people holds the overview, reference, human-only how-tos and how to start each agent process
(the note `.planning/notes/documentation-boundary-between-people-and-agents.md`). No ADR owns this boundary yet, so the moves of the procedures have no owner to cite.

## Solution

A new ADR that owns the boundary (points 1 to 4 and 6 of the note) and the edit of `.github/CONTRIBUTING.md`: issues
and discussions are open to everyone, changes are prepared through Claude Code, a hand-made pull request is taken as a
proposal the maintainer's agent completes. This comes first; the moves cite this ADR.
