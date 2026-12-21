---
created: 2026-12-20T12:00:00.000Z
title: Leave the merge-time check list of ADR-0046 to update-dependencies
area: docs
severity: minor
files:
  - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md:78-80
  - .claude/skills/update-dependencies/SKILL.md:192
completed: 2026-12-21
status: completed
---

## Problem

ADR-0046 lists the checks to run when the mise lock file pull request is merged (`:78-80`); the same procedure is the
job of `update-dependencies` (`SKILL.md:192`). A decision record that carries procedure copies its owner (question 2 of
ADR-0029). ADR-0029 audit T-22.

## Solution

Keep the decision (the pull request is never automerged, a reviewed check guards it) and name the skill in plain words
for the steps.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size S.

## Outcome

Done in quick task 261221-htp (2026-12-21) in quick batch 261221-htk on the branch
`gsd/phase-4-skill-texts-and-back-links`. The lock file maintenance part of ADR-0046 keeps the decision (the pull
request is never automerged and is merged only after a check of `mise.lock`) and names the update-dependencies skill
for that check. The skill already held both checks and is unchanged. The Bad consequence on mise safe mode no longer
claims that the note of the pull request requests the checks, and a dated note records the change. The plan and the
summary are in `.planning/quick/261221-htp-leave-the-merge-time-check-list-of-adr-0046-to-update-depend/`.
