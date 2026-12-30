---
created: 2026-12-20T12:00:00.000Z
title: Retitle or split ADR-0033 to the scope it decides
area: docs
severity: minor
files:
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:15
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:153
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:225
completed: 2026-12-30
status: completed
---

## Problem

ADR-0033 claims CI-runtime scope in its title and at `:15`, but it decides the fixture loading and the lanes of the
build-logic TestKit suite for every run, local `check` included (`:153`, `:225`). The title does not state what the
record decides (questions 1 and 4 of ADR-0029). ADR-0029 audit T-20.

## Solution

Retitle the record to "execution of the build-logic TestKit suite" and fix `:15`; split the fixture loading into its own
record only if it then still has a reason to change of its own. Rename the file with the title. The pending todo "Review
the reference appendices of ADR-0035, ADR-0033 and ADR-0018" is related; "Move the two amendments of ADR-0010 to their
owners" adds the `--rerun` amendment here.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size M.

## Outcome

Closed in quick task 261230-ctg on 2026-12-30.

- ADR-0033 is "Execution of the build-logic TestKit suite, locally and on CI", and its first section says which parts
  hold for every run and which on CI only. The file is `0033-execution-of-the-build-logic-testkit-suite.md`. Records of
  finished work keep the old name.
- The fixture loading stays in ADR-0033. It was decided so that the fixtures can run at the same time, and the lanes
  rest on it, so it has no reason to change of its own.
- The `--rerun` amendment of ADR-0010 did not move here. It is ADR-0059.
- No decision changed.
