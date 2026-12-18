---
created: 2026-12-16T16:00:00.000Z
title: Give the tooling-page rules without an owner an owner
area: docs
severity: minor
files:
  - docs/tooling.md
  - renovate.json5
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
---

## Problem

Quick task 261216-nee kept some rules on `docs/tooling.md` because no other artifact states them: the Qodana IDE-parity
rule, the reason for excluding `EditorConfigOptionRedundancy`, the reason a compiler-diagnostic suppression is
forbidden, the detekt language-version alignment paragraph, "upstream issue drafts follow the upstream project's
templates", and in Notes the Renovate cooldown, lock-file-maintenance and digest-check rules and the design of the
Gradle wrapper validation (which `renovate.json5` cites as their owner). The page is a how-to and reference page, so
decisions on it are owned by a page whose purpose is not decisions.

## Solution

For each rule decide its owner: an existing ADR (for example ADR-0018 for Qodana, ADR-0030 for upstream drafts) or a new
ADR for the Renovate policy, then move the rule there and leave a citation on the page. The todo
`2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md` covers only the Gradle lock-file part.
Check the ADR paths with `ls docs/adr` first.

## Outcome

2026-12-17, quick task 261217-kf1. Each rule has one owner, and the page and the config comments cite it:

- The IDE parity rule: ADR-0018, section The guard and the IDE. `docs/tooling.md`, `qodana.yaml` and `renovate.json5`
  cite it.
- The reason for excluding `EditorConfigOptionRedundancy`: the comment beside that entry in `qodana.yaml` (INFRA-14),
  a fact about the line it sits on. The page points there.
- The reason a compiler-diagnostic suppression is forbidden, and the Kotlin version of detekt's analysis: ADR-0035,
  section Stale suppressions and the new section The Kotlin version of the analysis.
- The exception for upstream issue drafts: ADR-0019, Decision Outcome, because it is the exception to the British-prose
  rule that ADR-0019 states.
- The Renovate cooldown, its exceptions, lock file maintenance and Docker digests: the new ADR-0046.
  `renovate.json5` and UP-0030 cite it. The Gradle lock file maintenance todo of 2026-12-07 stays open, and ADR-0046
  names it by title.
- The design of the Gradle wrapper validation: the headers of `gradle-wrapper-validation.yml` and `scorecard.yml` and
  `scripts/ci/test-wait-for-wrapper-validation.sh`, which already own it. The page cites them, and no ADR was added.

The rule of ADR-0034 that one run of `doctor` reports every check was a separate todo, closed by the same quick task.