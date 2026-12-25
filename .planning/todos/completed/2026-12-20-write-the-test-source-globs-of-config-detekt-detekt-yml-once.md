---
created: 2026-12-20T12:00:00.000Z
title: Write the test source globs of config/detekt/detekt.yml once
area: tooling
severity: minor
files:
  - config/detekt/detekt.yml:24-27
  - config/detekt/detekt.yml:41-44
  - config/detekt/detekt.yml:66-69
  - config/detekt/detekt.yml:84-87
  - config/detekt/detekt.yml:106-109
completed: 2026-12-25
status: completed
---

## Problem

`config/detekt/detekt.yml` writes the test source globs five times (`:24-27`, `:41-44`, `:66-69`, `:84-87`, `:106-109`);
the suite names they encode are owned by `courses.test-suites` and `courses.architecture-tests`. This breaks question 2
of ADR-0029. ADR-0029 audit T-81.

## Solution

Write the list once with a YAML anchor, after a probe shows that detekt's config loader and validation accept anchors;
otherwise generate the list from the suite names with a generator task and a freshness check.

Verification: `./gradlew detekt` tasks of every module still exclude the same files (a planted finding in a test source
stays excluded, one in main code still fails); `:build-logic:check`. Size S.
