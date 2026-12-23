---
created: 2026-12-20T12:00:00.000Z
title: Give the latin-script lint step one owner for its allowlist rules
area: ci
severity: minor
files:
  - governance/latin-script-allowlist.txt:1
  - governance/latin-script-allowlist.txt:13-15
  - governance/latin-script-allowlist.txt:18-19
  - docs/tooling.md:346-362
  - scripts/lint.sh:222-360
  - scripts/lint.sh:325
---

## Problem

The latin-script step (`scripts/lint.sh:222-360`) owns how its allowlist is applied and in which order a finding is
fixed; the data file should own only its entry format. Instead the step behaviour is restated in
`governance/latin-script-allowlist.txt:13-15`, the fix order in `:18-19` and again in `docs/tooling.md:346-362` (with
the reasons of the step's scope), the step prints its own hint at `scripts/lint.sh:325`, and the allowlist points to the
page at `:1`. This breaks questions 2 and 3 of ADR-0029. ADR-0029 audit T-37.

## Solution

Write the fix order once, in the step's header or hint; record the reasons of the latin-script scope in an ADR (an
amendment of ADR-0019 or ADR-0036); the data file keeps its entry format and drops the pointer and the restated
behaviour; the page keeps at most one line.

Depends on "Reduce scripts/lint.sh to a launcher of separate check scripts" (the step becomes its own script).
Verification: `scripts/test-lint.sh` (latin-script cases); `mise x -- scripts/lint.sh`; `./gradlew checkAdrs`. Size S.

## Outcome

Done in quick task 261222-x36 (2026-12-23) on the branch `worktree-agent-a877fe8bc270223f4`. The header of
`scripts/lint/latin-script.sh` says how the `latin-script` step applies the allowlist, the header of
`governance/latin-script-allowlist.txt` keeps only the entry format, the step's hint is the one statement of the order of
the fixes, ADR-0019 records the gate and the reasons of its scope in an amendment, and the tooling page keeps one line.
The four entries of the allowlist are unchanged. The plan and the summary are in
`.planning/quick/261222-x36-work-plan-unit-d3-the-lint-steps-own-the/`.
