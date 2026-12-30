---
created: 2026-12-20T12:00:00.000Z
title: Make .github/CONTRIBUTING.md cite owners instead of restating them
area: docs
severity: minor
files:
  - .github/CONTRIBUTING.md:3-4
  - .github/CONTRIBUTING.md:68-69
  - .github/CONTRIBUTING.md:71-84
  - .github/CONTRIBUTING.md:104-106
  - .github/labels.yml:7-34
  - docs/tooling.md:1016-1018
completed: 2026-12-30
status: completed
---

## Problem

`.github/CONTRIBUTING.md` restates the required checks, label, ruleset and merge rules that ADRs own (`:71-84`; the
tooling page records at `docs/tooling.md:1016-1018` that it must be kept in step by hand), its commit-type list at
`:68-69` copies `.github/labels.yml:7-34` unchecked, and `:104-106` restates the suppression rule of ADR-0035 (question
2 of ADR-0029). It also links back to the README through an absolute URL (`:3-4`), while the README links to it
(question 3). ADR-0029 audit T-29.

## Solution

Cite ADR-0001, ADR-0003 and ADR-0041, ADR-0037, ADR-0035 and `labels.yml` (or GH-05) instead of restating them; drop the
README mention link. The suppression sentence already lists suppressions as not accepted (quick task 261220-b9r); reduce
it to the citation of ADR-0035.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size M.

## Outcome

Closed in quick task 261230-pv2 on 2026-12-30.

- The page says what a contributor does. The reasons and details of its rules stand only with their owners, ADR-0001,
  ADR-0003, ADR-0035, ADR-0037, ADR-0041, ADR-0048 and ADR-0049, which its last section names. The types of a title come
  from `.github/labels.yml`, where each one is explained.
- The link to the README is gone.
- After the author's reading the page also says how to install GSD and how Claude Code opens the pull request. Its links
  are references with the addresses at the end of the file, and the handle-incoming-pull-request skill cites the
  sections of the page by name.
- The list of types and the contradiction on suppressions had already left the page with quick tasks 261225-9th and
  261220-b9r. Three copies that the todo did not name went as well: two sentences of Getting started of the tooling page
  and the data rule of ADR-0048.
- After the verification the section "Without Claude Code" asks for GSD too, because `scripts/lint.sh` fails without it.
- Step 5 asks the contributor to type only "Open a pull request.". The `ship-pull-request` skill finds out whether it
  works for the maintainer or for a contributor and holds the steps of both, and the rules "Shipping" and "Branches" of
  `.claude/CLAUDE.md` hold for a fork too.
- The bullet "Contributing guide." in the Notes of `docs/tooling.md` says that the page restates these rules, which is
  no longer so. The todo that trims the tooling page corrects it and keeps its second half: a change to the required
  contexts, the template or the label rule still updates the page in the same pull request.
