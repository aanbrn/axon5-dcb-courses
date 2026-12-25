---
created: 2026-12-20T12:00:00.000Z
title: Cite ADR-0041 in governance/governed-paths.txt and drop its consumer list
area: ci
severity: minor
files:
  - governance/governed-paths.txt:3-8
  - governance/governed-paths.txt:24-27
  - governance/governed-paths.txt:36-41
  - governance/governed-paths.txt:220-224
  - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md:51-61
---

## Problem

`governance/governed-paths.txt` restates the scope boundary of ADR-0041 (`:24-27` against `docs/adr/0041-...md:51-55`),
states the `courses.kotlin-library` rule twice (`:36-41`, `:220-224`) and again as ADR-0041 does (`:57-61`), and lists
its consumers (`:3-8`), links that point back to users. This breaks questions 2 and 3 of ADR-0029. ADR-0029 audit T-42.

## Solution

Cite ADR-0041 for the boundary and keep a reason per entry; drop the consumer list. The rename of the plugin by "Rename
courses.kotlin-library to courses.kotlin-jvm and move its gates out" changes the entry as well.

Depends on "Make the shell governed-paths grammar the only implementation" (same header). Verification: `./gradlew
checkClaudeAskRules` (or its renamed task); `mise x -- scripts/lint.sh`. Governed path: the label. Size S.
