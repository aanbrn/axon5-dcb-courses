---
created: 2026-12-20T12:00:00.000Z
title: Share GSD installation facts and the main-checkout root in one helper
area: tooling
severity: minor
files:
  - scripts/lint.sh:65-66
  - scripts/lint.sh:467
  - scripts/lint.sh:475-476
  - scripts/lint.sh:484
  - scripts/doctor.sh:394
  - scripts/doctor.sh:399
  - scripts/doctor.sh:530
  - scripts/doctor.sh:548
  - scripts/doctor.sh:554-556
  - scripts/doctor.sh:822-824
  - scripts/governance/ask-governed-edit.sh:185-189
---

## Problem

The GSD pin path and pattern, the package name, the tools path and the install command, and the lookup of the main
checkout's root, are written in `scripts/lint.sh` (`:65-66`, `:467`, `:475-476`, `:484`), in `scripts/doctor.sh`
(`:394`, `:399`, `:530`, `:548`, `:554-556`, `:822-824`) and in `scripts/governance/ask-governed-edit.sh:185-189`. This
breaks question 2 of ADR-0029. ADR-0029 audit T-46.

## Solution

Create `scripts/lib/gsd.sh` with those facts and a `main_checkout_root` helper; lint and doctor source it; the hook
keeps its copy only if it cannot source more, and then a test keeps it equal.

Verification: `scripts/test-lint.sh`, `scripts/test-doctor.sh`, the hook test; `mise x -- scripts/lint.sh`. Size S.
