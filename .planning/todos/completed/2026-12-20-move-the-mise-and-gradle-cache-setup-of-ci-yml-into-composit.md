---
created: 2026-12-20T12:00:00.000Z
title: Move the mise and Gradle cache setup of ci.yml into composite actions
area: ci
severity: minor
files:
  - .github/workflows/ci.yml:61-66
  - .github/workflows/ci.yml:75-80
  - .github/workflows/ci.yml:144-149
  - .github/workflows/ci.yml:239-245
  - .github/workflows/ci.yml:254-260
  - .github/workflows/ci.yml:395-400
  - .github/workflows/ci.yml:446-451
  - .github/workflows/ci.yml:518-523
  - .github/workflows/ci.yml:530-535
  - .github/workflows/ci.yml:580-585
completed: 2026-12-30
status: completed
---

## Problem

`.github/workflows/ci.yml` repeats the mise setup with the same `sed` of `min_version` five times (`:61-66`, `:239-245`,
`:446-451`, `:518-523`, `:580-585`) and the setup-gradle block with its cache policy comment five times (`:75-80`,
`:144-149`, `:254-260`, `:395-400`, `:530-535`). This breaks question 2 of ADR-0029. ADR-0029 audit T-54. Since quick
task 261226-q85 the `upstream-records` job holds a sixth setup-gradle block, always read-only and without the cache
encryption key.

## Solution

Add `setup-mise` and `setup-gradle-ci` composite actions next to `.github/actions/maven-central-mirror`, each with the
reason of its policy once; the jobs use them.

Verification: `mise x -- scripts/lint.sh` (actionlint, zizmor, pinned actions); a CI run on the branch with every job
green. Governed paths: the label. Size M.

## Outcome

Closed in quick task 261230-oqs on 2026-12-30.

- `.github/actions/setup-mise` and `.github/actions/setup-gradle-ci` hold the two setups, each with the reason of its
  policy once. A job names only what differs: its tools, the cache encryption key and, in `upstream-records`, the
  read-only cache.
- The variable `MISE_DISABLE_TOOLS` moved along. Five jobs set it with the same reason, which the list above misses.
- Three scripts read the old places and changed with them: `functional-test-inputs.sh` counts every local action as an
  input of the TestKit suite, `changed-dependencies.sh` reads the pins of the local actions too, and `test-lint.sh`
  looks for the new step.
- What a job installs, restores and saves did not change.
