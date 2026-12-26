---
created: 2026-12-20T12:00:00.000Z
title: Reduce scripts/doctor.sh to environment checks without internal copies
area: tooling
severity: minor
files:
  - scripts/doctor.sh:8-25
  - scripts/doctor.sh:63-65
  - scripts/doctor.sh:143
  - scripts/doctor.sh:271-287
  - scripts/doctor.sh:422-430
  - scripts/doctor.sh:752
  - scripts/doctor.sh:937
  - scripts/doctor.sh:988-1009
  - scripts/lint.sh:58-60
  - scripts/github-settings.sh:58-61
  - scripts/qodana.sh:60-70
---

## Problem

`scripts/doctor.sh` holds copies of its own rules (question 2 of ADR-0029, audit T-44). It writes the version comparison
four times (`:143`, `:279`, `:752`, `:937`), the image-store fix lines twice (`:274-276`, `:285-287`), and its list of
checks two or three times (`:23-25` against the ten `local_only` calls; `:8-21` against `main` at `:988-1009`). Its
hasher choice (`:422-430`) equals `scripts/qodana.sh:60-70`, and its usage idiom (`:63-65`) equals
`scripts/lint.sh:58-60`.

The other half of the audit finding is gone: the script judged repository content, the skill tracking until quick task
261221-ccr and the upstream markers until quick task 261226-q85. It checks only the developer environment now.

Since quick task 261223-ksh, `scripts/github-settings.sh` prints its header as its usage text with the same idiom
(author decision of 2026-12-20), so the shared `usage` has three users.

## Solution

Add one `version_at_least` and one fix array; derive the header lists from the checks or drop them; share `sha256_of` and
`usage` through a helper under `scripts/lib`. Related, not a duplicate: the pending todo "Remove the shellcheck disable
comments from the repository scripts" touches the same file.

Verification: `scripts/test-doctor.sh` (`env -i`); `scripts/doctor.sh` on a workstation; `mise x -- scripts/lint.sh`.
Size M.
