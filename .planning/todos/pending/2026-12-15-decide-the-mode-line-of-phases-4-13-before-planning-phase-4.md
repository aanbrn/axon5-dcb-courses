---
created: 2026-12-15T07:21:36.735Z
title: Decide the Mode line of phases 4-13 before planning phase 4
area: planning
severity: major
files:
  - .planning/ROADMAP.md
  - .planning/phases/02-runtime-infrastructure-dcb-spikes/02-LEARNINGS.md
---

## Problem

Every phase in `.planning/ROADMAP.md` carries `**Mode:** mvp`, but no phase goal is written as a user story ("As a ...,
I want ..., so that ..."). The MVP guard of GSD refuses such a goal, so `/gsd-plan-phase 4` would stop on it. The
verifier of phase 2 let the goal pass only because the goal and its success criteria state observable outcomes. The
02-LEARNINGS.md item "The MVP mode guard does not fit a non-story phase goal" records the case, and the author decided on
2026-12-14 that the Mode lines are fixed through `/gsd-phase` and that a guard that does not fit means stop and ask.

## Solution

For each of phases 4-13, decide with the author between rewriting the goal as a user story and keeping `mvp`, and
dropping `mvp` for a phase that is not a user story (infrastructure, documentation, observability). Apply the changes
through `/gsd-phase` before `/gsd-plan-phase 4`, then remove the item from 02-LEARNINGS.md.
