---
created: 2026-12-10T10:09:10.000Z
title: Survey agent skills with an architecture track and A/B trials
area: tooling
severity: minor
files:
  - docs/tooling.md
  - .planning/config.json
  - .claude/skills/
---

## Problem

The skills survey of Phase 2 (`docs/tooling.md`, "Survey") has no standing selection criteria beyond the review of each
candidate, and no track for architecture work. GSD agents did not propose the module decomposition that the project
needed, and the author supplied it. The installed skill set is also never re-selected as the phases change.

## Solution

- Selection criteria, to be written into `docs/tooling.md` "Review criteria":
  - Search catalogues, official vendor repositories, GitHub and marketplaces thoroughly.
  - State for each candidate what it adds beyond the model's own knowledge, and default to reject.
  - Prefer one strong skill over overlapping ones, and propose replacing an installed skill when a better one exists.
  - Build a re-selection of the skill set into the planning of every phase.
- A dedicated architecture track: event modelling, CQRS and event sourcing without aggregates, boundaries and module
  dependencies, ADR and trade-off writing, C4, fitness functions, and API and contract design. Filter out
  aggregate-centric DDD advice that contradicts DCB. Map the result to `gsd-planner`, `gsd-phase-researcher`,
  `gsd-plan-checker` and `gsd-code-reviewer`.
- An A/B trial for the failure above: give an agent the state before the module redesign (git history and phase
  artifacts) and check whether it proposes that decomposition. Add a plan review of a past phase and a review of the
  existing modules.
- Run the A/B trials only after the author has seen the shortlist.
- Order: after the learnings extraction, before Phase 4 planning.
