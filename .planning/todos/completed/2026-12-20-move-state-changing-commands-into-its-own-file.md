---
created: 2026-12-20T12:00:00.000Z
title: Move STATE_CHANGING_COMMANDS into its own file
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt:23
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt:42
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt:52
  - .planning/codebase/ARCHITECTURE.md:260
completed: 2026-12-26
status: completed
---

## Problem

`STATE_CHANGING_COMMANDS`, the list every new command must join, is declared in `idempotency/CommandOutcomes.kt:23` next
to the outcome restoration (`:42`), so the file holds two purposes and its name states one (questions 1 and 4 of
ADR-0029); `IdempotencyInterceptor.kt:52` uses the list. ADR-0029 audit T-90.

## Solution

Move the list into `idempotency/StateChangingCommands.kt`, and update the line in
`.planning/codebase/ARCHITECTURE.md:260` that cites `CommandOutcomes.kt:23`, then regenerate CLAUDE.md.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; `CommandOutcomesTest`;
`mise x -- scripts/lint.sh` (claude-md step). Size S.

## Outcome

Closed in quick task 261226-qa1 on 2026-12-26.

- The list stands alone in `idempotency/StateChangingCommands.kt`, with its content and order unchanged.
- Its completeness test moved with it into `StateChangingCommandsTest`.
- `.planning/codebase/ARCHITECTURE.md`, `STRUCTURE.md`, `CONCERNS.md` and `.claude/CLAUDE.md` name the new places.
