---
created: 2026-12-20T12:00:00.000Z
title: Give the list of mise config locations one owner
area: ci
severity: minor
files:
  - governance/governed-paths.txt:118-134
  - scripts/ci/functional-test-inputs.sh:95-108
completed: 2026-12-29
status: completed
---

## Problem

The locations of mise configuration files are listed in `governance/governed-paths.txt:118-134` and again in
`scripts/ci/functional-test-inputs.sh:95-108`, with no test that ties the two. This breaks question 2 of ADR-0029.
ADR-0029 audit T-43.

## Solution

Keep one list that both read (the governed list, or a small data file under `governance/` that both read); if the script
cannot read it, a test keeps the two equal.

Verification: the shell test of `functional-test-inputs.sh`; `mise x -- scripts/lint.sh`. Size S.

## Outcome

Closed in quick task 261229-qay on 2026-12-29.

- The governed list owns the locations, and `scripts/ci/functional-test-inputs.sh` reads them from it with the shared
  grammar. The script fails and decides nothing when it cannot read the list or turn a mise entry into a pathspec.
- `.mise/` counts through its configuration files and no longer as a whole. No other file lies there but `.mise/locks/`,
  which was no input before.
