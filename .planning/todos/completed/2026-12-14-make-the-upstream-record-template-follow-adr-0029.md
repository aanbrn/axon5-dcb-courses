---
created: 2026-12-14T15:40:54.706Z
title: Make the upstream-record template follow ADR-0029
area: docs
severity: minor
files:
  - docs/templates/upstream-record.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The audit of quick task 261214-ssv read `docs/templates/upstream-record.md` in full (137 lines). The front matter rules
and the status lifecycle (lines 16-40) describe what `checkUpstreamRecords` enforces, which is the template's own shape
and no copy. The publication paragraphs restate rules that ADR-0013 owns, which breaks rule 2 of ADR-0029 (one owner,
no copy):

- Lines 42-56 restate the publication gate (UPS-03), the search-first rule, the independent fresh-agent review with the
  Codex second opinion, the AI-assistance footer and the local CodeRabbit review (ADR-0013 amendments of 2026-12-06 and
  2026-12-10).
- Lines 57-67 restate the contract section rule and the answering of maintainers (ADR-0013 amendments of 2026-12-08 and
  2026-12-11).
- Lines 110-133 describe the Contract and Local CodeRabbit review sections with their rules, including the CLI version
  check against `mise.upstream.toml`. The sections are the template's shape, but the rules inside them are ADR-0013's.

## Solution

After ADR-0029 merges, in its own change: keep the sections and the one-line purpose of each, move every rule about
when and why a section is required to its owner (ADR-0013, or its successor after the todo for ADR-0013), and point to
it. Review the change with the review question of ADR-0029.

## Outcome

2026-12-16, quick task 261216-neh: `docs/templates/upstream-record.md` keeps its shape (the front matter, the status
lifecycle and the markers paragraphs, the sections with the Contract bullets and the Local CodeRabbit entry fields) and
the rules it owns alone: the privacy rule, the release-tag permalink rule of Root cause, "say so plainly" in Prior
reports and the definition of core. The restated publication rules now point to ADR-0030: one three-line Publication
paragraph covers search, reviews, approval, publication and the answers to maintainers, and the sections Root cause,
Contract and Local CodeRabbit review cite ADR-0030 for when they are required and who confirms them. The advisory in the
Product key paragraph cites ADR-0031. The privacy rule is written once, in the Publication paragraph, and covers the
issue draft too. The review question of ADR-0029 gave one finding that this item cannot fix inside the two templates:
the tooling page restates the Local CodeRabbit entry fields (sibling item 261216-nee). It also gave one open reading:
the status lifecycle and markers paragraphs say what the Lifecycle and Markers bullets of ADR-0013 say. Both are in the
SUMMARY of the task with a one-line proposal.
