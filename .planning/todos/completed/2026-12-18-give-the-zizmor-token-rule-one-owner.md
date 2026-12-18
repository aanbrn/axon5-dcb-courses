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

## Outcome

2026-12-18, quick task 261218-ts7: ADR-0036 already named the zizmor step as the only one with the job token. It lacked
the script's part, which it now states in a new Decision Outcome bullet: the script reads a token only when zizmor is
selected, never prints it, removes `GH_TOKEN` and `GITHUB_TOKEN` from its environment on every run and hands the value to
zizmor alone. Its Confirmation names the token cases of `scripts/test-lint.sh`, and a dated update note records the
change. The bullet The token of `docs/tooling.md` and the header of `scripts/lint.sh` are now pointers to ADR-0036, and
the shell-tests sentence of the tooling page keeps its reason (no test sees a token) without the mechanism. The comment
in `ci.yml` already was a pointer, one sentence that warns a maintainer away from giving the other step the token and
names ADR-0036, so it stays unchanged and no governed workflow changed. The review question of ADR-0029 found one thing
outside this todo: the Local fallbacks entry of the `scripts/lint.sh` header lists the token sources that the Local
fallbacks bullet of the tooling page owns.
