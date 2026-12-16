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
