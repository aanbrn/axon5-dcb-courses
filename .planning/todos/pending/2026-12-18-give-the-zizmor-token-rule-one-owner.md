---
created: 2026-12-18T15:00:00.000Z
title: Give the zizmor token rule one owner
area: ci
severity: minor
files:
  - docs/tooling.md
  - scripts/lint.sh
  - .github/workflows/ci.yml
  - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
---

## Problem

The rule that only the zizmor step gets a GitHub token, and that `scripts/lint.sh` unsets `GH_TOKEN` and
`GITHUB_TOKEN` for every other step, is stated in three places besides ADR-0036: the "The token" bullet of
`docs/tooling.md` (about line 333), the header comment of `scripts/lint.sh` (lines 37-38) and the comment above the
zizmor step in `.github/workflows/ci.yml` (about line 481). Found by the review of quick task 261217-kf3 (ADR-0001
question 2 of ADR-0029).

## Solution

Check that ADR-0036 states the whole rule (which step gets the token, that the others never see it, and where CI
places it); add what it lacks there. Then reduce the three copies to a pointer to ADR-0036 with at most the words the
reader of that file needs at that point. `ci.yml` is a governed path. Run the full lint, including `actionlint` and
`zizmor`.
