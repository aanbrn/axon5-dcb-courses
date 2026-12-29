---
created: 2026-12-10T10:09:20.000Z
title: Plan Phase 4 and review its plans with Codex
area: planning
severity: minor
files:
  - .planning/ROADMAP.md
  - docs/adr/0055-codex-as-the-default-cross-ai-reviewer.md
  - .planning/config.json
---

## Problem

Phase 4 is the next phase to plan. Its plans should pass the cross-AI review before execution, with Codex as the default
reviewer (ADR-0055).

## Solution

- Before `/gsd-plan-phase 4`, the author decides `context_window` in `.planning/config.json`. `plan-phase.md` loads the
  CONTEXT, SUMMARY and LEARNINGS files of the three most recent earlier phases only when the value is at least 500000,
  and the key is unset (the default is 200000). The agent proposes a value with its trade-off at that point. The
  planner then sees or skips the earlier phases' files by that choice.
- Run `/gsd-plan-phase 4`.
- Run `/gsd-review --phase 4`.
- Run `/gsd-plan-phase 4 --reviews` to fold the review concerns into the plans.
- Do this after the two todos above (the learnings extraction and the agent skills survey).
