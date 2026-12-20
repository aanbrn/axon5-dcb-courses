---
created: 2026-12-20T12:00:00.000Z
title: Retitle or split ADR-0033 to the scope it decides
area: docs
severity: minor
files:
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:15
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:153
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:225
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
