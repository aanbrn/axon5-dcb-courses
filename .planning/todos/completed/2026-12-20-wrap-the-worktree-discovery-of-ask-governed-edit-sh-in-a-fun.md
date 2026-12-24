---
created: 2026-12-20T12:00:00.000Z
title: Wrap the worktree discovery of ask-governed-edit.sh in a function
area: ci
severity: minor
files:
  - scripts/governance/ask-governed-edit.sh:172-282
  - scripts/governance/ask-governed-edit.sh:185-240
---

## Problem

`scripts/governance/ask-governed-edit.sh` runs its worktree discovery as top-level code (`:172-282`, discovery
`:185-240`) whose globals are shared through dynamic scope, so the discovery has no name that states it and no boundary
(question 1 of ADR-0029). ADR-0029 audit T-51.

## Solution

Wrap the discovery in a function `discover_agent_roots` that returns its result explicitly.

Verification: the hook's shell test (`env -i`); `mise x -- scripts/lint.sh`. Governed path: the label. Size S.

## Outcome

Done in quick task 261224-uyu (2026-12-24) on the branch `gsd/phase-4-d6-governed-hooks`.

- `ask-governed-edit.sh` runs its discovery in `discover_agent_roots`, called once at top level. It adds every listed
  worktree to `ROOTS` and sets `AGENT_ROOTS`, keeps its working state local and ends a record in one place.
- `agent_worktree_name` replaced `agent_worktree_record`: it takes the path and the branch and gives the name through
  its exit status and a variable the caller names, as `hook-paths.sh` does. The record-finishing helper and the global
  list of names are gone. The conditions of an agent worktree are unchanged.
- `test-ask-governed-edit.sh`, unchanged, passes 64.
