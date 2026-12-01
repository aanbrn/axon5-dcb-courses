---
created: 2026-11-27T10:38:44.884Z
title: Choose frontend state management by weighing all alternatives
area: planning
severity: major
files:
  - .planning/PROJECT.md:45
  - .planning/PROJECT.md:132
  - .planning/research/STACK.md:90
  - .planning/research/STACK.md:94
  - .planning/research/ARCHITECTURE.md:491
---

## Problem

Only React + TypeScript and Feature-Sliced Design (enforced by Steiger) are fixed for the frontend. No state-management
approach is decided: TanStack Query (with Orval-generated hooks, and the SSE snapshot-then-delta stream applied through
`setQueryData`) appears only in research (`STACK.md`, `ARCHITECTURE.md`, `SUMMARY.md`), not in the Key Decisions of
`PROJECT.md`. RTK / RTK Query is not mentioned anywhere. The author asked that the choice be made deliberately, by
weighing all alternatives, before the frontend phase is planned.

## Solution

At discuss-phase of the frontend phase, raise state management as an explicit open decision. Start with a short primer,
then compare at least: RTK + RTK Query, TanStack Query + Orval, Zustand (for client state next to a server-state
library), and plain React state/context. Criteria to weigh: fit with the SSE snapshot-then-delta pattern and
subscription queries, OpenAPI client and MSW mock generation, FSD layering (where server state and client state live),
testability with Vitest and MSW, DevTools, bundle size and ecosystem maturity. Record the outcome in an ADR and in the
Key Decisions of `PROJECT.md`.
