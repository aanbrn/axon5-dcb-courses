---
created: 2026-12-18T15:00:00.000Z
title: Cite ADR-0036 for what lint.sh runs in the contributing guide
area: docs
severity: minor
files:
  - .github/CONTRIBUTING.md
  - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
---

## Problem

`.github/CONTRIBUTING.md` (about line 108) says what `scripts/lint.sh` runs ("every check of the CI lint job over the
whole repository"). ADR-0036 owns that rule, so the guide keeps a copy (ADR-0029). Found by the review of quick task
261217-kf0. The contributing guide is a governed path (`governance/governed-paths.txt`), so its edit asks the author
and the pull request needs the `governance-approved` label from the author.

## Solution

Keep the instruction to run `mise x -- scripts/lint.sh` before a push, and replace the description of what it runs
with a citation of ADR-0036 next to the existing link to the Lint section of `docs/tooling.md`. Edit with the file
tools, not with a shell write. Run the full lint.

## Outcome

Done on 2026-12-18 (quick task 261218-ts6).

- The bullet on the git hooks and linters in `.github/CONTRIBUTING.md` keeps the instruction to run
  `mise x -- scripts/lint.sh` before a push. It no longer says what the script runs, and it cites ADR-0036, the owner
  of that rule, by an absolute blob/main link next to the existing link to the Lint section.
- The guide is a governed path, so it was edited with the Edit tool. Its merge asks the author, and the pull request
  needs the `governance-approved` label.
- Review result for the bullet (ADR-0029, questions 1 to 3): question 1 yes (the guide tells an outside contributor how
  to report, propose and what a change needs, one reason to change), question 2 yes (what the script runs stays with
  ADR-0036, its steps and local fallbacks with the Lint section), question 3 yes (the new link goes to ADR-0036, the
  owner of the lint-script rule, and the Lint link to the section that owns the steps). No finding.
