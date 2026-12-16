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

## Outcome

2026-12-16, quick task 261216-nej: the section Vocabulary of `config/vale/README.md` now keeps only the format of the
two vocabulary files, one regular expression per line, sorted case-insensitively without the `(?i)` prefix, and cites
ADR-0019 for which terms go into which file, in which form, and which belong in code spans instead. The code-span rule
is among the rules it no longer states. Three more restated rules went the same way: the reasons for vendoring in Why
vendored became one sentence that cites ADR-0019 and keeps the fact that `.vale.ini` sets no `Packages` key, the length
of the release cooldown in Update step 1 became a citation of the cooldown of `renovate.json5` (CICD-04), and the
parenthetical of Update step 5, which had drifted from the severity rule of ADR-0019, became a citation of that rule.
The review question of ADR-0029 found nothing more to fix in the README. The SUMMARY of the task lists every citation of
the README and every restatement of the removed rules with its owner.
