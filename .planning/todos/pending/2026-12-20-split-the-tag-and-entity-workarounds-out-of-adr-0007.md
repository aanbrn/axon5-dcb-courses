---
created: 2026-12-20T12:00:00.000Z
title: Split the tag and entity workarounds out of ADR-0007
area: docs
severity: minor
files:
  - docs/adr/0007-kotlin-ids-tags-and-serialization.md:145-146
---

## Problem

ADR-0007 holds three decisions with separate revisit triggers: the ID codec library, the workarounds of UP-0004 and
UP-0005 (tag resolution of value classes, entity IDs), and Jackson serialization (`:145-146`). The workarounds change
when Axon Framework fixes them, the others do not. This breaks question 1 of ADR-0029. ADR-0029 audit T-16.

## Solution

Move the workaround decision into its own ADR tied to the UP-0004 and UP-0005 records; ADR-0007 keeps the codec and
serialization decisions. Update the citations of the moved part (the `// UPSTREAM:` comments cite UP records, not the
ADR, so they stay).

Verification: `./gradlew checkAdrs checkUpstreamRecords`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size
M.
