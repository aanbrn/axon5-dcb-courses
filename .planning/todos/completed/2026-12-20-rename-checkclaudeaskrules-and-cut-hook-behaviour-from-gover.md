---
created: 2026-12-20T12:00:00.000Z
title: Rename checkClaudeAskRules and cut hook behaviour from GovernanceHooks KDoc
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AskRulesCheck.kt:20
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AskRulesCheck.kt:97-98
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt:11-13
  - scripts/governance/ask-governed-edit.sh:8-13
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:84
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:105
completed: 2026-12-26
status: completed
---

## Problem

`checkClaudeAskRules` (`AskRulesCheck.kt:20`) checks more than the ask rules: it also checks the hook wiring of
`.claude/settings.json` (`:97-98`), so its name states one of two purposes (question 4 of ADR-0029). The KDoc of
`GovernanceHooks.kt:11-13` describes what the hooks do, which `scripts/governance/ask-governed-edit.sh:8-13` and
ADR-0015 (`:84`, `:105`) own (question 2). ADR-0029 audit T-80.

## Solution

Rename the task and class to `checkClaudeGovernanceSettings` and `ClaudeSettingsGovernanceCheck`; reduce the KDoc to
what the type holds and cite ADR-0015 for the behaviour. Update the callers, the verification skill and the map
documents that name the task. Related, not a duplicate: the pending todo "Fix the flaky GeneratedFileCheck and
AskRulesCheckHooks functional tests" touches the functional test of this task.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`. Size S.
