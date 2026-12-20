---
created: 2026-12-20T12:00:00.000Z
title: Leave the merge-time check list of ADR-0046 to update-dependencies
area: docs
severity: minor
files:
  - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md:78-80
  - .claude/skills/update-dependencies/SKILL.md:192
---

## Problem

ADR-0046 lists the checks to run when the mise lock file pull request is merged (`:78-80`); the same procedure is the
job of `update-dependencies` (`SKILL.md:192`). A decision record that carries procedure copies its owner (question 2 of
ADR-0029). ADR-0029 audit T-22.

## Solution

Keep the decision (the pull request is never automerged, a reviewed check guards it) and name the skill in plain words
for the steps.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size S.
