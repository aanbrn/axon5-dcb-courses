---
last_mapped_commit: 1c205eee30be93ab689c5922e74df1e5a8f84a9e
last_mapped_at: 2026-12-05
---
# Codebase Concerns

**Analysis Date:** 2026-12-05

Open items that are tracked elsewhere are only cross-referenced here. See `.planning/STATE.md` ("Blockers/Concerns"), `.planning/todos/pending/*.md` (16 items) and the upstream records `UP-0001` to `UP-0021` under `docs/upstream/`. The sections below are findings from the code itself.

No `TODO`, `FIXME`, `HACK` or `XXX` markers exist in `backend/**`, `tooling/**`, `build-logic/src/**`, `scripts/**`, `.github/**` or `compose*.yaml`. Workarounds are marked with `// UPSTREAM: UP-NNNN` comments instead (ADR-0013, `docs/adr/0013-upstream-records-and-workaround-markers.md`), and the `checkUpstreamRecords` gate ties each marker to its record. Find all of them with `grep -rn "UPSTREAM: UP-" backend build-logic .github .env.example`.

## Tech Debt

**Upstream workarounds in the command service's production wiring:**
- Issue: Main code carries workarounds for eight Axon Framework gaps:
  - UP-0001: decision capture decorates the `@Internal` `EventStorageEngine`.
  - UP-0002: the cause chain is unwrapped by hand, because `ConflictDiagnosingEventStorageEngine` misses the `CompletionException`.
  - UP-0003: the retry runs on the handling side, because remote conflicts lose their type.
  - UP-0004: `KotlinTagResolver` replaces the default resolver for Kotlin value classes.
  - UP-0005: entities are registered with a `UUID` id type instead of the value class.
  - UP-0014: every decision model uses a `@ForcedEntityCreator`.
  - UP-0015: the conflicting event is read again with back-off.
  - UP-0018 and UP-0021: the project's own `ConflictRetryingCommandBus` replaces Axon's `RetryingCommandBus`, and `CommandOverloadedException` extends the base class of `CommandExecutionException`.
- Files:
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:92,115,144-147`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:49`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:65,195,229`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:35,92,165`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt:29-30`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/*/*Slice.kt` (the UP-0014 and UP-0005 markers)
  - `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt:30`
- Impact: An Axon upgrade can silently change three things without a compile error: decorator orders, exception wrapping, or the `@Internal` SPI. For example, `CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10` (`ConflictRetry.kt:36`) assumes the distributed command bus sits at `Int.MIN_VALUE + 50`.
- Fix approach: Keep each marker tied to its UP record. Remove a workaround only after the upstream release ships. Keep the integration tests that pin the behaviour as the upgrade gate: `ConditionalAppendIntegrationTest`, `DecisionCaptureIntegrationTest`, `OverloadIntegrationTest`, `SubscribeRaceIntegrationTest` and `AxonServerSerializationIntegrationTest`, all under `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/`. The CI job `upstream-records` (`.github/workflows/ci.yml:565`) flags workarounds that a dependency bump may have made removable.

**The UP-0021 removal re-exposes a second Axon retry defect:**
- Issue: `UP-0021` is `fixed-upstream` for Axon 5.4.3. Its removal step brings back `RetryingCommandBus` with `AsyncRetryScheduler`. In Axon 5.4.2 that scheduler never completes the result when the dispatcher *throws* instead of returning a failed stream. The project's decorator handles a thrown failure through `FutureUtils.runFailing` (`ConflictRetry.kt:136`). Axon's chain does not, and no UP record covers this defect yet.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`, `docs/upstream/0021-stacked-message-stream-lost-callback.md`, `.planning/todos/pending/2026-12-05-investigate-the-second-axon-5-4-2-retry-defect-for-a-up-reco.md`
- Impact: Removing the workaround after the Renovate bump to 5.4.3 can bring back callers that wait forever.
- Fix approach: Reproduce the defect against 5.4.3 before removing the workaround. Record it as its own UP record. Keep `ConflictRetryTest` (thrown-failure case) as the gate.

**Hand-maintained functional-test lane lists:**
- Issue: The TestKit lanes are balanced by a hard-coded list of class names, which was derived from CI runs 271 to 281.
- Files: `build-logic/build.gradle.kts:190-262` (`functionalTestLaneClasses`, `functionalTestLaneTasks`)
- Impact: Lane 4 catches every unlisted class, so no test is skipped. But every new class lands in lane 4, so the balance drifts silently. A renamed or deleted class leaves a dead entry, because only duplicates are rejected (`check(...)` at about line 230) and no check flags a listed name that matches no class.
- Fix approach: Add a check that every listed name resolves to a compiled class in the `functionalTest` output. Rebalance when the `functional-test-results` artifact windows diverge (ADR-0010).

**Empty `contracts-queries` module:**
- Issue: `backend/contracts/queries` holds only `build.gradle.kts` and has no `src/`. It is still included in `settings.gradle.kts`.
- Files: `backend/contracts/queries/build.gradle.kts`, `settings.gradle.kts`
- Impact: Every Kotlin-module task runs for a module with no code: detekt, Dokka, `checkTestFixtures` and the `checkStaleSuppressions*` tasks. The module must not gain `testFixtures` before `main`, or `checkTestFixtures` fails it.
- Fix approach: Put the first query contract into it in Phase 4 (query service).

**Comment lines broken mid-sentence by the formatter:**
- Issue: Two `//` comment blocks were re-wrapped badly, leaving one-word lines.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:124-127` (`after` on its own line), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt:79-81` (`This` on its own line)
- Impact: These are cosmetic, but the code is reference-quality showcase code. ktfmt does not reflow `//` comments, so nothing catches this.
- Fix approach: Re-wrap both blocks by hand to 120 columns.

**Infrastructure code outweighs domain code:**
- Issue: Production Kotlin under `backend/*/src/main` and `tooling/*/src/main` is about 5.6k lines. Of that, the command-service domain and its mechanisms are about 2.5k lines. Against this sit about 13.3k lines in `build-logic/`, about 12.7k lines of shell in `scripts/` and `.github/workflows/`, and 26 ADRs. The largest scripts are `scripts/governance/ask-governed-merge.sh` (1394 lines), `scripts/doctor.sh` (956 lines) and `.github/workflows/ci.yml` (667 lines).
- Impact: Each new phase pays a large maintenance cost before it touches the domain. Large Bash scripts are hard to change safely, even with their `test-*.sh` suites.
- Fix approach: Prefer Kotlin tasks in `build-logic` over new Bash where a Gradle task can do the job. Keep each new governance check paired with a functional test. Do not grow `ask-governed-merge.sh` further: split it by concern first.

**Stale pointers in planning artifacts:**
- Issue: `.planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md` names paths under `tooling/architecture/`, which no longer exists. The code now lives in `backend/architecture-rules/` and `tooling/code-rules/`. Several `.planning/debug/*.md` sessions remain `status: diagnosed` although their fixes have landed, for example `identifiers-not-uuidv7.md` (now `UuidGeneratorIdentifierFactory` plus its `META-INF/services` entry) and `node-binary-resolved-from-daemon-path.md`.
- Impact: Planners following these pointers waste effort.
- Fix approach: Update the todo's `files:` list. Move debug sessions whose fixes have landed to `.planning/debug/resolved/`.

## Known Bugs

**One-off out-of-memory error in `:build-logic:functionalTestLane2`:**
- Symptoms: A local `:build-logic:check` failed once in `TestSuitesFunctionalTest > a failing integration test fails check`, with `StreamCorruptedException` on a TestKit daemon connection. A 331 MB `build-logic/java_pid31748.hprof` appeared, and the rerun passed (`.planning/quick/261205-k9d-reject-testfixtures-consumed-from-produc/261205-k9d-SUMMARY.md:106`).
- Files: `build-logic/build.gradle.kts:239-262` (lane tasks), `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt`, `gradle.properties`
- Evidence: No lane task sets `maxHeapSize`, and fixture builds write no `org.gradle.jvmargs`. TestKit fixture daemons therefore run at the default `-Xmx512m`, while lane 2 runs heavy fixtures that compile Kotlin and run detekt and Dokka in the daemon (`TestSuitesFunctionalTest`, `QualityGatesFunctionalTest`). The cause is not confirmed, and it happened once.
- Trigger: Cannot be reproduced on demand. It happened with four lanes running in parallel locally.
- Workaround: Rerun. Keep the next `.hprof` and identify its JVM (`scripts/ci/dump-java-processes.sh`). If it is a fixture daemon, give `GradleFixture` an explicit heap. If it is the lane JVM, set `maxHeapSize` on the lane tasks.
- Side issue: `*.hprof` is not in `.gitignore`, so a dump under `build-logic/` shows up as an untracked file of hundreds of MB that a broad `git add` would commit.

**Unexplained TestKit hang on CI:**
- Symptoms: Run 282 (PR #60) was cancelled by `timeout-minutes: 30` after more than 29 minutes in `:build-logic:functionalTest`, with no failure logged. The cause is unknown (`.planning/debug/testkit-warm-cache-no-gain.md`, side finding b).
- Files: `.github/workflows/ci.yml:206-360` (`functional-test` job; the lane step has `timeout-minutes: 22` at line 291)
- Workaround: The job now uploads the lanes' binary in-progress results, the daemon logs and process dumps on failure or cancellation (`ci.yml:345-360`). Use them to diagnose the next occurrence.

## Security Considerations

**No Kotlin static security analysis:**
- Risk: CodeQL analyses only `actions`, because its Kotlin extractor finds no sources in this Kotlin 2.4.21 build (UP-0010). No taint or injection analysis runs on Kotlin. Qodana and detekt cover quality, not security dataflow.
- Files: `.github/workflows/codeql.yml:28-45`, `docs/upstream/0010-codeql-kotlin-extractor.md`, `.planning/seeds/SEED-261128-30k-kotlin-sast-and-snyk-decision.md`
- Current mitigation: The services take no external input yet. The BFF in Phase 5 will be the first.
- Recommendations: Close the gap before the BFF exposes REST endpoints (CICD-05, Phase 6, or earlier).

**Axon Server dev mode, without access control, in the default compose stack:**
- Risk: `AXONIQ_AXONSERVER_DEVMODE_ENABLED=true` enables dev-only operations, such as purging the event store. No access control token is configured, and the gRPC port accepts any client.
- Files: `compose/infra.yaml` (service `axonserver`)
- Current mitigation: Ports are bound to loopback only (`127.0.0.1:8024`, `127.0.0.1:8124`). The project is a non-production teaching reference with no authentication in v1 (`.planning/PROJECT.md` "Out of Scope").
- Recommendations: Make loopback binding enforced rather than conventional, for example with a governance check that rejects a `0.0.0.0` or bare-port binding in `compose*.yaml`. Keep the local-only statement in `docs/quick-start.md`.

**Default database passwords in compose:**
- Risk: `POSTGRES_PASSWORD`, `QUERY_SERVICE_DB_PASSWORD` and `AUTOMATION_SERVICE_DB_PASSWORD` fall back to literal defaults.
- Files: `compose/infra.yaml` (service `postgres`), `compose/postgres/init/`
- Current mitigation: The port is bound to loopback (`127.0.0.1:${POSTGRES_PORT:-5432}`), and the values can be overridden through an untracked `.env` (a `.env.example` file is present).
- Recommendations: Acceptable for a local demo. Never reuse these defaults in a deployed profile (Phase 6).

**Axon Server licence window:**
- Risk: Without a Platform token, Axon Server shuts itself down 12 hours after each boot (ADR-0005). An empty token value leaves the server running but not working (UP-0006).
- Files: `compose/infra.yaml` (`AXONIQ_PLATFORM_AUTHENTICATION`), `.env.example:14`, `docs/adr/0005-axon-server-licence-and-platform-token.md`
- Current mitigation: The token is passed only through an optional `env_file`. CI uses short-lived Testcontainers.
- Recommendations: Treat the window as a quick-start constraint. Never commit a token.

**Commands carry no authentication:**
- Risk: Any client that reaches Axon Server can dispatch commands.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt` (no authorisation interceptor)
- Current mitigation: This is out of scope for v1 by decision (AUTH-01 and AUTH-02 are deferred to v2). Only `health` is exposed over HTTP (`backend/command-service/src/main/resources/application.yml`).
- Recommendations: Keep Axon Server unreachable from outside the compose network once the BFF exists.

**CI workflows:** All workflows declare minimal top-level permissions with per-job elevation, actions are SHA-pinned (`.github/workflows/*.yml`), and gitleaks runs as a CLI in the `secrets` job. No concern found.

## Performance Bottlenecks

**Conflict diagnosis sits on the retry's critical path:**
- Problem: Each conflicting append runs `diagnose`. It reads beyond the consistency marker and, while the competing event is not yet readable, repeats the read after up to seven back-off waits (`CONFLICT_READ_DELAYS`, 10 ms to 640 ms, about 1.27 s in total). Only then does the failure reach the retry.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:197-252,256`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:140-159`
- Cause: UP-0015: Axon Server can reject an append before the conflicting event is readable. The diagnostic read is part of the command's future, not separate from it.
- Improvement path: In the worst case, `max-retries: 25` (`application.yml:31`) means 26 attempts, each paying up to 250 ms of jitter plus up to 1.27 s of diagnosis. Measure this with the Gatling scenario in Phase 12. Consider completing the failure first and attaching the conflicting event to the record afterwards, or capping the total diagnosis time per command.

**Every sourced event is turned into text and then thrown away:**
- Problem: `DecisionCaptureEngine.source` calls `describe` for every event a decision sources. For a byte payload, `describe` converts the whole payload to a UTF-8 `String` (`payloadText`) and adds it to `DecisionDraft.sourcedEvents`. `DecisionRecordPublisher` never persists `sourcedEvents` or payloads: the record core only (`DecisionRecordPublisher.kt:52`, `toEvent` at line 191).
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:81-96,265-280,411-422`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt`
- Cause: The draft keeps the full record (`DecisionRecord`) for in-process recorders, such as the test fixture `CollectingDecisionRecorder`.
- Improvement path: A subscription decision sources every subscription of its course and of its student, so this cost grows with history. Record only the type and tags in production, or make payload capture opt-in on the recorder.

**Decision models replay their full history on every command:**
- Problem: `SubscriptionDecision` sources every `StudentSubscribed` and `StudentUnsubscribed` event of the course and of the student, with no snapshot. A hot course with churn grows its stream linearly, and each retry sources it again.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt:141-158`
- Cause: Exact counts are folded from events by design (ADR-0026, `docs/adr/0026-one-narrow-decision-model-per-slice.md`).
- Improvement path: Accept this for the demo scale. If the load test shows it, consider a capacity-relevant summary event or narrower criteria before Phase 10 (waiting list), which adds more events to the course axis.

## Fragile Areas

**The persisted decision-record format comes from Axon's `toString()`:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:85,313-314,340` and `CapturingTransaction.afterCommit` (about line 180), `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt:27-47`
- Why fragile: `sourcingCriteria`, `appendCriteria`, `knowledgeMarker`, `appendMarker` and `markerAfterCommit` are stored in the `DecisionRecorded` event as `EventCriteria.toString()` and `ConsistencyMarker.toString()`. Axon does not version these strings. The golden file for the event (`DecisionRecorded-v1.json`) uses idealised values (`"marker-41"`, `"tag(course=...) OR tag(student=...)"`), and the integration tests check only non-null values or `shouldContain` (`DecisionRecordIntegrationTest.kt:141-144`). An Axon upgrade can change the stored text silently, and the Phase 11 teaching UI will display or parse these fields.
- Safe modification: Before Phase 11 consumes the fields, render criteria and markers with project code into a documented form (for example the global index as a number and criteria as a structured list), and pin that form in a golden test against a real Axon Server.

**Two Jackson mapper paths:**
- Files: `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt:127-128` (`coursesJsonMapper()`), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:89-91`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt` (`coursesJsonModule` bean), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt:24-29`
- Why fragile: Plain-Java wiring and the tests use `coursesJsonMapper()` (Kotlin module plus `CoursesJsonModule`). The Spring application uses Boot's mapper with the `CoursesJsonModule` bean. The command fingerprint always uses a copy of `coursesJsonMapper()`, both for typed payloads and for bytes written by Boot's mapper. Any `spring.jackson.*` property, or a Boot default that differs (null inclusion, for example), would make the two paths serialise differently. Typed and byte payloads would then fingerprint differently, and an honest resend would be rejected as `idempotency-key-reused`.
- Safe modification: Never set `spring.jackson.*` in a service. Add a component test that serialises each command and event with both Boot's mapper and `coursesJsonMapper()` and asserts byte-equal output and equal fingerprints.
- Test coverage: No test compares the two mappers.

**Retry executor shutdown:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:174-217`
- Why fragile: After `shutdown`, a new retry is rejected, and the caller gets a `RejectedExecutionException` (`ConflictRetry.kt:152-157`). After `SHUTDOWN_WAIT_SECONDS = 10`, `shutdownNow` drops pending retries, and their callers never complete (stated in the KDoc). The pool size is a fixed `THREADS = 4` and cannot be configured through `ConflictRetryProperties`.
- Safe modification: Keep the executor's shutdown at `Phase.EXTERNAL_CONNECTIONS`. When `shutdownNow` drops tasks, complete their futures exceptionally instead of leaving them pending. To change the pool size, expose it through `ConflictRetryProperties`.
- Test coverage: `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/ConflictRetryExecutorTest.kt` covers `close`. No test covers a retry scheduled during shutdown or tasks dropped after the timeout.

**Restoring idempotent outcomes by reflection:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt:23-29,66-101`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt:108-131`
- Why fragile: Replayed results are built with kotlin-reflect from the sealed result type. The type must have exactly one `object` success and one case whose only parameter is a `RejectionCode`. A result type whose success carries a payload, such as a created ID, fails at runtime on the first resend, not at compile time. `STATE_CHANGING_COMMANDS` is a hand-maintained list.
- Safe modification: When you add a command, add it to `STATE_CHANGING_COMMANDS` and keep its result shape. `CommandOutcomesTest` fails when a contracts command is missing from the list or has the wrong shape.

**Gate guard by task name in CI:**
- Files: `.github/workflows/ci.yml:90-104`, `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:72,142`
- Why fragile: CI names `checkDependencyLicences checkStaleSuppressions checkTestFixtures` so that a lost gate fails with task-not-found. If no project has the exact name, Gradle falls back to camel-case abbreviation matching. `checkStaleSuppressions` is a prefix of the per-source-set tasks `checkStaleSuppressions$suffix` (Main, Test, TestFixtures, ComponentTest, IntegrationTest, ArchitectureTest). If the aggregate disappeared, the name would be ambiguous rather than not found. If exactly one such task remained, Gradle would silently run it alone. The guard also catches only a gate removed from every module: a gate removed from one module goes unnoticed.
- Safe modification: Add a root task that fails when a Kotlin module lacks any of the three gates, or rename the per-source-set tasks so that they do not extend the aggregate's name. Then correct the `ci.yml` comment, which promises task-not-found.
- Test coverage: No test asserts that each Kotlin module registers the three gates.

**The shared Axon Server in integration tests is never purged:**
- Files: `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt`, `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ConditionalAppendIntegrationTest.kt:59,78-79`
- Why fragile: Isolation between tests relies on fresh IDs. Course names are global criteria (the `COURSE_NAME` tag, `CreateCourseSlice.kt:81`). `ConditionalAppendIntegrationTest` seeds fixed names (`"Event Modeling"`, `"Aggregates"`) straight into the store, while other tests use `uniqueName()`. With local reuse on (`testcontainers.reuse.enable=true`), a future test that creates a course with one of those fixed names is rejected as `COURSE_NAME_TAKEN`.
- Safe modification: Always derive course names from a fresh ID in tests, the way `uniqueName()` does in `DecisionCaptureIntegrationTest.kt:174`, seeded events included.

**The `@Internal` storage SPI:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`, `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/AppendBarrier.kt`
- Why fragile: Both decorate `EventStorageEngine` and `AppendTransaction`, which Axon marks `@Internal`. Every overload that sources or appends must be overridden explicitly, because Kotlin delegation does not forward Java default methods (`DecisionCaptureEngine.kt:106,145-149`). A new overload in an Axon release would bypass capture unseen.
- Safe modification: After every Axon bump, compare the `EventStorageEngine` method list with the overrides. `DecisionCaptureIntegrationTest` is the gate. Per-slice stamping is the documented fallback (ADR-0006).

## Scaling Limits

**Conflict retries on hot keys:**
- Current capacity: `SubscribeRaceIntegrationTest` proves 40 contenders for 10 seats and one student racing for 4 courses. `OverloadIntegrationTest` proves typed overloads at a retry bound of one.
- Limit: Every retry sources the full criteria stream again and, on conflict, runs the diagnostic reads. Under sustained contention, the bound of 25 retries turns into `CommandOverloaded`.
- Scaling path: Find the knee with the Gatling load scenario (`performance.scenarios`, `docs/performance.md`, Phase 12), then tune `courses.command.retry.*`.

**Decision records double the event store:**
- Current capacity: Every command attempt, conflicts and rejections included, appends a `DecisionRecorded` event to the same DCB context as the domain events (`DecisionRecordPublisher.kt:144`). Nothing removes or archives them.
- Limit: The store grows by at least one diagnostic event per attempt. The publisher queue holds 10,000 records (`DEFAULT_CAPACITY`) and drops the rest with a warning every 1,000 drops.
- Scaling path: Phase 4 projections must filter the diagnostics namespace (`DiagnosticsIsolationArchitectureTest` guards the criteria). For longer runs, consider a separate Axon Server context for diagnostics.

**Attempt numbering is in memory per instance:**
- Current capacity: `AttemptCounter` keeps up to 10,000 commands that conflicted (`DecisionCaptureEngine.kt:373-407`).
- Limit: A restart, or more than 10,000 concurrently conflicting commands, resets the numbering, and a retry is then recorded as attempt 1. This affects only the diagnostic records.
- Scaling path: Accept this for the demo scale.

## Dependencies at Risk

**Pre-release static analysis tools:**
- Risk: detekt `2.0.0-alpha.6` and Konsist `1.0.0-beta.1` (`gradle/libs.versions.toml:8,25`) are pre-releases. detekt also has open gaps: it does not apply compiler plugins to Gradle `Action` lambdas (UP-0016) and does not resolve precompiled script plugins (UP-0017).
- Impact: A breaking alpha or beta change can block the build. Every Kotlin compilation runs detekt with type resolution.
- Migration plan: Pin and let Renovate bump with its cooldown. The fallback is `allWarningsAsErrors` plus ktfmt plus Konsist rules (STACK research).

**Axoniq commercial components:**
- Risk: Axon Server and `axoniq-spring-boot-starter` / `axon-server-connector` (`io.axoniq.framework`) are under Axoniq licence terms (ADR-0005, `governance/dependency-licences.json`).
- Impact: The licence model limits use beyond dev, CI and demos. A change in licence terms could break the quick start.
- Migration plan: Revisit ADR-0005 when Axoniq changes the unregistered window or the licence model.

**Axon Framework 5.4.x and Spring Boot 4.1.3 pairing:**
- Risk: Axon builds against Boot 3.5 and only tests against Boot 4. Boot 4.1.0 is known to break Axon handler registration.
- Impact: A Boot bump can break Axon wiring at runtime.
- Migration plan: Bump Boot and Axon only together with the full integration suite. Move to Boot 4.2.x only after 4.2.1 and an Axon compatibility check.

## Missing Critical Features

**Read side, BFF, UI and runtime are not built yet:**
- Problem: `backend/` holds only `command-service`. There is no query service, automation service, BFF or frontend. `compose/infra.yaml` starts only Axon Server and PostgreSQL, with no service images.
- Blocks: End-to-end demos, live queries and the teaching UI (Phases 4 to 11, `.planning/ROADMAP.md`).

**Decision-record publisher metrics are not exported:**
- Problem: `publishedCount()`, `droppedCount()` and `failedCount()` (`DecisionRecordPublisher.kt:103-109`) have no production caller, and no Micrometer dependency exists yet. Drops show up only as a log line every 1,000 records.
- Blocks: Seeing journal loss under overload. Phase 12 (observability) should export these as meters.

## Test Coverage Gaps

**Unsubscription racing a subscription:**
- What's not tested: An unsubscription racing a subscription for the seat it frees, and an unsubscription racing a resubscription of the same pair.
- Files: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt:103` (covers only non-overlapping pairs), `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt:114,138` (subscriptions only)
- Risk: The seat count after an unsubscription could drift unnoticed under concurrency.
- Priority: Medium

**Equivalence of the Spring mapper and the project mapper:**
- What's not tested: That Boot's Jackson mapper with `CoursesJsonModule` writes the same bytes and gives the same fingerprints as `coursesJsonMapper()` (see Fragile Areas).
- Files: `backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt`
- Risk: A Boot default change or a `spring.jackson.*` property breaks idempotent resends silently.
- Priority: Medium

**Real format of the decision-record criteria and markers:**
- What's not tested: The exact text of the criteria and marker fields as Axon Server produces it (see Fragile Areas).
- Files: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt`, `backend/serialization-jackson/src/test/resources/golden/events/DecisionRecorded-v1.json`
- Risk: An Axon upgrade changes the persisted diagnostics without any test failing.
- Priority: Medium (High once Phase 11 reads these fields)

**Gate presence per module:**
- What's not tested: That every Kotlin module registers `checkTestFixtures`, `checkStaleSuppressions` and `checkDependencyLicences`.
- Files: `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, `.github/workflows/ci.yml:101-104`
- Risk: A module that stops applying the convention loses all three gates silently.
- Priority: Medium

**Retry shutdown paths:**
- What's not tested: A retry scheduled while the executor shuts down, and futures that hang after `shutdownNow`.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:192-207`, `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/ConflictRetryExecutorTest.kt`
- Risk: Callers hang during an application stop.
- Priority: Low

**Cyclic cause chains:**
- What's not tested: `isConflict` (`ConflictRetry.kt:197-198`), `causeClasses` (`ConflictRetry.kt:191-194`) and `causeChain()` (`DecisionCaptureEngine.kt:409`) walk `generateSequence(failure) { it.cause }` with no cycle guard. A cause cycle of two exceptions (`Throwable` prevents only a self-cycle) would loop forever on the handling thread.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`
- Risk: Unlikely, but the result would be a hang rather than an error.
- Priority: Low

---

*Concerns audit: 2026-12-05*
