---
created: 2026-12-14T16:03:19.000Z
title: Make config/vale/README.md follow ADR-0029
area: docs
severity: minor
files:
  - config/vale/README.md
  - docs/adr/0019-prose-linting-and-spell-checking.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The full-read audit of quick task 261214-ssv found that `config/vale/README.md:81` restates the vocabulary rule of
ADR-0019:81-89, including that commands and paths belong in code spans.

## Solution

After ADR-0029 merges, in its own change: cite ADR-0019 for the rule and keep only how to apply it to the vendored
styles. Review the change with the review question of ADR-0029.
