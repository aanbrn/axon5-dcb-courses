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
completed: 2026-12-25
status: completed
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

## Outcome

Done in quick task 261225-9th (2026-12-25) on the branch `gsd/phase-4-d7-pr-title-rule`, work plan unit D7.

- The owner is ADR-0049, a new record, because no existing ADR owns pull request conventions. It states the title form,
  the nine types, the reference suffix of the agent's titles and why `style` and `revert` are left out.
- The check is `scripts/governance/check-pr-title.sh` with `scripts/governance/test-check-pr-title.sh`, run by the step
  `Check the pull request title` of `.github/workflows/governance.yml`. It checks the type, scope, `!` and description,
  not the suffix. The Renovate forms pass and the title that `/gsd-ship` gives a phase pull request fails.
- The places that cite ADR-0049: step 5 of `.github/CONTRIBUTING.md`, step 2 of the ship-pull-request skill, the new
  bullet of the merge-pull-request skill on retitling (the `/gsd-ship` title included), the header of the check script,
  the header comment of the workflow and the comment in `renovate.json5`, which now gives the real Renovate title types.
- The seven subjects without a type stay on `main`, whose history is not rewritten.

The plan and the summary are in `.planning/quick/261225-9th-pr-title-rule-one-owner-and-a-check/`.
