---
created: 2026-12-20T12:00:00.000Z
title: Move the settings-schema pin check out of scripts/qodana.sh
area: ci
severity: minor
files:
  - scripts/qodana.sh:20-23
  - scripts/qodana.sh:42-47
  - scripts/qodana.sh:104
  - scripts/qodana.sh:119-127
  - scripts/qodana.sh:139-170
  - scripts/qodana.sh:172-187
  - scripts/qodana.sh:204-259
  - scripts/qodana.sh:261-283
---

## Problem

The Qodana launcher is the only integrity check of the vendored Claude Code settings schema (`scripts/qodana.sh:20-23`,
`:42-47`, `:139-170`), so the pin is verified only where Qodana runs and by a script whose name states something else;
everything after `:104` is one body with five jobs (`:119-127`, `:172-187`, `:204-259`, `:261-283`). This breaks
question 1 of ADR-0029. ADR-0029 audit T-47.

## Solution

Make the pin check its own lint step or build-logic task beside the other vendored-copy checks; split the rest of the
launcher into named functions.

Depends on "Split ADR-0018 by decision, the settings schema into its own record" (the check cites the new record).
Verification: the new check fails on a planted byte change of the schema copy; `scripts/qodana.sh` (zero problems);
`mise x -- scripts/lint.sh`. Size M.
