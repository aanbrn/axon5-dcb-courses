---
phase: 03-command-walking-skeleton
plan: 05
subsystem: command-service
tags: [axon-framework-5, dcb, retry, full-jitter, backoff, configuration-properties, kotlin]

requires:
  - phase: 03-command-walking-skeleton
    provides: "RetryingCommandBus at CONFLICT_RETRY_DECORATION_ORDER and the CommandServiceConfigurationEnhancer (plan 03-01)"
provides:
  - "FullJitterRetryPolicy: capped full-jitter back-off with an injectable random generator"
  - "ConflictRetryProperties (courses.command.retry.base, cap, max-retries) with startup validation"
  - "CommandOverloadedException and the CommandOverloaded details (code command-overloaded) for exhausted retries"
  - "OverloadTranslatingRetryScheduler and conflictRetryScheduler(executor, properties, random)"
  - "CommandServiceConfigurationEnhancer(retry) wiring"
affects: [03-10 service shell and property binding, 03-17 last-seat race and tiny-bound proofs, 05 BFF error mapping]

actuals:
  tokens: 10600
  tasks: 2
  commits: 8
plan_head_before: 597f3ccb4ac6d4d2fb9bdc71de833cf6816f260c
plan_head_after: de97ea28bea09c2a92807481c8db074b7008fac0

tech-stack:
  added: [org.springframework.boot:spring-boot (compile classpath of command-service, version from the Spring Boot BOM)]
  patterns:
    - "Retry exhaustion is translated at the scheduler boundary through MessageStream.onErrorContinue, not in the policy"
    - "Retry tests drive a RetryingCommandBus over a scripted CommandBus with a seeded SplittableRandom, never timing"

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicy.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryProperties.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CommandOverloaded.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicyTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
    - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/CommandOverloadedJsonTest.kt
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - docs/upstream/0003-remote-conflict-classification.md
    - backend/command-service/build.gradle.kts
    - gradle/libs.versions.toml

key-decisions:
  - "The default random generator looks up ThreadLocalRandom on every draw (CurrentThreadRandom) instead of capturing ThreadLocalRandom.current() once, because the retry runs on the executor's threads"
  - "The ceiling is computed with a division guard (base > cap shr shift) so that base * 2^n is never formed and cannot overflow"
  - "CommandOverloaded carries @JsonIgnoreProperties(ignoreUnknown = true) so the constant code written next to the constructor property never breaks reading the details back"
  - "Attempts in the overload are maxRetries + 1, fixed by the scheduler, because the delegate consumes every retried failure and only an exhausted conflict reaches the translating stream"

patterns-established:
  - "A failure type that crosses the Axon Server hop carries its machine-readable code in a details class of the contracts module, not in the exception text"
  - "Properties classes validate in init, so a bad value fails at binding and therefore at startup"

requirements-completed: [SUBS-07]

duration: ~40min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 05: Conflict retry with full jitter and a typed overload Summary

**Handling-side conflict retry spaced by capped full jitter within a configurable bound (`courses.command.retry.*`), ending in a typed, transient `CommandOverloadedException` instead of the raw store error.**

## Performance

- **Duration:** about 40 min (start time was not captured at launch, so this is an estimate)
- **Completed:** 2026-11-26
- **Tasks:** 2 (both TDD)
- **Files modified:** 12 (7 created, 5 modified)

## Accomplishments

- `FullJitterRetryPolicy` draws the delay before retry n uniformly from `[0, min(cap, base * 2^n)]` ms; the property test covers any base in 1..50 ms, cap in base..1000 ms and 0..40 failures, and the ceiling reaches the cap without a shift overflow.
- `ConflictRetryProperties` (base 5 ms, cap 250 ms, max retries 25) validates at construction; the KDoc records the derivation of the defaults and names plan 03-17 as the proof.
- `conflictRetryScheduler` composes `MaxAttemptsPolicy(FilteringRetryPolicy(FullJitterRetryPolicy) { conflict in cause chain }, maxRetries)`; the fixed 10 attempts and uncapped exponential back-off are gone (closes the WR-01 concern).
- `OverloadTranslatingRetryScheduler` maps an exhausted conflict to `CommandOverloadedException(maxRetries + 1, cause)`, a `CommandExecutionException` with `CommandOverloaded(attempts)` details (code `command-overloaded`); it is not an `AxonNonTransientException`, and its message never carries store text.
- The enhancer takes `ConflictRetryProperties` and hands them to the scheduler; the default constructor keeps the defaults. UP-0003 now describes the new composition.

## Task Commits

1. **Task 1: full-jitter policy and configurable bound** (TDD)
   - build prerequisite: `af893a6` (chore, Spring Boot on the compile classpath)
   - RED: `520d4c8` (test), GREEN: `05a2f63` (feat)
2. **Task 2: typed overload, translation and wiring** (TDD)
   - RED: `1f18b28` (test), GREEN: `7aa6864` (feat)
   - upstream record: `e2aa446` (docs)
   - JSON round-trip of the details: `a3d686b` (test)
   - supertype on the class header: `de97ea2` (refactor)

**Plan metadata:** the SUMMARY commit that follows this file (docs).

### TDD record

- **RED, task 1:** `FullJitterRetryPolicyTest` against stubs that compile (a policy that never reschedules, properties without validation). 5 of 7 tests failed on their own assertions (the property test, the ceiling test and the three validation tests); the same-seed and defaults tests passed against the stubs by construction. Semantic assessment: every failure is an `AssertionFailedError` at the planned assertion, no compile, load or zero-test failure.
- **RED, task 2:** `ConflictRetryTest` against a pass-through `OverloadTranslatingRetryScheduler` and an enhancer that ignored its properties. 4 of 8 failed on the planned assertions (exhaustion, no-retry translation, message/cause, enhancer bound).
- **GREEN:** both suites pass (7 and 8 tests, zero skipped, zero failures).
- The plan is `type: execute`, not `type: tdd`, and `workflow.tdd_mode` is not enabled, so `gsd check tdd-red-evidence` was not run; the RED evidence above is from the Gradle JUnit XML of the actual runs.

## Verification

- `FullJitterRetryPolicyTest`: `tests="7" skipped="0" failures="0"`; `ConflictRetryTest`: `tests="8" skipped="0" failures="0"`; `CommandOverloadedJsonTest`: 2 tests, 0 failures.
- `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain`: BUILD SUCCESSFUL (spotlessCheck, detekt, `checkUpstreamRecords`, the three suites and the Axon Server integration tests including `DecisionCaptureIntegrationTest`). This is the project's configured `test_command`; the plan's plain `./gradlew build` additionally runs `:build-logic:functionalTest`, which the project config excludes, so it was not run.
- Acceptance greps: `ExponentialBackOffRetryPolicy` count 0; `FullJitterRetryPolicy` count 2 (at least 1); `UPSTREAM: UP-0003` count 1; `command-overloaded` count 1 in `CommandOverloaded.kt`; `: CommandExecutionException(` count 1; `ConflictRetryProperties` count 3 in the enhancer. Test counts above exceed the 4 and 6 minimums.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Spring Boot was not on the compile classpath of `:command-service`**
- **Found during:** Task 1 (ConflictRetryProperties)
- **Issue:** the plan states Spring Boot is on the main classpath through the starter, but the Axoniq starter exposes it at runtime only (the build file says so), so `@ConfigurationProperties` did not resolve.
- **Fix:** added `spring-boot = { module = "org.springframework.boot:spring-boot" }` to the version catalog (version from the Spring Boot BOM) and `implementation(libs.spring.boot)` to the module.
- **Files modified:** `gradle/libs.versions.toml`, `backend/command-service/build.gradle.kts`
- **Committed in:** `af893a6`

**2. [Rule 1 - Bug] Default random generator captured a `ThreadLocalRandom` once**
- **Found during:** Task 1 (GREEN)
- **Issue:** the plan's signature defaults to `ThreadLocalRandom.current()`, which is evaluated on the building thread while the retries run on executor threads; a `ThreadLocalRandom` must not be shared across threads.
- **Fix:** an internal `CurrentThreadRandom` `RandomGenerator` that resolves `ThreadLocalRandom.current()` on every draw, used as the default of the policy and of `conflictRetryScheduler`.
- **Files modified:** `FullJitterRetryPolicy.kt`, `ConflictRetry.kt`
- **Committed in:** `05a2f63`

**3. [Rule 2 - Missing critical] Overload details needed a proven JSON round trip**
- **Found during:** Task 2
- **Issue:** `CommandOverloaded` has a constant `code` property outside the constructor and crosses the Axon Server hop as JSON; reading it back is not covered by any test of the plan.
- **Fix:** `@JsonIgnoreProperties(ignoreUnknown = true)` on the class and `CommandOverloadedJsonTest` in `:serialization-jackson`.
- **Files modified:** `CommandOverloaded.kt`, `CommandOverloadedJsonTest.kt` (new)
- **Committed in:** `1f18b28`, `a3d686b`

**4. [Rule 1 - Bug] Acceptance grep for the exception supertype did not survive ktfmt**
- **Found during:** Task 2 (acceptance criteria)
- **Issue:** ktfmt put `CommandExecutionException(` on its own line, so the criterion's pattern `: CommandExecutionException\(` counted 0 although the code was right.
- **Fix:** declared the constructor parameters one per line so the header reads `) : CommandExecutionException(...)`, with the message in a private helper.
- **Files modified:** `CommandOverloadedException.kt`
- **Committed in:** `de97ea2`

---

**Total deviations:** 4 auto-fixed (1 blocking, 2 bugs, 1 missing critical). **Impact on plan:** none on scope or behaviour; the catalog entry is the only change outside the planned files and will probably also be needed by plan 03-10.

## Issues Encountered

- A kotest test that returns a value other than `Unit` (`runBlocking { checkAll ... }` as an expression body) is silently skipped by JUnit; the first RED run counted 6 instead of 7 tests. Fixed with a block body, and the class KDocs of both new test classes state the rule.
- `io.kotest.matchers.longs.shouldBeBetween` is deprecated and `-Werror` rejects it; the `comparables` variant is used.

## Known Stubs

None.

## Threat Flags

None. No new endpoint, auth path or file access; the threat register items T-03-09 (bounded, capped, jittered retries, property-tested delay bound) and T-03-10 (overload message and details hold the attempt count and a code only, asserted by a test) are mitigated. The 40-way and tiny-bound proofs on Axon Server remain plan 03-17.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-10 binds `ConflictRetryProperties` in the Spring shell (it only needs `@EnableConfigurationProperties` or a scan) and passes the bean to `CommandServiceConfigurationEnhancer(retry)`.
- Plan 03-17 proves the defaults against a 40-way race on Axon Server; the overload code `command-overloaded` and its details shape are the contract the BFF of Phase 5 maps to 503 with `Retry-After`.
- `gradle/libs.versions.toml` and `backend/command-service/build.gradle.kts` changed; a parallel plan that edits the same lines (a Spring Boot catalog entry) will conflict textually and should keep one entry.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-26*

## Self-Check: PASSED

All created files exist and every task commit is an ancestor of HEAD (checked after this file was written).
