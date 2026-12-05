---
last_mapped_commit: eff94c57e3a97c22c38c71ca396bbe7d315c776b
last_mapped_at: 2026-12-05
---
# Codebase Concerns

**Analysis Date:** 2026-12-05

Known open items are tracked elsewhere and only cross-referenced here: `.planning/STATE.md` (Blockers/Concerns: unlicensed Axon Server behaviour, the `@Internal` `EventStorageEngine` SPI, `EventCriteria` expressiveness for Phases 8/10, the optional `qodana.yml` hardening), `.planning/todos/pending/*.md` (14 items, e.g. `2026-11-28-find-a-minimal-reproduction-for-up-0015.md`, `2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md`) and the upstream records `UP-0001`..`UP-0020` under `docs/upstream/`. The sections below are findings from the code itself.

No `TODO`, `FIXME`, `HACK` or `XXX` markers exist in `backend/**`, `build-logic/src/**`, `scripts/**`, `.github/**` or `compose.yaml` (the only `XXX` hits are `mktemp` templates). Workarounds are marked with `// UPSTREAM: UP-NNNN` instead; there are seven in main code.

## Tech Debt

**Upstream workarounds in the command service (UPSTREAM markers):**
- Issue: Production wiring depends on five workarounds for Axon Framework gaps: Kotlin value-class tag resolution (UP-0004), decorating the `@Internal` `EventStorageEngine` for decision capture (UP-0001), handling-side conflict retry because remote conflicts lose their type (UP-0003), manual cause-chain unwrapping (UP-0002), retrying reads beyond the marker (UP-0015), and forced entity creators (UP-0014).
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:49`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:91,114,143`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:31,80`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt` (`diagnose`, `firstEventOf`), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt:68`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentSlice.kt:59`, `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt:30`
- Impact: Every Axon minor upgrade can change decorator orders (`CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10` relies on the distributed bus sitting at `Int.MIN_VALUE + 50`), exception wrapping or the `@Internal` SPI without a compile error.
- Fix approach: Keep each marker tied to its UP record; remove a workaround only after the upstream release ships, and keep the integration tests that pin the behaviour (`ConditionalAppendIntegrationTest`, `OverloadIntegrationTest`, `DecisionCaptureIntegrationTest`) as the upgrade gate.

**Hand-maintained functional-test lane lists:**
- Issue: The TestKit lanes are balanced by a hard-coded list of class names, derived from CI runs 271 to 281.
- Files: `build-logic/build.gradle.kts:198-227`
- Impact: Lane 4 catches unlisted classes, so nothing is skipped, but every new class lands in lane 4 and the balance drifts silently; a renamed class leaves a dead entry (no check rejects a listed name that matches no class).
- Fix approach: Add a check that every listed name resolves to a compiled class in `functionalTest` output, and rebalance when the `functional-test-results` windows diverge (ADR-0010).

**Empty `contracts-queries` module:**
- Issue: `backend/contracts/queries` has only `build.gradle.kts` and no `src/`.
- Files: `backend/contracts/queries/build.gradle.kts`
- Impact: Every Kotlin-module task (detekt, Dokka, `checkTestFixtures`, `checkStaleSuppressions*`) runs for a module with no code; harmless now, but it must not gain `testFixtures` before `main` (the `checkTestFixtures` empty-main flag would fail it).
- Fix approach: Populate it with the first query contract (query-service phase) or drop it until then.

## Known Bugs

**One-off OOM in `:build-logic:functionalTestLane2`:**
- Symptoms: A local `:build-logic:check` failed once in `TestSuitesFunctionalTest > a failing integration test fails check` with `StreamCorruptedException` on a TestKit daemon connection; a 331 MB `build-logic/java_pid31748.hprof` appeared. The rerun passed (recorded in `.planning/quick/261205-k9d-reject-testfixtures-consumed-from-produc/261205-k9d-SUMMARY.md:106`).
- Files: `build-logic/build.gradle.kts:239-262` (lane tasks), `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt:150-166` (runner), `gradle.properties`
- Evidence: No lane task sets `maxHeapSize`, so each lane JVM runs at Gradle's 512 MiB test default. Fixture builds write no `org.gradle.jvmargs` (only `ExecutableOnPathFunctionalTest.kt:33` does), so the TestKit fixture daemons run at TestKit's default `-Xmx512m -XX:MaxMetaspaceSize=384m`. The ADR-0010 amendments measured Metaspace (peak 295 MB of 384) but never heap. A `StreamCorruptedException` on the daemon connection plus a heap dump of about 330 MB is consistent with a 512 MiB fixture daemon dying of heap exhaustion while lane 2 runs its heaviest fixtures (`TestSuitesFunctionalTest`, `QualityGatesFunctionalTest`, which compile Kotlin and run detekt/Dokka inside the daemon). Lane 2 holds four of the largest classes. Cause not confirmed; one occurrence.
- Trigger: Not reproducible on demand; four lanes in parallel locally with daemons at 512 MiB each.
- Workaround: Rerun. Diagnose by keeping the next `.hprof` (check which `java` command line it came from via `scripts/ci/dump-java-processes.sh` output) and, if it is a fixture daemon, give `GradleFixture` a `gradle.properties` with an explicit heap; if it is the lane JVM, set `maxHeapSize` on the lane tasks.
- Side issue: `*.hprof` is not in `.gitignore`, so a dump under `build-logic/` shows up as an untracked file that a broad `git add` would commit (hundreds of MB).

## Security Considerations

**Axon Server dev mode in the default compose stack:**
- Risk: `AXONIQ_AXONSERVER_DEVMODE_ENABLED=true` enables dev-only operations (event store purge) on the stack that `docker compose up` starts.
- Files: `compose/infra.yaml` (service `axonserver`)
- Current mitigation: Ports bound to `127.0.0.1` only (`127.0.0.1:8024`, `127.0.0.1:8124`); no access control configured.
- Recommendations: Keep loopback binding mandatory (a governance or compose check that rejects `0.0.0.0` bindings would make it enforced, not conventional); document that the stack is local-only.

**Default database passwords in compose:**
- Risk: `POSTGRES_PASSWORD` and the per-service passwords fall back to literals (`postgres-dev`, `query-service-dev`, `automation-service-dev`).
- Files: `compose/infra.yaml` (service `postgres`)
- Current mitigation: Loopback port binding `127.0.0.1:${POSTGRES_PORT:-5432}`; overridable via an untracked `.env`.
- Recommendations: Acceptable for a local demo; never reuse these defaults in any deployed profile.

**Decision records copy failure text into an event:**
- Risk: `DecisionDraft.outcomeOf` stores `"${error.javaClass.simpleName}: ${error.message}"` for any non-conflict failure in a `DecisionRecorded` event, which is persisted in the event store.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt` (`outcomeOf`)
- Current mitigation: Commands carry no secrets today.
- Recommendations: Keep exception messages free of payload data, or truncate/whitelist what reaches the record once commands carry personal data.

**CI workflows:** All workflows declare `permissions: {}` at top level with per-job elevation, and actions are SHA-pinned (`.github/workflows/*.yml`); `scripts/ci/retry-on-rate-limit.sh` prints a fixed announcement so log text cannot inject workflow commands. No concern found.

## Performance Bottlenecks

**Conflict diagnosis delays the retry path:**
- Problem: Each conflicted append runs `diagnose`, which re-reads beyond the consistency marker with up to seven back-off reads (`CONFLICT_READ_DELAYS` 10..640 ms, about 1.27 s in total) before the failure propagates to the retry scheduler.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt` (`diagnose`, `firstEventOf`, `CONFLICT_READ_DELAYS`), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`
- Cause: UP-0015 (Axon Server can reject before the conflicting event is readable). The diagnostic read is on the critical path of the command, not off it.
- Improvement path: Under heavy contention with `max-retries: 25` (`backend/command-service/src/main/resources/application.yml`) the worst case is 26 attempts each paying jitter (cap 250 ms) plus up to 1.27 s of diagnosis. Measure with the Gatling scenario; consider recording the conflicting event asynchronously or capping total diagnosis time per command.

**Decision records grow with the sourced stream:**
- Problem: `DecisionDraft.sourcedEvents` captures a description of every sourced event, and the whole list goes into the `DecisionRecorded` payload.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt` (`source`, `DecisionDraft`), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt`
- Cause: A subscription decision sources every subscription of the course and of the student; payload size grows linearly with history, and every retry attempt writes another record.
- Improvement path: Cap or summarise `sourcedEvents` (count plus last N) before the course and waiting-list phases make streams long.

## Fragile Areas

**CI gate guard by task name (verified against Gradle task selection):**
- Files: `.github/workflows/ci.yml:91-104`
- Why fragile: The CI names `checkDependencyLicences checkStaleSuppressions checkTestFixtures` so that a lost gate fails with task-not-found. Gradle resolves an unqualified name in two steps: exact name across all projects first, then camel-case abbreviation (`NameMatcher`, prefix match per camel-case word) if no project has the exact name; a unique abbreviation match is selected, several are an ambiguity error. Verified with `./gradlew tasks --all`:
  - `checkStaleSuppressions` is a prefix of existing per-source-set tasks `checkStaleSuppressionsMain`, `...Test`, `...TestFixtures`, `...ComponentTest`, `...IntegrationTest`, `...ArchitectureTest`. If the aggregate disappeared while these stay, the name would not be "not found": it would be ambiguous (build still fails, with a misleading message). If refactoring left exactly one such task name, Gradle would silently run that one and the guard would pass.
  - `checkTestFixtures` and `checkDependencyLicences` currently have no prefix-extended siblings (`checkStaleSuppressionsTestFixtures` does not match the pattern, because `Stale` breaks the camel-case sequence), so for them the guard behaves as documented.
  - The guard only detects removal from all modules: if any one project still registers the exact name, Gradle runs it there and silently skips modules that lost it.
- Safe modification: Prefer a qualified or explicit assertion (for example a root task that fails when a Kotlin module lacks the gate, or `--no-abbreviation`-style protection by naming per-source-set tasks so they do not extend the aggregate name, such as `staleSuppressionsMain`). Update the `ci.yml` comment, which states that a missing gate yields task-not-found.
- Test coverage: No test asserts that each Kotlin module registers the three gates.

**Retry executor shutdown:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:162-212`
- Why fragile: After `shutdown`, a new retry is rejected (`RejectedExecutionException` reaches the caller as a non-conflict failure), and after `SHUTDOWN_WAIT_SECONDS = 10` `shutdownNow` drops pending retries, whose callers then never complete (documented in KDoc). Pool size is a fixed `THREADS = 4`, not configurable via `ConflictRetryProperties`.
- Safe modification: Keep shutdown ordering at `Phase.EXTERNAL_CONNECTIONS`; if changing the pool, expose it through `ConflictRetryProperties` and cover shutdown with a component test.
- Test coverage: `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/ConflictRetryExecutorTest.kt` covers close; no test covers a retry scheduled during shutdown.

**Idempotency interceptor reflection contract:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt`
- Why fragile: Replayed results are built by kotlin-reflect from the sealed result type (exactly one `object` success and one case with a single `RejectionCode` parameter); a result type with a payload-carrying success (for example a created ID) fails at runtime on the first duplicate, not at compile time. `STATE_CHANGING_COMMANDS` is a hand-maintained list.
- Safe modification: When adding a command, add it to `STATE_CHANGING_COMMANDS` and keep its result shape; `CommandOutcomesTest` validates the shapes of listed commands only.

## Scaling Limits

**Conflict retries on hot keys:**
- Current capacity: `SubscribeRaceIntegrationTest` proves 40 contenders for 10 seats and 1 student racing for 4 courses.
- Limit: Every retry re-sources the full criteria stream and, on conflict, runs the diagnostic reads above; with 25 retries the bound turns into `CommandOverloaded` under sustained contention (`OverloadIntegrationTest`).
- Scaling path: Gatling load scenario (`performance.scenarios`) to find the knee; tune `courses.command.retry.*`.

## Dependencies at Risk

**Axon `@Internal` and pre-release tooling:** Covered in `.planning/STATE.md` (UP-0001) and the stack notes (detekt 2.0.0-alpha). Not repeated.

## Missing Critical Features

Not applicable at this stage beyond the roadmap (query, automation and BFF services are not yet built: `backend/` holds only `command-service`).

## Test Coverage Gaps

**Unique course-name race:**
- What's not tested: Concurrent `CreateCourse` with different course IDs and the same normalised name. `IdempotencyIntegrationTest` covers one ID with ten names; `CreateCourseTest` covers the name rule only sequentially.
- Files: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt:117`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt` (`criteria` with the `COURSE_NAME` tag)
- Risk: The unique-name invariant against Axon Server is the core DCB showcase and is unproven under concurrency.
- Priority: High

**Unsubscribe/subscribe interleaving:**
- What's not tested: Concurrent unsubscribe and resubscribe of the same pair, or unsubscribe racing a subscription for the freed seat.
- Files: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt:103` (covers only non-overlapping pairs)
- Risk: Capacity counting after unsubscription could drift unnoticed.
- Priority: Medium

**Cyclic or deep cause chains:**
- What's not tested: `isConflict` (`ConflictRetry.kt:128`) and `causeChain()` in `DecisionCaptureEngine.kt` walk `generateSequence(failure) { it.cause }` with no cycle guard; a two-element cause cycle would loop forever on the command thread.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:128`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`
- Risk: Low probability, but a hang rather than an error.
- Priority: Low

**Gate presence per module:**
- What's not tested: That every Kotlin module registers `checkTestFixtures`, `checkStaleSuppressions` and `checkDependencyLicences` (see Fragile Areas).
- Files: `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, `.github/workflows/ci.yml:102-104`
- Risk: A module that stops applying the convention loses all three gates silently.
- Priority: Medium

---

*Concerns audit: 2026-12-05*
