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
