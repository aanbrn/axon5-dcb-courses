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

Quick task 261216-nee kept some rules on `docs/tooling.md` because no other artifact states them: the Qodana
IDE-parity rule, the reason for excluding `EditorConfigOptionRedundancy`, the reason a compiler-diagnostic suppression is
forbidden, the detekt language-version alignment paragraph, "upstream issue drafts follow the upstream project's
templates", and in Notes the Renovate cooldown, lock-file-maintenance and digest-check rules and the design of the Gradle
wrapper validation (which `renovate.json5` cites as their owner). The page is a how-to and reference page, so decisions
on it are owned by a page whose purpose is not decisions.

## Solution

For each rule decide its owner: an existing ADR (for example ADR-0018 for Qodana, ADR-0030 for upstream drafts) or a
new ADR for the Renovate policy, then move the rule there and leave a citation on the page. The todo
`2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md` covers only the Gradle lock-file part. Check
the ADR paths with `ls docs/adr` first.
