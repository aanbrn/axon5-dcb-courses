---
created: 2026-12-20T12:00:00.000Z
title: Rename apply-github-settings.sh to github-settings.sh with one usage and section list
area: ci
severity: minor
files:
  - scripts/apply-github-settings.sh:7-15
  - scripts/apply-github-settings.sh:13-14
  - scripts/apply-github-settings.sh:26-27
  - scripts/apply-github-settings.sh:51-60
  - scripts/apply-github-settings.sh:80-81
  - scripts/apply-github-settings.sh:129
  - .github/workflows/settings-drift.yml:56-57
  - .github/workflows/settings-drift.yml:66
---

## Problem

`scripts/apply-github-settings.sh` has three modes, but its name states one (`:26-27`), and the drift workflow uses it
as a read-only checker (`.github/workflows/settings-drift.yml:66`), against question 4 of ADR-0029. The usage text is
written twice (`:7-15` and `:51-60`), and the section list three times in the script (`:13-14`, `:80-81`, `:129`) and
again in the workflow (`settings-drift.yml:56-57` "words=(ruleset repository security)"), against question 2. The
silently ignored security key was fixed by quick task 261220-b9r. ADR-0029 audit T-49.

## Solution

The author decided on 2026-12-20: rename the script to `scripts/github-settings.sh`, with its test
(`scripts/test-github-settings.sh`) and every caller. Print the header as the usage text; keep one section array; the
workflow passes `--only` only when its variable is set, so it holds no section list.

Verification: the renamed shell test (`env -i`); `mise x -- scripts/lint.sh` (actionlint, zizmor, shellcheck); a dry run
of the drift workflow's command. Governed path: the pull request needs the label. Size S.
