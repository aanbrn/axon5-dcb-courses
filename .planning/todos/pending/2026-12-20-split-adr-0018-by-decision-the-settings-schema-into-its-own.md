---
created: 2026-12-20T12:00:00.000Z
title: Split ADR-0018 by decision, the settings schema into its own record
area: docs
severity: minor
files:
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:138
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:272
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:333
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:405
---

## Problem

ADR-0018 is titled for the Qodana profile and the Axon Framework plugin, but it also decides that `RejectionCode` is no
value class (`:138`), Gradle version freshness (`:272`), the pinned Claude Code settings schema (`:333`) and a bounded
image pull (`:405`); none is in the title. This breaks questions 1 and 4 of ADR-0029. ADR-0029 audit T-19.

## Solution

The author decided on 2026-12-20: the pinned Claude Code settings schema moves into its own ADR. Split the rest by
reason to change: a decision stays in ADR-0018 only when it changes for the same reason as the Qodana profile; the
`RejectionCode` decision moves next to ADR-0022 and ADR-0038. Update citations (the `qodana.sh` pin check, the
`update-dependencies` schema section, `config/json-schemas/claude-code-settings.properties`). The pending todo "Review
the reference appendices of ADR-0035, ADR-0033 and ADR-0018" is related (appendices, not decisions); do this split first
so that todo reviews the records that remain.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size L.
