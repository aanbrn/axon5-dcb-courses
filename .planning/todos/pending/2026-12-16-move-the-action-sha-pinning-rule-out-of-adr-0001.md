---
created: 2026-12-16T09:30:00.000Z
title: Move the action SHA pinning rule out of ADR-0001
area: docs
severity: minor
files:
  - docs/adr/0001-workflow-permissions-and-required-checks.md
  - docs/adr/0040-workflow-hardening-rules.md
  - docs/tooling.md:1242
  - .planning/quick/261216-k8z-split-the-workflow-hardening-amendment-out-of-adr-0001-todo/261216-k8z-SUMMARY.md
---

## Problem

The ADR-0029 review of quick task 261216-k8z answers question 1 with no for ADR-0001: its first Decision Outcome bullet
still decides that every third-party action is pinned by commit SHA with a version comment. That is a hardening rule,
which changes with supply-chain practice and not with the token permissions or the required contexts. It stayed because
`docs/tooling.md:1242` links ADR-0001 for it and the item could not edit that page.

## Solution

Move the pinning rule into ADR-0040 (workflow hardening) in its current form, leave ADR-0001 a citation, and repoint the
link at `docs/tooling.md:1242` and any other citation of ADR-0001 for pinning in the same change. Apply the review
question of ADR-0029.
