---
created: 2026-12-20T12:00:00.000Z
title: Drop the skill pointer from the Claude Code settings schema pin
area: ci
severity: minor
files:
  - config/json-schemas/claude-code-settings.properties:8
completed: 2026-12-29
status: completed
---

## Problem

`config/json-schemas/claude-code-settings.properties:8` says "The update-dependencies skill holds the update procedure",
while the skill already points to the pin: a two-way link (question 3 of ADR-0029). ADR-0029 audit T-60.

## Solution

Drop the sentence.

Verification: `mise x -- scripts/lint.sh`; the schema pin check still reads the file. Size S.

## Outcome

Closed in quick task 261229-sju on 2026-12-29.

The sentence is gone. The statement that `scripts/qodana.sh` checks the copy went with it, because the check moved to
the `settings-schema` step of `scripts/lint.sh`, and ADR-0051, which the pin names, says who runs it.
