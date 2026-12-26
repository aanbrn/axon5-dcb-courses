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
completed: 2026-12-26
status: completed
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

## Outcome

Closed in quick task 261226-v8e on 2026-12-26.

- The version comparison is `version_at_least` in `scripts/doctor.sh`, which the mise, image-store, claude-code and git
  checks call. The three image-store fix lines are one array in `check_image_store`.
- `scripts/lib/sha256.sh` is the one choice between `sha256sum` and `shasum`, for the doctor and the Qodana launcher.
  Each script keeps its own message for a machine without both.
- `scripts/lib/usage.sed` prints the header of a script as its usage text, for `doctor.sh`, `lint.sh` and
  `github-settings.sh`.
- `main` is the only list of checks. The header dropped both of its lists, so the help text of the doctor no longer
  names single checks. A run prints every name, those that `--ci` skips included.
- No check had to leave the doctor. The checks that can fail on a committed file (`gsd`, `mcp`, `claude-plugins`) each
  ask about this machine and have no answer for such an input.
- `scripts/test-doctor.sh` pins the tool list of several releases, the doctor with one hasher and with none, MCP servers
  of unusual forms and all three image-store fix lines. `scripts/test-qodana.sh` pins the launcher with only `shasum`
  and with no hasher. The new cases passed on the unchanged scripts first.
