---
created: 2026-12-20T12:00:00.000Z
title: Reduce scripts/doctor.sh to environment checks without internal copies
area: tooling
severity: minor
files:
  - scripts/doctor.sh:3
  - scripts/doctor.sh:8-21
  - scripts/doctor.sh:24-25
  - scripts/doctor.sh:52-54
  - scripts/doctor.sh:132
  - scripts/doctor.sh:263-276
  - scripts/doctor.sh:268
  - scripts/doctor.sh:409-416
  - scripts/doctor.sh:739
  - scripts/doctor.sh:924
  - scripts/doctor.sh:1008-1013
  - scripts/doctor.sh:1079-1097
  - scripts/qodana.sh:61-70
  - scripts/lint.sh:86-88
---

## Problem

`scripts/doctor.sh` checks the developer environment (`:3`), but it also judges repository content: the upstream-record
removal reminder (`:1008-1013`) and the skill tracking check (question 1 of ADR-0029). Inside, it writes the version
comparison four times (`:132`, `:268`, `:739`, `:924`), the image-store fix lines twice (`:263-265`, `:274-276`), and
its list of checks two or three times (`:24-25` against the ten `local_only` calls; `:8-21` against `main` at
`:1079-1097`). Its hasher choice (`:409-416`) equals `scripts/qodana.sh:61-70`, and its usage idiom (`:52-54`) equals
`scripts/lint.sh:86-88` (question 2). ADR-0029 audit T-44.

Since quick task 261223-ksh, `scripts/github-settings.sh` prints its header as its usage text with the same idiom
(author decision of 2026-12-20), so the shared `usage` has three users.

## Solution

Move the upstream reminder to the owner set by "Make checkUpstreamRecords the one owner of the upstream marker rule" and
the skill tracking to "Make .gitignore the one list of tracked project skills". Add one `version_at_least` and one fix
array; derive the header lists from the checks or drop them; share `sha256_of` and `usage` through the helper of "Share
GSD installation facts and the main-checkout root in one helper". Related, not a duplicate: the pending todo "Remove the
shellcheck disable comments from the repository scripts" touches the same file.

Depends on the three todos named above. Verification: `scripts/test-doctor.sh` (`env -i`); `scripts/doctor.sh` on a
workstation; `mise x -- scripts/lint.sh`. Size M.
