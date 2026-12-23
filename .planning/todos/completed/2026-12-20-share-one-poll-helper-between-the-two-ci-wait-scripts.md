---
created: 2026-12-20T12:00:00.000Z
title: Share one poll helper between the two CI wait scripts
area: ci
severity: minor
files:
  - scripts/ci/wait-for-dependency-snapshots.sh:106-120
  - scripts/ci/wait-for-wrapper-validation.sh:111-122
---

## Problem

`scripts/ci/wait-for-dependency-snapshots.sh:106-120` and `scripts/ci/wait-for-wrapper-validation.sh:111-122` hold the
same `annotate` and `http_status`; `cleanup`, `die_input` and the poll skeleton differ only in names. This breaks
question 2 of ADR-0029. ADR-0029 audit T-53.

## Solution

Create `scripts/ci/github-api-poll.sh` with the shared helpers and the poll skeleton; both scripts source it.

Verification: both scripts' shell tests (`env -i`); `mise x -- scripts/lint.sh`; the CI jobs that run them stay green.
Size S.

## Outcome

Done in quick task 261223-cbd (2026-12-23) of batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`.
`scripts/ci/github-api-poll.sh` owns the input checks, the `gh` call with its HTTP-status reduction, the attempt loop,
the temporary directory and the annotation. The two wait scripts keep their endpoint, bound, decision and messages.
Their shell tests kept every base line, gained cases that pin the wait between attempts and the whole message of every
input check, and passed with the same counts (131 and 167) against the base scripts and the moved code. The plan and the
summary are in `.planning/quick/261223-cbd-share-one-poll-helper-between-the-two-ci-wait-scripts-script/`.
