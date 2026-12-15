---
created: 2026-12-14T13:20:20.411Z
title: Route the learnings of phases 1-3 to their owners
area: planning
severity: major
files:
  - .planning/phases/01-repository-build-ci-foundation/01-LEARNINGS.md
  - .planning/phases/02-runtime-infrastructure-dcb-spikes/02-LEARNINGS.md
  - .planning/phases/03-command-walking-skeleton/03-LEARNINGS.md
  - .planning/RETROSPECTIVE.md
---

## Problem

The interim retrospective of phases 1-3 (2026-12-14) kept 155 learnings that would change a future plan and that no
owner records yet. Most of them are durable rules, and a rule that lives only in a phase `LEARNINGS.md` is read by the
planner for three phases and then lost; a copy beside its owner drifts. Each such item carries a `**Route to:**` line
naming the owner it belongs in.

## Solution

- Move every item with a `**Route to:**` line to its owner: `.planning/codebase/` (TESTING, CONVENTIONS, CONCERNS,
  STACK, STRUCTURE), `docs/tooling.md`, `docs/templates/`, the ADRs, the skills `orchestrate-gsd`,
  `upstream-contribution`, `verify-touched-modules` and `spike-findings-axon5-dcb-courses`, and the Working Rules of
  `.claude/CLAUDE.md`. `renovate.json5` and `governance/governed-paths.txt` are governed paths; `.planning/ROADMAP.md`
  changes only through a GSD command. Then remove the item from its `LEARNINGS.md`, so no rule has two copies.
- Merge items that say the same thing into one entry at the owner, for example tool path resolution, shell error
  handling, acceptance greps, mutation proofs, concurrency proofs, UAT and re-verification, and RED evidence.
- Apply the author decisions recorded on the items as `**Author decision (2026-12-14):**`:
  - going past a GSD guard is a deviation: stop and ask; the Mode lines of non-story phases are fixed through
    `/gsd-phase`;
  - after the author approves a change to GitHub or a third-party service, the agent applies it itself and the author
    types only secret values;
  - an external wait (forum moderation, a maintainer) is the one stated exception to "No half measures", allowed only as
    a todo with the condition that brings it back;
  - line 90 of the spike-findings reference `kotlin-ids-tags-serialization.md`, which recommends `!!`, is corrected;
  - only fixes without a suppression are routed, and the existing `shellcheck disable` comments are removed in a
    separate task;
  - the known flaky tests and the untested NFKC name-length edge get tracked fixes, not only CONCERNS lines.
- Items without a `**Route to:**` line stay in `LEARNINGS.md`.
- Do it after the ADR on low coupling and high cohesion, which defines what an owner is.

## Outcome

2026-12-15: quick batch 261215-i6h routed 120 learnings to the codebase map, `docs/tooling.md`, the templates, ADR-0001,
ADR-0011 and ADR-0020, the skills and the hand-written rules of `.claude/CLAUDE.md`; the routing tables of its four
SUMMARY files list each one. With the approval of the author the four governed-path items went to
`governance/governed-paths.txt`, `renovate.json5` and `scripts/governance/test-check-pr.sh`, and the phase ADR rule to
the DOC-03 row of `.planning/ROADMAP.md`. The MVP mode item stays in 02-LEARNINGS.md for the todo
`2026-12-15-decide-the-mode-line-of-phases-4-13-before-planning-phase-4.md`. Three new todos cover the flaky TestKit
classes, the NFKC name length and the shellcheck directives.
