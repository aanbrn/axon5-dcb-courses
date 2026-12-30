---
created: 2026-12-20T12:00:00.000Z
title: Drop the pointer to docs/tooling.md from the Qodana profile
area: ci
severity: minor
files:
  - .qodana/profiles/courses.xml:4-5
completed: 2026-12-30
status: completed
---

## Problem

`.qodana/profiles/courses.xml:4-5` says "docs/tooling.md describes how to import this file into the IDE": the profile
points to a page that uses it, a link back to a user (question 3 of ADR-0029). ADR-0029 audit T-58.

## Solution

Drop the sentence.

Verification: `./gradlew checkQodanaConfiguration`; `scripts/qodana.sh`. Size S.

## Outcome

Closed in quick task 261230-pv3 on 2026-12-30.

- The whole sentence is gone from the header of the profile, the half that named `checkQodanaConfiguration` too, because
  the check uses the profile as well.
- ADR-0018 says that the check pins the profile, and `docs/tooling.md` keeps the import steps.
- No element of the profile changed.
