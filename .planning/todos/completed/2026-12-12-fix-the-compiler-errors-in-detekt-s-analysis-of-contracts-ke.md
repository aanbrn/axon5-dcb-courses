---
created: 2026-12-12T11:47:40.742Z
title: Fix the compiler errors in detekt's analysis of contracts-kernel tests
area: tooling
severity: major
files:
  - backend/contracts/kernel/src/test/kotlin
  - build-logic/src/main/kotlin
completed: 2026-12-14
status: completed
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

## Outcome (2026-12-14)

The errors came from detekt 2.0.0-alpha.7 analysing Kotlin 2.5 code at its own Kotlin 2.4 language level, not from a
classpath gap. Because the modules set no language version, the detekt Gradle plugin passed none, and detekt's own
Kotlin 2.4.10 compiler read the code at language and API version 2.4 while the modules compile with 2.5. Done by quick
task 261213-wqa.

- Measured at HEAD e5679ce4: 12 tasks of the main build printed the message, with 181 errors in all (178 name-based
  destructuring, which Kotlin 2.5 made stable, and 3 opt-in errors for the `Uuid` factories below API version 2.5). A
  second, known cause hit `:build-logic:detektMain` with 597 errors, all in the precompiled script plugins, because
  detekt has no Gradle script definition (UP-0017).
- The fix: `courses.kotlin-library` gives the type-resolved detekt task of every compilation the language and API
  version of its compile task, or the Kotlin Gradle plugin default, with no version literal, plus the bridge flag
  `-Xname-based-destructuring=only-syntax` for detekt alone.
- The gate: `DetektCompilerErrorGate` fails a type-resolved detekt task whose analysis prints the compiler-error header,
  with a message that names the task and the count. A TestKit test proves it on an unresolved type. The stale-suppression
  analysis is not gated, because its variant copies repeat declarations by design.
- build-logic: `detektMain` analyses the `.kt` sources and has the gate through a verbatim copy that a functional test
  keeps equal to the convention's class. The precompiled scripts are analysed by `detektPrecompiledScripts`, the one task
  outside the gate, recorded as the workaround of UP-0017.
- detekt 2.0.0-alpha.8 removes the version errors too but was not adopted, because it sits inside the seven-day Renovate
  cooldown until 2026-12-18. Its pull request removes the bridge flag and carries the ADR-0018 amendment of a detekt
  version change.
