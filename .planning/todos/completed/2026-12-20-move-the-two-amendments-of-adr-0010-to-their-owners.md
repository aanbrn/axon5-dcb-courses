---
created: 2026-12-20T12:00:00.000Z
title: Move the two amendments of ADR-0010 to their owners
area: docs
severity: minor
files:
  - docs/adr/0010-test-levels-as-jvm-test-suites.md:59-60
  - docs/adr/0010-test-levels-as-jvm-test-suites.md:93
  - docs/adr/0010-test-levels-as-jvm-test-suites.md:110
  - .github/workflows/ci.yml:102-104
  - .claude/CLAUDE.md:484-485
completed: 2026-12-30
status: completed
---

## Problem

ADR-0010 decides the test levels, but two amendments decide things for other reasons: the CI cache `--rerun` (`:93`) and
the content rule of test fixtures (`:110`). It also copies the CI build command (`:59-60`), which
`.github/workflows/ci.yml:102-104` owns. This breaks questions 1 and 2 of ADR-0029. ADR-0029 audit T-17.

## Solution

Move the test-fixtures content rule into its own ADR and update its citations (`.claude/CLAUDE.md:484-485` Build Rules,
the KDoc of `TestFixturesCheck`); move the `--rerun` amendment into ADR-0033; describe the CI jobs by what they exclude
and cite `ci.yml` instead of copying the command.

Verification: `./gradlew checkAdrs checkTestFixtures`; `mise x -- scripts/lint.sh`; regenerated CLAUDE.md if a cited
source changed. Size M.

## Outcome

Closed in quick task 261230-ctg on 2026-12-30.

- The content rule of test fixtures is ADR-0058, and the failure message of `checkTestFixtures` names it.
- The re-run of the command service's integration suite in CI is ADR-0059 and not a part of ADR-0033, which this todo
  proposed. ADR-0033 decides the TestKit suite of `build-logic` alone, and this rule concerns another suite for another
  reason.
- ADR-0010 describes the three CI jobs by what they run and leave out, and `ci.yml` holds the commands.
- Eleven mentions of ADR-0010 in `ci.yml`, a script, the build script of `build-logic`, its test settings and the map
  meant decisions that ADR-0033 holds since 2026-12-16. They cite ADR-0033 now.
- No decision changed.
