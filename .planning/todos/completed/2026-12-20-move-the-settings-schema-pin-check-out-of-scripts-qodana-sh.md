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
completed: 2026-12-29
status: completed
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

## Outcome

Closed in quick task 261229-sju on 2026-12-29.

- The check is `scripts/lint/settings-schema.sh`, the `settings-schema` step of `scripts/lint.sh`. The Lint job runs it,
  and so does a local lint run without Qodana. `scripts/lint/test-settings-schema.sh` plants each damage.
- `scripts/qodana.sh` runs the same check on the directory it analyses, so it still refuses the same damage before
  Docker starts, as ADR-0051 promises.
- The rest of the launcher is divided into functions with one job each, which `main` calls in the old order. The old
  test covered only the refusals of the schema, the linter and the image pull, so `scripts/test-qodana.sh` now has a
  case for each other refusal that a run can reach.
