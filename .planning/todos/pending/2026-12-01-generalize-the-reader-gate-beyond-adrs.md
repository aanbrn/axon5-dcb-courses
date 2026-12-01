---
created: 2026-12-01T03:42:08.224Z
title: Generalize the reader gate beyond ADRs
area: tooling
severity: minor
files:
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - docs/templates/adr.md
  - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md
---

## Problem

`scripts/adr/reader-test.sh` (plans 03-30 to 03-32, UAT gap G-03-116) is the only tool that tests whether an
explanation reaches its reader: three fresh reader agents retell a text, three judge agents check the retellings
against a points checklist, and a majority rule decides. It is wired to one shape: it takes an ADR number, extracts the
`### Coming from aggregates` subsection and reads a `points-NNNN` block from a plan file, with the reader definition
fixed to a developer who knows Axon Framework 4 aggregates.

The Phase 13 documentation site (DOC-07/DOC-08, seed SEED-261201-dw3) and an audit of the existing explanatory texts
(README, `docs/event-model/` slice pages) need the same gate for any Markdown section, a per-document-type reader and
a points checklist that does not live in a plan file.

## Solution

Generalize the reader test into a document-agnostic script (for example under `scripts/docs/`): inputs are a Markdown
file plus a section heading, a reader-definition file and a points file. Keep the isolation (`--tools ""`,
`--safe-mode`, `--no-session-persistence`, a temporary working directory), the schema-checked answers and the AD-5
majority rule, and keep `scripts/adr/reader-test.sh` as a thin wrapper or migrate its callers (template, ROADMAP DOC-03
row) in the same change. Carry the shell tests over and extend them to the new inputs. Address the open review
findings on the current script at the same time if they are still deferred. Do this before Phase 13 planning.
