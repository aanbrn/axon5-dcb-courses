---
last_mapped_commit: 941832b53cfbe23a80e6d06c96f446352e1c609a
last_mapped_at: 2026-12-06
---
# Codebase Concerns

**Analysis Date:** 2026-12-06

Items already tracked elsewhere appear here only as cross-references. The trackers are `.planning/STATE.md` ("Blockers/Concerns"), `.planning/todos/pending/*.md` (16 items) and the upstream records `UP-0001` to `UP-0021` in `docs/upstream/`. Everything below is a finding from the code itself.

`backend/**`, `tooling/**`, `build-logic/src/**`, `scripts/**`, `.github/**` and `compose/**` contain no `TODO`, `FIXME`, `HACK` or `XXX` markers. The only `XXX` matches are `mktemp` templates. Workarounds carry a `// UPSTREAM: UP-NNNN` comment instead (ADR-0013, `docs/adr/0013-upstream-records-and-workaround-markers.md`). The `checkUpstreamRecords` gate ties each marker to its record. To list every marker, run `git grep -n "UPSTREAM: UP-" -- ':!.planning' ':!.claude' ':!docs'`.

## Tech Debt

**The Axon Framework version is held at 5.4.1, and Phase 4 needs fixes that only 5.4.2 has:**
- Issue: `gradle/libs.versions.toml:17-19` pins `axon = "5.4.1"` (marker `UP-0021`). A Renovate rule in `renovate.json5:349-359` skips 5.4.2. Both follow ADR-0027 (`docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md`). One key sets both the Axon Framework BOM and the Axoniq Framework BOM, so the connector, the starter, `axoniq-testcontainer` and `axon-kotlin` all resolve to 5.4.1. Phase 4, the current phase (`.planning/STATE.md`), adds event processors, a token store and subscription queries. Version 5.4.1 lacks the 5.4.2 fixes for exactly those components:
  - #5233: the pooled streaming coordinator can lose a wake-up.
  - #5272: token claims are extended in time.
  - #5270: token store operations need a processing context.
  - #5229: subscription queries lose update counts and trace context.
- Files: `gradle/libs.versions.toml`, `renovate.json5`, `docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md`, `docs/upstream/0021-stacked-message-stream-lost-callback.md`
- Impact: Projections or subscription queries built on 5.4.1 can show the stalls and token defects that 5.4.2 fixed. A projection that stalls in a test looks like a bug in the project's own code. ADR-0027 itself says a plan that uses these components must revisit the pin.
- Fix approach: Check first whether Axon Framework 5.4.3 (containing #5330 or #5322) is on Maven Central. If it is, take the Renovate PR and follow the removal steps of UP-0021 and the revisit steps of ADR-0027. If it is not, the Phase 4 plan states which of #5233, #5272, #5270 and #5229 it depends on and adds a test that pins each one. Examples are a processor that catches up after idle time, and token claims of segments that stay idle.

**Two workarounds stand for one defect until 5.4.3:**
- Issue: The 5.4.1 pin already removes the stream defect of UP-0021. The project's `ConflictRetryingCommandBus` still replaces Axon's `RetryingCommandBus` anyway. Its KDoc and markers explain it in terms of "Axon 5.4.2", which is not the version on the classpath. The upstream records of UP-0001 to UP-0005, UP-0014, UP-0018, UP-0020 and UP-0021 all state `product-version: "5.4.2"`. ADR-0027 records that they were not re-observed one by one on 5.4.1.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:81-92`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:62-67,144-147`, `docs/upstream/00*.md` (front matter)
- Impact: Readers misread which version the comments describe. A workaround can stay in place for a defect that does not exist on the pinned version, or one can be missing for a defect that exists only there.
- Fix approach: Keep both until 5.4.3, as ADR-0027 decides. When the pin lifts, follow UP-0021's removal steps in a single PR. Until then, do not add a new workaround justified by a 5.4.2 observation without reproducing it on 5.4.1.

**Upstream workarounds in the command service's production wiring:**
- Issue: The main code carries workarounds for eight Axon gaps:
  - UP-0001: decision capture decorates the `@Internal` `EventStorageEngine`.
  - UP-0002: the cause chain is unwrapped by hand, because `ConflictDiagnosingEventStorageEngine` misses the `CompletionException`.
  - UP-0003: the retry runs on the handling side, because remote conflicts lose their type.
  - UP-0004: `KotlinTagResolver` replaces the default resolver for Kotlin value classes.
  - UP-0005: entities are registered with a `UUID` id type instead of the value class.
  - UP-0014: every decision model uses a forced entity creator.
  - UP-0015: the conflicting event is read again with back-off.
  - UP-0018 and UP-0021: the project's own `ConflictRetryingCommandBus` and a `CommandOverloadedException` that extends the base class of `CommandExecutionException`.
- Files:
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:92,115,144-147`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:49`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:65,195,229`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:35,92,165`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt:29-30`
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/*/*Slice.kt` (UP-0014 and UP-0005 markers)
  - `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt:30`
- Impact: An Axon upgrade can change decorator orders, exception wrapping or the `@Internal` SPI without a compile error. For example, `CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10` (`ConflictRetry.kt:36`) assumes that the distributed command bus sits at `Int.MIN_VALUE + 50`.
- Fix approach: Keep each marker tied to its UP record. Remove a workaround only after the upstream release ships. The upgrade gate is the integration tests that pin the behaviour, all under `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/`:
  - `ConditionalAppendIntegrationTest`
  - `DecisionCaptureIntegrationTest`
  - `OverloadIntegrationTest`
  - `SubscribeRaceIntegrationTest`
  - `AxonServerSerializationIntegrationTest`

  The CI job `upstream-records` (`.github/workflows/ci.yml:565`) flags workarounds that a dependency bump may have made removable.

**Removing UP-0021 brings back a second Axon retry defect:**
- Issue: UP-0021's removal step restores `RetryingCommandBus` with `AsyncRetryScheduler`. In Axon 5.4.2, that scheduler never completes the result when the dispatcher *throws* instead of returning a failed stream. The project's decorator treats a thrown failure like a returned one through `FutureUtils.runFailing` (`ConflictRetry.kt:136`). Axon's chain does not, and no UP record covers this defect yet.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`, `docs/upstream/0021-stacked-message-stream-lost-callback.md` (step 3 of "How to verify removal"), `.planning/todos/completed/2026-12-05-investigate-the-second-axon-5-4-2-retry-defect-for-a-up-reco.md`
- Impact: If the workaround is removed after the Renovate bump to 5.4.3, callers can again wait forever.
- Fix approach: Reproduce the defect against 5.4.3 before removing the workaround, and record it as its own UP record. The case "a conflict that the bus throws instead of returning is retried like a returned one" (`backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt:147`) stays as the gate.

**Hand-maintained functional-test lane lists:**
- Issue: The TestKit lanes are balanced by a hard-coded list of class names, which was derived from CI runs 271 to 281.
- Files: `build-logic/build.gradle.kts:190-269` (`functionalTestLaneClasses`, `functionalTestLaneTasks`)
- Impact: Lane 4 runs every unlisted class, so no test is skipped. The balance still drifts silently, because every new class lands in lane 4. A renamed or deleted class leaves a dead entry: the `check(...)` at line 231 rejects only duplicates, and nothing flags a listed name that matches no class.
- Fix approach: Add a check that every listed name resolves to a compiled class in the `functionalTest` output. Rebalance when the windows in the `functional-test-results` artifact diverge (ADR-0010).

**Empty `contracts-queries` module:**
- Issue: `backend/contracts/queries` holds only `build.gradle.kts` and has no `src/`. `settings.gradle.kts:23,38` still includes it.
- Files: `backend/contracts/queries/build.gradle.kts`, `settings.gradle.kts`
- Impact: Every Kotlin-module task runs for a module with no code. That covers detekt, Dokka, `checkTestFixtures` and `checkStaleSuppressions*`. The module must not gain `testFixtures` before `main`, or `checkTestFixtures` fails it.
- Fix approach: Put the first query contract into it in Phase 4. That code goes in `src/main`.

**Comment lines broken mid-sentence:**
- Issue: Three `//` comment blocks were wrapped badly, which leaves one word alone on a line:
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:124-127` (`after`)
  - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt:79-81` (`This`)
  - `build-logic/src/main/kotlin/courses.governance.gradle.kts:106-108` (`its`)

  Other formatter artefacts in showcase code:
  - `DecisionCaptureEngine.kt:345-347`: `@Suppress(` is split over three lines with the reason trailing.
  - `IdempotencyInterceptor.kt:73-78`: `runCatching { ... }.getOrElse` is split.
  - `ConditionalAppendIntegrationTest.kt:87-89`: `.map {\n it.await()\n}`.
- Impact: The impact is cosmetic, but this is reference-quality code. ktfmt does not reflow `//` comments, so nothing catches the broken wraps.
- Fix approach: Re-wrap the comments by hand to 120 columns. Where ktfmt splits a statement because a trailing comment is too long, move the comment onto its own line above the statement.

**Infrastructure code outweighs domain code:**
- Issue: The code splits up as follows:
  - Production Kotlin under `backend/*/src/main`, `backend/contracts/*/src/main` and `tooling/*/src/main`: about 5.6k lines.
  - The part of that in `backend/command-service/src/main`: about 2.7k lines.
  - `build-logic/`: about 13.3k lines of Kotlin.
  - Shell in `scripts/` (11.7k) and `.github/workflows/` (1.0k).
  - 27 ADRs.

  The largest scripts are `scripts/governance/ask-governed-merge.sh` (1394 lines), `scripts/test-doctor.sh` (1147), `scripts/governance/test-check-pr.sh` (1056), `scripts/doctor.sh` (956) and `.github/workflows/ci.yml` (667).
- Impact: Every phase pays a large maintenance cost before it reaches the domain. Large Bash scripts are hard to change safely, even with their `test-*.sh` suites.
- Fix approach: Where a Gradle task can do the job, add a Kotlin task in `build-logic` instead of new Bash. Pair each new governance check with a functional test. Split `ask-governed-merge.sh` by concern before it grows any further.

**Stale pointers in planning artefacts:**
- Issue: `.planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md:7-8` points at `tooling/architecture/...`, which does not exist. The files are now `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt` and `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinCodeView.kt`. Eight `.planning/debug/*.md` sessions still have `status: diagnosed`. Some of their fixes have landed, for example `identifiers-not-uuidv7.md` (fixed by `UuidGeneratorIdentifierFactory` and its `META-INF/services` entry) and `node-binary-resolved-from-daemon-path.md`.
- Impact: Planners who follow these pointers waste effort.
- Fix approach: Update the todo's `files:` list. Move debug sessions whose fixes have landed to `.planning/debug/resolved/`.

## Known Bugs

**One-off out-of-memory error in `:build-logic:functionalTestLane2`:**
- Symptoms: Once, a local `:build-logic:check` failed in `TestSuitesFunctionalTest > a failing integration test fails check`, with a `StreamCorruptedException` on a TestKit daemon connection. A 331 MB `build-logic/java_pid31748.hprof` appeared. The rerun passed (`.planning/quick/261205-k9d-reject-testfixtures-consumed-from-produc/261205-k9d-SUMMARY.md:106`).
- Files: `build-logic/build.gradle.kts:239-260` (lane tasks), `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt`, `gradle.properties`
- Evidence: No lane task sets `maxHeapSize`, and the fixture builds write no `org.gradle.jvmargs`. The TestKit fixture daemons therefore run with the default `-Xmx512m`. Lane 2 runs heavy fixtures that compile Kotlin and run detekt and Dokka (`TestSuitesFunctionalTest`, `QualityGatesFunctionalTest`). The cause is unconfirmed, and it happened only once.
- Trigger: It cannot be reproduced on demand. It happened locally with four lanes running in parallel.
- Workaround: Rerun. Keep the next `.hprof` and identify its JVM with `scripts/ci/dump-java-processes.sh`. If it is a fixture daemon, give `GradleFixture` an explicit heap. If it is the lane JVM, set `maxHeapSize` on the lane tasks.
- Side issue: `.gitignore` has no `*.hprof` entry. A dump under `build-logic/` therefore shows up as an untracked file of hundreds of MB, which a broad `git add` would commit.

**Unexplained TestKit hang on CI:**
- Symptoms: CI run 282 (PR #60) spent more than 29 minutes in `:build-logic:functionalTest`, logged no failure, and was cancelled by `timeout-minutes: 30`. The cause is unknown (`.planning/debug/testkit-warm-cache-no-gain.md`, side finding b).
- Files: `.github/workflows/ci.yml:206-360` (`functional-test` job; the lane step has `timeout-minutes: 22` at line 291)
- Workaround: On failure or cancellation, the job uploads the lanes' binary in-progress results, the daemon logs and process dumps. Use them to diagnose the next occurrence.

**Two TestKit classes failed once each and passed on rerun:**
- Symptoms: In first full builds of phase 3 plans, `GeneratedFileCheckFunctionalTest` failed once with `UnexpectedBuildSuccess` (plan 03-01), and `AskRulesCheckHooksFunctionalTest` failed once in each of two tests, one with `UnexpectedBuildSuccess` (plan 03-22) and one on a task outcome (`Collection should contain UP_TO_DATE`, plan 03-15). Every one passed on a rerun of its class alone and in the later full builds.
- Files: `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/GeneratedFileCheckFunctionalTest.kt`, `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AskRulesCheckHooksFunctionalTest.kt`
- Evidence: The plans changed nothing under `build-logic`. Their authors suspected timing under the parallel lanes and the state of the shared build cache. The cause is unconfirmed.
- Trigger: A first full `./gradlew build` of a plan. It cannot be reproduced on demand.
- Workaround: Rerun the failing class. Tracked by `.planning/todos/pending/2026-12-15-fix-the-flaky-generatedfilecheck-and-askrulescheckhooks-func.md`, which also lists the two entries above as possible common causes.

## Security Considerations

**No static security analysis of Kotlin:**
- Risk: CodeQL analyses only `actions`, because its Kotlin extractor finds no sources in this Kotlin 2.4.21 build (UP-0010). No taint or injection analysis runs on Kotlin. Qodana and detekt cover quality, not security dataflow.
- Files: `.github/workflows/codeql.yml:30-45`, `docs/upstream/0010-codeql-kotlin-extractor.md`, `.planning/seeds/SEED-261128-30k-kotlin-sast-and-snyk-decision.md`
- Current mitigation: The services take no external input yet. The BFF in Phase 5 will be the first.
- Recommendations: Close the gap before the BFF exposes REST endpoints, either in Phase 6 (CICD-05) or earlier.

**Axon Server in dev mode, without access control, in the default compose stack:**
- Risk: `AXONIQ_AXONSERVER_DEVMODE_ENABLED=true` turns on dev-only operations such as purging the event store. No access control token is configured, and the gRPC port accepts any client.
- Files: `compose/infra.yaml:10-35` (service `axonserver`)
- Current mitigation: Ports are bound to loopback only (`127.0.0.1:8024`, `127.0.0.1:8124`), and a header comment explains why. The project is a non-production teaching reference with no authentication in v1 (`.planning/PROJECT.md`, "Out of Scope").
- Recommendations: Enforce loopback binding rather than relying on convention. For example, add a governance check in `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/` that rejects a `0.0.0.0` or bare-port binding in `compose*.yaml` and `compose/*.yaml`. No such check exists today.

**Default database passwords in compose:**
- Risk: `POSTGRES_PASSWORD`, `QUERY_SERVICE_DB_PASSWORD` and `AUTOMATION_SERVICE_DB_PASSWORD` fall back to literal development defaults.
- Files: `compose/infra.yaml:62-68` (service `postgres`), `compose/postgres/init/`
- Current mitigation: The port is bound to loopback (`127.0.0.1:${POSTGRES_PORT:-5432}`). The values can be overridden through `.env`, which is git-ignored (`.gitignore:49`). `.env.example` is committed, and a local `.env` file is present.
- Recommendations: This is acceptable for a local demo. A deployed profile (Phase 6) must never reuse these defaults.

**Axon Server licence window:**
- Risk: Without a Platform token, Axon Server shuts itself down 12 hours after each boot (ADR-0005). An empty token value leaves the server "running" with HTTP and gRPC dead (UP-0006).
- Files: `compose/infra.yaml:17-22` (`AXONIQ_PLATFORM_AUTHENTICATION`), `.env.example:14`, `scripts/doctor.sh:595`, `docs/adr/0005-axon-server-licence-and-platform-token.md`
- Current mitigation: The variable is passed by bare name, only when it is defined. `scripts/doctor.sh` warns about an empty value. CI uses short-lived Testcontainers.
- Recommendations: Treat the window as a quick-start constraint. Never commit a token.

**Commands carry no authentication:**
- Risk: Any client that reaches Axon Server can dispatch commands.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt` (no authorisation interceptor)
- Current mitigation: Authentication is out of scope for v1 by decision (AUTH-01 and AUTH-02 are deferred to v2). Only `health` is exposed over HTTP (`backend/command-service/src/main/resources/application.yml:15-23`).
- Recommendations: Once the BFF exists, keep Axon Server unreachable from outside the compose network.

**CI workflows:** No concern found. All workflows declare minimal top-level permissions and elevate per job. Actions are SHA-pinned (`.github/workflows/*.yml`). gitleaks runs as a CLI in the `secrets` job.

## Performance Bottlenecks

**Conflict diagnosis sits on the retry's critical path:**
- Problem: Every conflicting append runs `diagnose`, which reads beyond the consistency marker. While the competing event is not yet readable, the read repeats after up to seven back-off waits (`CONFLICT_READ_DELAYS`, 10 ms to 640 ms, about 1.27 s in total). Only then does the failure reach the retry.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:197-252,256`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:140-159`
- Cause: UP-0015. Axon Server can reject an append before the conflicting event is readable, and the diagnostic read is part of the command's future rather than separate from it.
- Improvement path: `max-retries: 25` (`application.yml:31`) allows 26 attempts in the worst case. Each attempt can pay up to 250 ms of jitter plus up to 1.27 s of diagnosis. Measure this once a load test exists (Phase 12). No Gatling scenario exists yet: `performance.scenarios` and `docs/performance.md` are gradle-profiler build benchmarks. Options are to complete the failure first and attach the conflicting event to the record afterwards, or to cap the total diagnosis time per command.

**Every sourced and appended payload is turned into text, and production throws it away:**
- Problem: `DecisionCaptureEngine.source` calls `describe` on every event a decision sources. `noteAppend` does the same for every appended event. For a byte payload, `payloadText` converts the whole payload to a UTF-8 `String`. `DecisionRecordPublisher` never persists payloads or `sourcedEvents`, only the record core (`DecisionRecordPublisher.kt:52`, `toEvent` at lines 191-215).
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:81-96,312-316,411-422`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt`
- Cause: The draft keeps the full `DecisionRecord` for in-process recorders such as the test fixture `CollectingDecisionRecorder`.
- Improvement path: A subscription decision sources every subscription of its course and of its student, so this cost grows with history. Record only the type and tags in production, or make payload capture opt-in on the recorder.

**Tag resolution reflects over every payload on every append:**
- Problem: `KotlinTagResolver.payloadTags` walks `payload::class.memberProperties` with kotlin-reflect. For every property it collects annotations from the property, the field and the getter, and it sets `isAccessible = true` on each call. Nothing is cached per payload class.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:73-125`
- Cause: The resolver is written for correctness with value classes (UP-0004) and has not been optimised.
- Improvement path: Cache the list of tagged properties and their `EventTag` keys per `KClass` in a `ConcurrentHashMap`, so that only the value is read per event. Revisit this when the load test exists.

**Decision models replay their full history on every command:**
- Problem: `SubscriptionDecision` sources every `StudentSubscribed` and `StudentUnsubscribed` event of the course and of the student, with no snapshot. The stream of a hot course with churn grows linearly, and every retry sources it again.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt:131-155`
- Cause: Exact counts are folded from events by design (ADR-0026, `docs/adr/0026-one-narrow-decision-model-per-slice.md`).
- Improvement path: Accept this at demo scale. If the load test shows a problem, consider a capacity summary event or narrower criteria before Phase 10. The waiting list in Phase 10 adds more events on the course axis.

## Fragile Areas

**The persisted decision-record format comes from Axon's `toString()`:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:85,180,313-314,340`, `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt:39-53`
- Why fragile: Five fields of the `DecisionRecorded` event are stored as `EventCriteria.toString()` and `ConsistencyMarker.toString()`: `sourcingCriteria`, `appendCriteria`, `knowledgeMarker`, `appendMarker` and `markerAfterCommit`. Axon does not version these strings. The golden file `backend/serialization-jackson/src/test/resources/golden/events/DecisionRecorded-v1.json` uses idealised values (`"marker-41"`, `"tag(course=...) OR tag(student=...)"`) that match neither real format. `DecisionRecordIntegrationTest` pins only the `position=(\d+)` substring of `GlobalIndexConsistencyMarker{position=N}` (`MARKER_POSITION`, line 351). It checks the criteria only with `shouldContain` (lines 141-144). An Axon upgrade can change the criteria text silently, and the Phase 11 teaching UI will display or parse these fields.
- Safe modification: Before Phase 11 consumes the fields, render criteria and markers with project code into a documented form, such as the global index as a number and the criteria as a structured list. Pin that form in a golden test against a real Axon Server.

**Two Jackson mapper paths:**
- Files: `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt` (`coursesJsonMapper()`), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:89-91`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt:68` (`coursesJsonModule` bean), `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt:24-30`
- Why fragile: Plain-Java wiring and the tests use `coursesJsonMapper()`, the Kotlin module plus `CoursesJsonModule`. The Spring application uses Boot's mapper with the `CoursesJsonModule` bean (`axon.converter.general: jackson`, `application.yml:8-9`). The command fingerprint always uses a copy of `coursesJsonMapper()`, both for typed payloads and for bytes that Boot's mapper wrote. If a `spring.jackson.*` property or a different Boot default (null inclusion, for example) made the two paths serialise differently, typed and byte payloads would fingerprint differently. An honest resend would then be rejected as `idempotency-key-reused`.
- Safe modification: Never set `spring.jackson.*` in a service. Today no service sets one. Add a component test that serialises each command and event with both Boot's mapper and `coursesJsonMapper()` and asserts byte-equal output and equal fingerprints.
- Test coverage: No test compares the two mappers. `CommandServiceComponentTest` does not reference `coursesJsonMapper`.

**Retry executor shutdown:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:174-217`
- Why fragile: After `shutdown`, the executor rejects new retries, and the caller gets a `RejectedExecutionException` (`ConflictRetry.kt:152-157`). After `SHUTDOWN_WAIT_SECONDS = 10`, or on interrupt, `shutdownNow` drops pending retries, and their callers never complete, as the KDoc states. The pool size is fixed at `THREADS = 4` and cannot be configured through `ConflictRetryProperties`.
- Safe modification: Keep the executor's shutdown at `Phase.EXTERNAL_CONNECTIONS`. When `shutdownNow` drops tasks, complete their futures exceptionally rather than leaving them pending. That requires keeping the `retried` futures reachable from the scheduled tasks. Expose the pool size through `ConflictRetryProperties` before anyone needs to change it.
- Test coverage: `ConflictRetryTest.kt:173,184` covers retries rejected by a stopped executor. `ConflictRetryExecutorTest` covers `close`. No test covers tasks dropped after the timeout.

**Decision-record publisher drops queued records silently on close:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt:115-137`
- Why fragile: `close()` waits `SHUTDOWN_TIMEOUT` (5 s) and then interrupts the worker. Records still in `queue` at that point count as neither `dropped` nor `failed`, and nothing logs them.
- Safe modification: After the interrupt, `queue.clear()` the remainder into `dropped` and log the count once.
- Test coverage: `DecisionRecordPublisherTest` covers a full queue and failed appends. `DecisionRecordPublisherEdgesTest:63` covers records offered after close. Neither has a case for records still queued when the worker is interrupted.

**Restoring idempotent outcomes by reflection:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt:23-29,66-101`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt:105-132`
- Why fragile: Replayed results are built with kotlin-reflect from the sealed result type. That type must have exactly one `object` success and one case whose only parameter is a `RejectionCode`. If a result's success carried a payload, such as a created ID, the first resend would fail at runtime rather than at compile time. `STATE_CHANGING_COMMANDS` is a hand-maintained list.
- Safe modification: Add every new command to `STATE_CHANGING_COMMANDS` and keep its result shape. `CommandOutcomesTest` fails when a contracts command is missing from the list or has the wrong shape.

**CI guards gates by task name:**
- Files: `.github/workflows/ci.yml:90-104`, `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:66-77,142`, `build-logic/src/main/kotlin/courses.licences.gradle.kts:29-38`
- Why fragile: CI names `checkDependencyLicences checkStaleSuppressions checkTestFixtures` on the command line, so that a lost gate fails with task-not-found. When no project has a task by the exact name, Gradle falls back to camel-case abbreviation matching. `checkStaleSuppressions` is a prefix of the per-source-set tasks `checkStaleSuppressions$suffix`. If the aggregate task disappeared, the name would be ambiguous, not missing. If exactly one per-source-set task remained, Gradle would silently run it alone. The guard also catches only a gate that is gone from every module. A gate removed from a single module goes unnoticed.
- Safe modification: Add a root task that fails when any Kotlin module lacks one of the three gates. Alternatively, rename the per-source-set tasks so that their names do not extend the aggregate's name. Then correct the `ci.yml` comment, which promises task-not-found.
- Test coverage: No test asserts that every Kotlin module registers the three gates.

**The shared Axon Server in integration tests is never purged:**
- Files: `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt:18-33`, `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ConditionalAppendIntegrationTest.kt:59,78-79`
- Why fragile: Test isolation relies on fresh IDs. Course names are global criteria (the `COURSE_NAME` tag in `CreateCourseSlice.kt`). `ConditionalAppendIntegrationTest` seeds the fixed names `"Event Modeling"`, `"Aggregates"` and `"Dynamic Boundaries"` straight into the store, while other tests use `uniqueName()`. With local reuse (`testcontainers.reuse.enable=true`) or `-Pcourses.axonserver.external`, the store outlives the run. A future test that creates a course with one of those names would then be rejected as `COURSE_NAME_TAKEN`.
- Safe modification: Always derive course names from a fresh ID in tests, seeded events included, the way `uniqueName()` does in `DecisionCaptureIntegrationTest.kt:174`.

**The `@Internal` storage SPI:**
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`, `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/AppendBarrier.kt`
- Why fragile: Both files decorate `EventStorageEngine` and `AppendTransaction`, which Axon marks `@Internal`. Kotlin delegation does not forward Java default methods, so every overload that sources or appends must be overridden explicitly (`DecisionCaptureEngine.kt:106,145-149`). A new overload in an Axon release would bypass capture unseen.
- Safe modification: After every Axon bump, compare the method list of `EventStorageEngine` with the overrides. `DecisionCaptureIntegrationTest` is the gate, and per-slice stamping is the documented fallback (ADR-0006).

**The wire form of an ID map key is undecided:**
- Files: `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`, `backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt`
- Why fragile: `CoursesJsonModule` registers `CourseId` and `StudentId` as values only. As a map key, jackson-module-kotlin unboxes the value class, so an ID key is written as its raw UUID and read back from that UUID, and a key in the TypeID form is rejected. No contract holds an ID-keyed map yet. The TypeID form needs a key serializer and a key deserializer together, because a deserializer alone would read TypeID keys while the Kotlin module still writes UUID keys.
- Safe modification: Decide the key form in an ADR before the first contract holds an ID-keyed map, tracked by `.planning/todos/pending/2026-11-30-decide-json-key-form-of-id-keyed-maps.md`. `JsonRoundTripTest` pins today's behaviour in two tests, so a change of the form fails there.

**The container image rule scans text and misses an image held in a variable:**
- Files: `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ContainerImageArchitectureTest.kt`
- Why fragile: INFRA-09 forbids a container image named in a source. The rule masks comments and string contents, then matches the text of `DockerImageName.parse(` or a `*Container(` constructor with a string literal as its first argument. An image name assigned to a variable first and passed on later is not caught. Konsist 1.0.0-beta.1 has no call-expression model that would see the argument.
- Safe modification: Replace the text scan with a check over compiled classes that follows the calls and their arguments, as `IdentifierArchitectureTest` does for the identifier rules (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`).
- Test coverage: The four tests of the rule cover the literal forms and the masking of comments, strings and globs. None covers an image held in a variable.

## Scaling Limits

**Conflict retries on hot keys:**
- Current capacity: `SubscribeRaceIntegrationTest` proves two races: 40 contenders for 10 seats (line 114), and one student racing for 4 courses (line 138). `OverloadIntegrationTest:107` proves typed overloads at a retry bound of one.
- Limit: Every retry sources the full criteria stream again and, on a conflict, runs the diagnostic reads. Under sustained contention, the bound of 25 retries turns into `CommandOverloaded`.
- Scaling path: Find the knee with a load test (Phase 12), then tune `courses.command.retry.*`.

**Decision records double the event store:**
- Current capacity: Every command attempt, conflicts and rejections included, appends a `DecisionRecorded` event to the same DCB context as the domain events (`DecisionRecordPublisher.kt:144`). Nothing removes or archives them.
- Limit: The store grows by at least one diagnostic event per attempt. The publisher queue holds 10,000 records (`DEFAULT_CAPACITY`). Beyond that it drops records and logs a warning every 1,000 drops.
- Scaling path: Phase 4 projections must filter out the diagnostics namespace. `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/DiagnosticsIsolationArchitectureTest.kt` guards the criteria. For longer runs, consider a separate Axon Server context for diagnostics.

**Attempt numbering is in memory, per instance:**
- Current capacity: `AttemptCounter` keeps up to 10,000 conflicted commands (`DecisionCaptureEngine.kt:373-407`).
- Limit: A restart, or more than 10,000 concurrently conflicting commands, resets the numbering, and a retry is then recorded as attempt 1. Only the diagnostic records are affected.
- Scaling path: Accept this at demo scale.

## Dependencies at Risk

**Axon Framework held behind its latest patch:**
- Risk: The `axon` key is pinned to 5.4.1, one patch behind 5.4.2, which is skipped on purpose (see Tech Debt). The release date of 5.4.3 is unknown.
- Impact: Fixes in 5.4.2 for event processors, token stores and subscription queries are missing exactly when Phase 4 introduces those components. The 5.4.1 `QualifiedName.namespace()` is nullable, which caused the one test change in `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EventNamesTest.kt`.
- Migration plan: Move to 5.4.3 through the Renovate PR, whose body note links the removal steps. Delete the Renovate rule and both `UP-0021` pin markers in the same PR.

**Pre-release static analysis tools:**
- Risk: detekt `2.0.0-alpha.6` and Konsist `1.0.0-beta.1` (`gradle/libs.versions.toml:8,26`) are pre-releases. detekt also has open gaps. It does not apply compiler plugins to Gradle `Action` lambdas (UP-0016, ten markers in `build-logic/src/main/kotlin/**`), and it does not resolve precompiled script plugins (UP-0017).
- Impact: A breaking alpha or beta change can block the build, because every Kotlin compilation runs detekt with type resolution.
- Migration plan: Keep the pin and let Renovate bump it after its cooldown. The fallback is `allWarningsAsErrors` plus ktfmt plus Konsist rules.

**Axoniq commercial components:**
- Risk: Axon Server and `io.axoniq.framework` (`axoniq-spring-boot-starter`, `axon-server-connector`, `axoniq-testcontainer`) are under Axoniq licence terms (ADR-0005, `governance/dependency-licences.json`).
- Impact: The licence model limits use beyond development, CI and demos. A change in the terms could break the quick start.
- Migration plan: Revisit ADR-0005 when Axoniq changes the unregistered window or the licence model.

**Axon Framework 5.4.x paired with Spring Boot 4.1.3:**
- Risk: Axon builds against Boot 3.5 and only tests against Boot 4. Boot 4.1.0 is known to break Axon handler registration.
- Impact: A Boot bump can break Axon wiring at runtime.
- Migration plan: Bump Boot and Axon only together with the full integration suite. Move to Boot 4.2.x only after 4.2.1 and an Axon compatibility check.

## Missing Critical Features

**The read side, BFF, UI and runtime are not built yet:**
- Problem: The only service in `backend/` is `command-service`. There is no query service, automation service, BFF or frontend. `compose/infra.yaml` starts only Axon Server and PostgreSQL, with no service images. `application.yml:12` hard-codes `axon.axonserver.servers: localhost:8124`, and Phase 6 makes it per-environment.
- Blocks: End-to-end demos, live queries and the teaching UI (Phases 4 to 11 in `.planning/ROADMAP.md`).

**No explicit token store yet:**
- Problem: Phase 4 introduces streaming processors. With a `DataSource` but no `TokenStore` bean and no `EntityManager`, the Boot default is `InMemoryTokenStore` (STACK research), which replays everything silently on restart.
- Blocks: Restart-safe projections. Declare a `JdbcTokenStore` explicitly and create its table (with the AF5 `mask` column) by Flyway migration.

**Decision-record publisher metrics are not exported:**
- Problem: `publishedCount()`, `droppedCount()` and `failedCount()` (`DecisionRecordPublisher.kt:103-109`) have no production caller, and no Micrometer dependency exists yet. Drops show up only as a log line every 1,000 records.
- Blocks: Seeing journal loss under overload. Phase 12 (observability) should export these as meters.

## Test Coverage Gaps

**Unsubscription racing a subscription:**
- What's not tested: An unsubscription racing a subscription for the seat it frees, and an unsubscription racing a resubscription of the same pair.
- Files: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt:103-121` (disjoint pairs only), `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt:114,138` (subscriptions only)
- Risk: The seat count after an unsubscription could drift unnoticed under concurrency.
- Priority: Medium

**Equivalence of the Spring mapper and the project mapper:**
- What's not tested: That Boot's Jackson mapper with `CoursesJsonModule` writes the same bytes and produces the same fingerprints as `coursesJsonMapper()` (see Fragile Areas).
- Files: `backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt`
- Risk: A change in a Boot default, or a `spring.jackson.*` property, silently breaks idempotent resends.
- Priority: Medium

**The real format of decision-record criteria and markers:**
- What's not tested: The exact criteria text and the full marker text as Axon Server produces them. Only the `position=` substring is pinned (see Fragile Areas).
- Files: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt`, `backend/serialization-jackson/src/test/resources/golden/events/DecisionRecorded-v1.json`
- Risk: An Axon upgrade changes the persisted diagnostics without any test failing.
- Priority: Medium. It becomes High once Phase 11 reads these fields.

**The 5.4.2 fixes that the read side may need:**
- What's not tested: Behaviour of processors, token claims and subscription queries on 5.4.1 that #5233, #5272, #5270 and #5229 fixed in 5.4.2.
- Files: Phase 4 query-service tests (not yet written), `docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md`
- Risk: Intermittent stalls in projections or live queries that look like project bugs.
- Priority: High while the 5.4.1 pin stands

**Gates present in every module:**
- What's not tested: That every Kotlin module registers `checkTestFixtures`, `checkStaleSuppressions` and `checkDependencyLicences`.
- Files: `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, `build-logic/src/main/kotlin/courses.licences.gradle.kts`, `.github/workflows/ci.yml:90-104`
- Risk: A module that stops applying the convention silently loses all three gates.
- Priority: Medium

**Retries dropped after the shutdown timeout:**
- What's not tested: Futures left pending when `ConflictRetryExecutor.close()` reaches `shutdownNow`.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:192-207`, `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/ConflictRetryExecutorTest.kt`
- Risk: Callers hang while the application stops.
- Priority: Low

**Cyclic cause chains:**
- What's not tested: `isConflict` (`ConflictRetry.kt:197-198`), `causeClasses` (`ConflictRetry.kt:191-194`) and `causeChain()` (`DecisionCaptureEngine.kt:409`) all walk `generateSequence(failure) { it.cause }` without a cycle guard. `Throwable` prevents only a self-cycle, so a cause cycle of two exceptions would loop forever on the handling thread.
- Files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`
- Risk: Unlikely, but the result would be a hang rather than an error.
- Priority: Low

---

*Concerns audit: 2026-12-06*
