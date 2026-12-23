---
created: 2026-12-23T10:09:19.251Z
title: Give the pull request title rule one owner and a check
area: tooling
severity: minor
files:
  - .claude/skills/ship-pull-request/SKILL.md
  - .github/pull_request_template.md
  - .github/workflows/governance.yml
  - scripts/governance/check-pr.sh
---

## Problem

Pull requests of this repository merge by squash, so the title of each pull request becomes the subject of its commit on
`main`. Until 2026-12-22 every title used the Conventional Commits form `type(scope): description`, as Renovate still
does (`chore(deps): ...`). From #271 (2026-12-22) to #279 (2026-12-23) seven pull requests of quick tasks were titled
without a type, for example "Split the build-logic packages by concern (quick task 261223-axb)" instead of
"refactor(build-logic): ...", and their commits on `main` lost the type.

No artifact states the rule: not the `ship-pull-request` skill, not the pull request template and not an ADR. No check
enforces it either, so the drift went unnoticed for seven merges. The history of `main` is not rewritten, so the seven
subjects stay.

## Solution

End state:

- One owner states the title form `type(scope): description (quick task <id>)` and the allowed types. The owner is an ADR
  or the pull request section of an existing one, chosen by ADR-0048 and ADR-0029.
- `ship-pull-request` cites that owner and does not restate it.
- A tested check in the governance or lint path fails a pull request whose title lacks a Conventional Commits type.
  Renovate titles are among its passing cases.

Proof:

- Shell test cases (`env -i`, Build Rules) cover a good title, a bad title and a Renovate title.
- The check runs on a real pull request: the one that adds it.

Work plan: a unit of stage D in `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`, runnable now with no
dependency.
