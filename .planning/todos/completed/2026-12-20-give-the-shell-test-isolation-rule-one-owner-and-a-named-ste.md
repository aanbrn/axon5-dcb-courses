---
created: 2026-12-20T12:00:00.000Z
title: Give the shell-test isolation rule one owner and a named step
area: ci
severity: minor
files:
  - .claude/CLAUDE.md:489-492
  - docs/tooling.md:368-394
  - scripts/lint.sh:1087-1131
  - scripts/lint.sh:1097-1101
  - scripts/lint.sh:1117-1128
---

## Problem

The rule that a shell test starts every script with `env -i` and an explicit allowlist is owned by the Build Rules of
`.claude/CLAUDE.md:489-492`; `docs/tooling.md:368-394` says CLAUDE.md owns it and then states a longer version (question
2 of ADR-0029). The lint step that enforces it, `shell-tests` (`scripts/lint.sh:1087-1131`, isolation part `:1097-1101`,
`:1117-1128`), is named only for running the tests (question 4). ADR-0029 audit T-27.

## Solution

Move the allowlist detail into the Build Rule or the step's header, and let the page keep one line; name the step for
both jobs, or split a `shell-test-isolation` step from `shell-tests`.

Depends on "Reduce scripts/lint.sh to a launcher of separate check scripts" (the step moves). Verification:
`scripts/test-lint.sh`; `mise x -- scripts/lint.sh`; a planted shell test without `env -i` still fails the step. Size S.

## Outcome

Done in quick task 261222-x36 (2026-12-23) on the branch `worktree-agent-a877fe8bc270223f4`. The step is named
`shell-tests-and-isolation`, for both of its jobs, and was not split. The Build Rules of `.claude/CLAUDE.md` hold the
whole isolation rule, the header of `scripts/lint/shell-tests-and-isolation.sh` says how the step enforces it and how to
run one test alone, the failure message cites the Build Rules, and the tooling page keeps one line. A shell test that
starts a repository script without `env -i` still fails the step. The plan and the summary are in
`.planning/quick/261222-x36-work-plan-unit-d3-the-lint-steps-own-the/`.
