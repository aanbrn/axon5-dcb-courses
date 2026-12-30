---
created: 2026-12-20T12:00:00.000Z
title: Drop the page and skill pointers from the Kotlin backend skills pin
area: ci
severity: minor
files:
  - config/agent-skills/kotlin-backend-agent-skills.properties:2-3
  - config/agent-skills/kotlin-backend-agent-skills.properties:11
completed: 2026-12-30
status: completed
---

## Problem

`config/agent-skills/kotlin-backend-agent-skills.properties` points to its users: `:2-3` "(ADR-0014; docs/tooling.md,
"Vendored skills" and "Kotlin backend skills")" and `:11` "the update-dependencies skill holds the steps", while both
targets already point to the pin. These are two-way links (question 3 of ADR-0029). ADR-0029 audit T-59.

## Solution

Keep the ADR citations and drop the page and skill pointers.

Verification: `mise x -- scripts/lint.sh`; the vendored-copy check still reads the file. Size S.

## Outcome

Closed in quick task 261230-pv4 on 2026-12-30.

- The pin file no longer names `docs/tooling.md` or the update-dependencies skill. Both still name the pin file, and its
  two citations of ADR-0014 stay. No value changed.
- The words "with a seven-day cooldown" went with the pointer in the same sentence: ADR-0046 owns the number, and
  ADR-0014 and the steps of the skill still say that it applies here.
- There is no "vendored-copy check" that reads the file, as this todo assumed. The command in its comment proves the
  copies, by hand, and it passed for both skills after the change.
