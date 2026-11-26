---
phase: quick-261127-8ec
plan: 01
subsystem: testing
tags: [detekt, kotlin, static-analysis, ForbiddenVoid]
requires: []
provides:
  - "detektTest green across the main build (ForbiddenVoid finding in DecisionRecordPublisherTest closed)"
affects: [command-service]
tech-stack:
  added: []
  patterns: ["Fake event store futures typed as Unit, not the Java value-less type"]
key-files:
  created: []
  modified:
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt
key-decisions:
  - "Fixed in code (Unit type argument), no suppression, baseline or config change"
requirements-completed: [TEST-10, TEST-13]
status: complete
actuals:
  tokens: 900
  tasks: 1
  commits: 1
plan_head_before: 0cc61ae78d329ba1d1336fd1ff73367f617e9781
plan_head_after: ce9d54d75cddf12e63107ae6cbb381010b1bd2a5
duration: 5min
completed: 2026-11-27
---

# Quick Task 261127-8ec: Close the detekt ForbiddenVoid finding Summary

**`storeAnsweringWith` in `DecisionRecordPublisherTest` now types its fake publish futures as `CompletableFuture<Unit>`, which closes the only `detektTest` finding in the main build.**

## What changed

- `storeAnsweringWith(..., answer: () -> CompletableFuture<Unit>)`.
- The queue-full test lambda is now `{ CompletableFuture() }`, with `Unit` inferred.
- The KDoc explains why `Unit` is right: neither answer completes with a value, and the publisher only waits on the future.

Commit: `ce9d54d`, touching only the test file. `config/detekt` and `build-logic` are unchanged (`git diff --quiet HEAD~1 HEAD -- config/detekt build-logic` exits 0).

## Verification

- `./gradlew detektTest --continue` (whole main build): BUILD SUCCESSFUL.
- `:command-service:detekt spotlessKotlinCheck`: BUILD SUCCESSFUL.
- `DecisionRecordPublisherTest`: `tests="8" skipped="0" failures="0" errors="0"`.
- No `Void` and no `@Suppress` in the file.

## Deviations from Plan

None - plan executed exactly as written.

## Deferred Issues

Re-run on this branch; the results match the planning-time observations exactly. Different rules in different tasks, out of scope:

- `:contracts-kernel:detektMain` (1): `TypedId.kt:26:16` AbstractClassCanBeConcreteClass.
- `:command-service:detektMain` (2): `CommandServiceApplication.kt:25:46` SpreadOperator; `DecisionCaptureEngine.kt:315:43` UnusedPrivateProperty on `AttemptCounter.capacity` (read inside the anonymous `LinkedHashMap.removeEldestEntry`, probably a false positive).
- `:command-service:detektComponentTest` (7): `CommandServiceComponentTest.kt:78-84` VarCouldBeVal on the injected `lateinit` fields.
- `build-logic` `detektMain` (13): re-confirmed at 13 issues (7 ClassNaming and 1 MaxLineLength in generated kotlin-dsl-plugins sources, 2 ImplicitDefaultLocale, 1 UseOrEmpty, 2 LongParameterList).
- `build-logic` `detektFunctionalTest` (37): re-confirmed at 37 issues (35 SpreadOperator, 2 ImplicitDefaultLocale).
- Root cause: the type-resolved detekt tasks (`detektMain`, `detektTest`, ...) are not wired into `check`/`build`, so findings accumulate unseen. Wiring them in needs the findings above resolved first and the generated kotlin-dsl sources excluded in `build-logic`.

## Known Stubs

None.

## Self-Check: PASSED

- Modified test file present; commit `ce9d54d` is an ancestor of HEAD.
