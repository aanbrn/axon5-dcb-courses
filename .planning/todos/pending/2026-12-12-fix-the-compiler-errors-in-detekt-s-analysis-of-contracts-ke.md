---
created: 2026-12-12T11:47:40.742Z
title: Fix the compiler errors in detekt's analysis of contracts-kernel tests
area: tooling
severity: major
files:
  - backend/contracts/kernel/src/test/kotlin
  - build-logic/src/main/kotlin
---

## Problem

`mise x -- ./gradlew :contracts-kernel:detektTest --rerun` prints "There were 6 compiler errors found during analysis.
This affects accuracy of reporting." and still passes. detekt then analyses the test sources of contracts-kernel with
types it cannot resolve, so its type-resolved rules can miss findings there without anyone noticing. The message is
present on main at 456f8cbd (checked on 2026-12-12 in a temporary worktree), so it predates quick batch 261212-hgf.
Other modules and source sets were not checked.

## Solution

- Run detekt with debug output to see the six errors. A likely cause is a classpath gap of the detekt task for the
  test source set, for example the test fixtures or kotest missing from its classpath.
- Fix the classpath in build-logic rather than suppressing anything.
- Check every module and source set for the same message.
- Make the build fail when detekt reports compiler errors during analysis, so the gap cannot come back silently.
