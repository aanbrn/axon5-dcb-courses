---
created: 2026-12-20T14:32:01.574Z
title: Document the CI secrets and how to rotate them
area: docs
severity: minor
files:
  - docs/tooling.md
  - .github/workflows/settings-drift.yml:3-11
  - .github/workflows/ci.yml (GRADLE_ENCRYPTION_KEY)
  - .planning/phases/01-repository-build-ci-foundation/01-14-PLAN.md:24-25
completed: 2027-01-01
status: completed
---

## Problem

On 2026-12-20 the fine-grained token behind the repository secret `SETTINGS_READ_TOKEN` was about to expire. How it was
made (repository `aanbrn/axon5-dcb-courses` only, Administration read-only and Metadata read-only) and how it is stored
(`gh secret set SETTINGS_READ_TOKEN`, typed at the prompt) is written only in the phase 1 plan 01-14, so the rotation had
to be pieced together from planning files. `GRADLE_ENCRYPTION_KEY` has no documented rotation either. ADR-0048 puts a
procedure that a person runs in the documentation for people.

## Solution

End state: `docs/tooling.md` has a short section on the secrets of CI that names each secret, the workflow that reads
it, what happens when it is missing or expired, how to create or rotate it (for `SETTINGS_READ_TOKEN`: regenerate the
fine-grained token with its repository and permissions, then `gh secret set` in the person's own terminal, never in a
chat), and how to prove the new value (for `SETTINGS_READ_TOKEN`: `gh workflow run settings-drift.yml`, then
`gh run watch --exit-status`). The comment of `settings-drift.yml` cites that section instead of the plan (ADR-0029).

Closed in quick task 270101-fvw on 2027-01-01.

- `docs/tooling.md` has the section "CI secrets". It covers the two secrets that the workflows read.
- `settings-drift.yml` cited the plan in two places, its header comment and the notice of a skipped run. Both now name the
  section.
- `GRADLE_ENCRYPTION_KEY` never expires, and the jobs also run without it, so its renewal is never urgent.
