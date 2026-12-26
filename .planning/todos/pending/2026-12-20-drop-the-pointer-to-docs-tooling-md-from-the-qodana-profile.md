---
created: 2026-12-20T12:00:00.000Z
title: Drop the pointer to docs/tooling.md from the Qodana profile
area: ci
severity: minor
files:
  - .qodana/profiles/courses.xml:4-5
---

## Problem

`.qodana/profiles/courses.xml:4-5` says "docs/tooling.md describes how to import this file into the IDE": the profile
points to a page that uses it, a link back to a user (question 3 of ADR-0029). ADR-0029 audit T-58.

## Solution

Drop the sentence.

Verification: `./gradlew checkQodanaConfiguration`; `scripts/qodana.sh`. Size S.
