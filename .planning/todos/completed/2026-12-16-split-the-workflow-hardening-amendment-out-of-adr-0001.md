---
created: 2026-12-16T04:53:13.310Z
title: Split the workflow hardening amendment out of ADR-0001
area: docs
severity: minor
files:
  - docs/adr/0001-workflow-permissions-and-required-checks.md
  - .planning/quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/261216-doa-SUMMARY.md
---

## Problem

The ADR-0029 review of quick task 261216-doa (section "ADR-0029 review" of its SUMMARY) answers question 1 with no for
`docs/adr/0001-workflow-permissions-and-required-checks.md`. ADR-0001 decides the workflow token permissions and the two
required status contexts. Its amendment of 2026-12-15 (quick task 261215-i6k) adds workflow hardening rules: both zizmor
personas pass, a comment on each permission beyond `contents: read`, a `concurrency` group per workflow, the pedantic
run as a review duty, the accepted auditor findings, read-only reporting jobs that run pull-request code, event values
reaching `run:` only through `env`, and untrusted text written to the log behind a fixed prefix or escaped. These change
with the workflow hardening practice, not with the token permissions or the required contexts, so the record has a
second reason to change (ADR-0029, Rule 1).

## Solution

Move the amendment of 2026-12-15 into a new ADR on workflow hardening, stated once in its current form and following
`docs/templates/adr.md`; ADR-0001 keeps permissions and contexts and cites the new ADR by plain-text ID. List every place
that cites ADR-0001 for a hardening rule (workflow comments, `docs/tooling.md`, skills, the codebase map) and repoint or
hand it to its todo. Apply the review question of ADR-0029.

## Outcome

2026-12-16, quick task 261216-k8z: the workflow hardening rules of the amendment of 2026-12-15 (both zizmor personas
clean, the pedantic run as a review duty, the accepted auditor findings, a comment on each permission beyond
`contents: read`, a `concurrency` group per workflow, read-only reporting jobs that run pull-request code, event values
only through `env`, untrusted log text behind a fixed prefix or escaped) moved to ADR-0040, which states them once as a
decision and supersedes the amendment. ADR-0001 keeps the token permissions, the two required contexts and the rule that
the job token reaches the zizmor step alone, and cites ADR-0040 by ID in a dated update note. The review question of
ADR-0029 found two things in ADR-0001: its first Decision Outcome bullet still holds the supply-chain rule that every
third-party action is pinned by commit SHA with a version comment, which `docs/tooling.md` cites, so the record keeps a
second reason to change; and the token rule of the zizmor step is still restated in the section Lint of the tooling
page, the header of `scripts/lint.sh` and the comments of `ci.yml`. It found one thing in ADR-0040: the env rule, the
read-only shape of the advisory job and the escaping of log text are restated outside it (the codebase map, ADR-0031,
ADR-0033). No ordinary artifact cited ADR-0001 for a moved rule, so nothing needed repointing. The stop-commands form of
the changed-file listing in ADR-0033 and `scripts/ci/functional-test-inputs.sh`, which the log rule does not name, went to
the author through the SUMMARY.
