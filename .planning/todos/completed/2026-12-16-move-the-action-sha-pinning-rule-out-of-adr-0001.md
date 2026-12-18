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

## Outcome

2026-12-18, quick task 261217-kf3: the rule on action pins (every third-party action is pinned by full commit SHA with a
version comment) moved to ADR-0040 as its sixth rule, unchanged, with the failure it prevents in the Context, one Good
consequence and a Confirmation built from zizmor runs. ADR-0001 keeps the token permissions, `persist-credentials: false`
and the two required contexts, and cites ADR-0040 as a plain-text ID in a dated update note. The one ordinary citation,
the GitHub Actions updates bullet of `docs/tooling.md`, now links ADR-0040; no other ordinary artifact cited ADR-0001
for the rule. zizmor 1.33.1 checks the rule: an action referenced by a tag or a branch fails in the default persona
(`unpinned-uses`), a version comment that names another version fails in the default persona (`ref-version-mismatch`,
online only), and a missing version comment is reported by the pedantic persona alone, so it stays a review duty. The
review question of ADR-0029 found two things: the codebase-map descriptions in `.planning/codebase/INTEGRATIONS.md` and
`.planning/codebase/CONCERNS.md` state the pins without naming ADR-0040 (files that `/gsd-map-codebase` regenerates),
and the token rule of the zizmor step is still restated in `docs/tooling.md`, `scripts/lint.sh` and
`.github/workflows/ci.yml`.
