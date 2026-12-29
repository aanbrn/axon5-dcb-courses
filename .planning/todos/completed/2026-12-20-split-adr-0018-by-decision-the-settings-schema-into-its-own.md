---
created: 2026-12-20T12:00:00.000Z
title: Split ADR-0018 by decision, the settings schema into its own record
area: docs
severity: minor
files:
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:138
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:273
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:334
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:406
completed: 2026-12-29
status: completed
---

## Problem

ADR-0018 is titled for the Qodana profile and the Axon Framework plugin, but it also decides that `RejectionCode` is no
value class (`:138`), Gradle version freshness (`:273`), the pinned Claude Code settings schema (`:334`) and a bounded
image pull (`:406`); none is in the title. This breaks questions 1 and 4 of ADR-0029. ADR-0029 audit T-19.

## Solution

The author decided on 2026-12-20: the pinned Claude Code settings schema moves into its own ADR. Split the rest by
reason to change: a decision stays in ADR-0018 only when it changes for the same reason as the Qodana profile; the
`RejectionCode` decision moves next to ADR-0022 and ADR-0038. Update citations (the `qodana.sh` pin check, the
`update-dependencies` schema section, `config/json-schemas/claude-code-settings.properties`). The pending todo "Review
the reference appendices of ADR-0035, ADR-0033 and ADR-0018" is related (appendices, not decisions); do this split first
so that todo reviews the records that remain.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size L.

## Outcome

Closed in quick task 261229-kng on 2026-12-29.

- The pinned Claude Code settings schema is ADR-0051.
- The `RejectionCode` decision is ADR-0052, a record of its own. ADR-0022 decides which command input is valid and
  ADR-0038 which framework annotations the contracts carry, so neither changes for the same reason.
- The bounded image pull is ADR-0053, because it changes with Docker, the registry and the image size.
- Gradle version freshness stays in ADR-0018, because its outcome is a deviation of the Qodana profile.
- No decision changed. A comparison with the old text found every passage in the four records, except the 16 that the
  summary of the quick task lists with their new wording.
