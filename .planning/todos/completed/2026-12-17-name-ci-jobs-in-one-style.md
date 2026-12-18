---
created: 2026-12-17T10:00:00.000Z
title: Name CI jobs in one style
area: ci
severity: minor
files:
  - docs/adr/0001-workflow-permissions-and-required-checks.md
  - .github/workflows/
---

## Problem

Workflow files are kebab-case and every workflow `name:` is a short sentence-case noun phrase (`CI`, `CodeQL`,
`Governance`, `Gradle wrapper validation`, `Labels`, `Scorecard`, `Settings drift`, `Dependency submission`). Job names,
which every reader of a pull request sees in the list of checks, mix two styles: noun phrases (`Integration tests and
coverage`, `Compose smoke test`, `Secret scan`, `Upstream records advisory`, `Settings drift`) and imperative phrases
(`Generate the dependency graph`, `Submit the dependency graph`, `Validate labels`, `Sync labels`, `Wait for the Gradle
wrapper validation`). No document states the convention.

## Solution

1. State the rule in ADR-0001, which owns the workflow and required-check rules: a job name is a sentence-case noun
   phrase like the workflow names; the required contexts `ci-success` and `governance-success` keep their kebab-case,
   because the `main` ruleset names them.
2. Rename the five imperative job names (for example `Dependency graph generation`, `Label validation`). Before that,
   check that no ruleset, script, document or workflow refers to a job by its display name.
3. No automated check: a naming style cannot be checked mechanically without false findings.

## Outcome

2026-12-18, quick task 261218-ts1: the rule is stated in ADR-0047, a record of its own and not ADR-0001, because
ADR-0001 keeps one reason to change, the token permissions and the required contexts (ADR-0029, Rule 1); ADR-0047 cites
ADR-0001 for the two contexts `ci-success` and `governance-success`, which keep their names. Six jobs were renamed, the
five of this todo and the CodeQL job `Analyze (${{ matrix.language }})`, which the todo missed. The job that quick task
261218-ts2 added, `Dependency review`, already complied. The search of the repository and of the live rulesets found no
reference to a renamed job by its old name, and no automated check exists, as the todo said.
