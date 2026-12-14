---
created: 2026-12-14T16:03:19.000Z
title: Make the codebase map follow ADR-0029
area: planning
severity: minor
files:
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONVENTIONS.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The full-read audit of quick task 261214-ssv found that `.planning/codebase/ARCHITECTURE.md:81` and `:170` restate the
type-restriction rule of ADR-0026 and `.planning/codebase/CONVENTIONS.md:379-381` restates the test-fixtures rule of
ADR-0010. These files are sources of the generated sections of `.claude/CLAUDE.md` and `/gsd-map-codebase` rewrites
them, so a hand edit does not last.

## Solution

Decide with the author how the codebase map cites an ADR instead of restating its rule, so that a regenerated map keeps
the citation (for example a mapper instruction, or accepting the map as a generated summary that names its owner).
Review the change with the review question of ADR-0029.
