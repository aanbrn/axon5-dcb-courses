---
phase: quick-261129-ezd
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - docs/catalogues/business-rules.md
  - docs/catalogues/rejection-codes.md
  - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
  - docs/upstream/0003-remote-conflict-classification.md
  - docs/upstream/0018-command-execution-exception-nullable-cause.md
autonomous: true
requirements: [SUBS-07, SUBS-01, SUBS-02, SUBS-06, TEST-03, TEST-15, UPS-01, UPS-02, DOC-03]

estimate:
  tokens: 110000
  raw_tokens: 110000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "On a real Axon Server, every caller whose subscription runs out of retries (bound of one retry) receives a failure whose `RemoteHandlingException` descriptions each end with the overload message of two attempts and whose remote message ends with it; no message or description anywhere on the chain contains Axon Server's conflict text (`ConsistencyConditionException`, `Consistency condition is not met`) or the simple name of the store exception; the details still read `CommandOverloaded(attempts = 2)` with code `command-overloaded` (closes T-03-10)"
    - "The overload crosses the hop as a transient error: `ExceptionUtils.isExplicitlyNonTransient` is false for the dispatcher-side failure, so the connector sent AXONIQ-4002 instead of the AXONIQ-4005 it sent while the store exception was the cause (D-34)"
    - "`CommandOverloadedException` carries no cause; `OverloadTranslatingRetryScheduler` logs the store failure it gives up on at WARNING through `System.Logger` and the decision record of the attempt still records the conflict, so the store failure stays inside the command service"
    - "Before the production change, the new assertions of `ConflictRetryTest` and `OverloadIntegrationTest` fail on the old code (cause present, store text in the descriptions, non-transient classification), so neither test passes vacuously; the failing lines are quoted in the SUMMARY"
    - "`SubscribeStudent` and `UnsubscribeStudent` sent through the Spring-wired `CommandGateway` return `Subscribed` and `Unsubscribed`, and a second send returns the typed rejections `already-subscribed` and `not-subscribed`; with the existing register and create tests, all four slices run through the Spring wiring that the fixture's `registerCommandSlices` mirrors (closes T-03-33)"
    - "`docs/catalogues/business-rules.md` and `docs/catalogues/rejection-codes.md` equal the output of `generateCatalogues` and list the new component tests; `RuleTagArchitectureTest` and `CatalogueArchitectureTest` pass"
    - "ADR-0024 and UP-0003 describe the causeless overload, its transient classification and why the old statement was wrong; UP-0018 records the non-null cause of the `CommandExecutionException` constructors with a marker at the workaround; `checkAdrs` and `checkUpstreamRecords` pass"
    - "The project gate passes: `build` (detekt on every compilation, coverage tiers, architecture tests, catalogues), `:command-service:integrationTest --rerun` and Qodana with zero findings and no new suppression"
  artifacts:
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      provides: "Overload failure built from the attempt count only, without a cause"
      contains: "HandlerExecutionException("
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      provides: "Translation of an exhausted conflict that logs the store failure locally and builds the overload from the attempt count"
      contains: "System.Logger"
    - path: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt"
      provides: "Proof after the Axon Server hop that the remote descriptions and message carry only the overload message and that the overload is transient"
      contains: "exceptionDescriptions"
    - path: "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt"
      provides: "Subscribe and unsubscribe dispatched through the Spring CommandGateway"
      contains: "UnsubscribeStudent("
    - path: "docs/upstream/0018-command-execution-exception-nullable-cause.md"
      provides: "Upstream record for the non-null cause parameter of the CommandExecutionException constructors"
      contains: "id: \"UP-0018\""
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      via: "OverloadTranslatingRetryScheduler.scheduleRetry fails the stream with CommandOverloadedException(maxRetries + 1) after logging the conflict"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      to: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt"
      via: "Axon Server connector 5.4.2: CommandConverter.convertErrorResponse -> ExceptionConverter.convertToErrorMessage (message of the failure and of every cause into ErrorMessage.details) and ErrorCode.getCommandExecutionErrorCode (cause chain) -> ExceptionFactory rebuilds CommandExecutionException(AxonServerRemoteCommandHandlingException) on the dispatcher"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      to: "docs/upstream/0018-command-execution-exception-nullable-cause.md"
      via: "UPSTREAM: UP-0018 marker, enforced in both directions by checkUpstreamRecords"
    - from: "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt"
      to: "docs/catalogues/business-rules.md"
      via: "@Tag requirement IDs read by generateCatalogues; CatalogueArchitectureTest compares the committed page with the generated one"
---

<objective>
Close the two open Phase 3 threats of `.planning/phases/03-command-walking-skeleton/03-SECURITY.md`.

T-03-10 (information disclosure, medium): `CommandOverloadedException` keeps the store failure as its cause. The Axon
Server connector 5.4.2 copies the message of the failure and of every cause into `ErrorMessage.details`
(`ExceptionConverter.convertToErrorMessage`) and classifies the failure by walking the cause chain
(`ErrorCode.getCommandExecutionErrorCode` -> `ExceptionUtils.isExplicitlyNonTransient`). The dispatcher rebuilds it as
`CommandExecutionException` over `AxonServerRemoteCommandHandlingException` (`RemoteHandlingException`, whose message and
`getExceptionDescriptions()` hold those details). So Axon Server's conflict text reaches the caller. Because the store
exception is an `AxonNonTransientException`, the overload is also reported as non-transient AXONIQ-4005, which
contradicts D-34 and ADR-0024. No `LocalCommandDispatchPredicate` is registered, so every dispatch crosses Axon Server.

T-03-33 (tampering, medium): `CommandServiceComponentTest` sends only `RegisterStudent` and `CreateCourse` through the
Spring wiring, so the subscribe and unsubscribe slices were never shown to agree between the Spring path and the fixture
(`registerCommandSlices`).

Purpose: no store text and no store classification crosses the Axon Server hop, and every command slice provably runs
through the Spring wiring of the service.
Output: a causeless overload with a local WARNING log, tests that prove both properties after the hop, two component
tests, regenerated catalogues, updated ADR-0024 and UP-0003, and the new record UP-0018.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@/Users/afanasyev/Development/axon5-dcb-courses/.planning/STATE.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/CLAUDE.md
@/Users/afanasyev/Development/axon5-dcb-courses/.planning/phases/03-command-walking-skeleton/03-SECURITY.md

Planning base: `c65759d` on `gsd/phase-03-command-walking-skeleton`.

Facts verified at planning time against the 5.4.2 sources jars in `~/.gradle/caches/modules-2` (read them again
there if a detail is needed; do not download anything):

- `io.axoniq.framework.axonserver.connector.command.CommandConverter.convertErrorResponse` sets the error code from
  `ErrorCode.getCommandExecutionErrorCode(cause)` and the error message from `ExceptionConverter.convertToErrorMessage`.
  The latter puts `t.getMessage()` (or the class name when null) of the failure and of each cause into the details.
- `ErrorCode.getCommandExecutionErrorCode` returns `COMMAND_EXECUTION_NON_TRANSIENT_ERROR` (AXONIQ-4005) when
  `org.axonframework.common.ExceptionUtils.isExplicitlyNonTransient(throwable)` is true. That check walks the cause chain
  for `AxonNonTransientException`. Otherwise it returns `COMMAND_EXECUTION_ERROR` (AXONIQ-4002).
  `AppendEventsTransactionRejectedException` extends `AxonNonTransientException`.
- `ExceptionFactory` maps AXONIQ-4002 to `CommandExecutionException(message, AxonServerRemoteCommandHandlingException,
  details, converter)`. `AxonServerRemoteCommandHandlingException` extends
  `org.axonframework.messaging.core.RemoteHandlingException`, whose message is "An exception was thrown by the remote
  message handling component: " followed by the details joined with "\nCaused by ". AXONIQ-4005 maps to
  `AxonServerNonTransientRemoteCommandHandlingException`, which extends
  `org.axonframework.messaging.core.RemoteNonTransientHandlingException` (an `AxonNonTransientException`).
- `AxonServerEventStorageEngine` builds the conflict as `AppendEventsTransactionRejectedException(failure.getMessage(),
  tags)` with the gRPC failure as cause. Axon Server's text contains `ConsistencyConditionException` (UP-0003 quotes
  `CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.`).
- `org.axonframework.messaging.commandhandling.CommandExecutionException` (package `@NullMarked`) declares every
  constructor's `Throwable cause` without `@Nullable`. Its abstract base
  `org.axonframework.messaging.core.HandlerExecutionException` has a public
  `(String message, @Nullable Throwable cause, @Nullable Object details)` constructor. The module compiles with
  `-Xjspecify-annotations=strict` and `allWarningsAsErrors` (`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`),
  and compiler-diagnostic suppressions are forbidden by `CompilerSuppressionArchitectureTest`. So a `null` cause cannot
  be passed to `CommandExecutionException`.
- No `org.axonframework` or `io.axoniq` code on the handling side checks for `CommandExecutionException` by type. The
  dispatcher always receives a `CommandExecutionException` rebuilt by `ExceptionFactory`, whatever the handling-side
  type is.
- Logging in the command service uses `System.Logger` (`System.getLogger(X::class.java.name)` in a companion object,
  for example in `DecisionCaptureEngine` and `DecisionRecordPublisher`). No SLF4J or kotlin-logging dependency exists,
  and none may be added.
- `OverloadIntegrationTest` and `ConflictRetryTest` are named by `RuleTagArchitectureTest`: `OverloadIntegrationTest`
  is a decision test, so every test function needs a requirement `@Tag` and a backticked prose name. Tagged test names
  are copied verbatim into `docs/catalogues/business-rules.md`. Keep the tagged names of both classes unchanged, so this
  task adds no catalogue change for them.
- Docker 29.10.0 (colima) answered `docker info` at planning time. The integration suite needs it.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: The overload crosses Axon Server without the store failure, as a transient error (T-03-10)</name>
  <files>backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt</files>
  <precondition>`docker info` succeeds, because `OverloadIntegrationTest` starts Axon Server through Testcontainers.</precondition>
  <behavior>
    - Unit, exhausted path (scripted bus, bound 1): the failure is a `CommandOverloadedException`, its `cause` is null, its message contains "2 times" and not the store text, and `ExceptionUtils.isExplicitlyNonTransient(failure)` is false
    - Unit: the existing SUBS-07 cases keep their names and assertions (dispatch counts, details `attempts` and code `command-overloaded`), and a failure that is not a conflict still reaches the caller untranslated
    - Integration, after the Axon Server hop (race at a bound of one retry): for every overload answer, the chain holds exactly one `RemoteHandlingException`; its `exceptionDescriptions` are non-empty and each ends with the overload message of two attempts; its message ends with that message; no message on the chain and no description contains `ConsistencyConditionException`, `Consistency condition is not met` or the simple name of the store exception; `ExceptionUtils.isExplicitlyNonTransient(failure)` is false; the details still read attempts 2 and code `command-overloaded`
  </behavior>
  <action>
Follow tests first. Extend the tests, run them on the unchanged production code and confirm they fail. Then change
production and run them green.

1. `ConflictRetryTest`:
   - Rework the test that reads "the overload message names the attempts and nothing the store said, which stays on the
     cause". Give it a prose name that states the new property, for example "the overload names the attempts and
     carries neither the store's text nor its exception". Keep it untagged, so the catalogues stay unchanged. Keep the
     message assertions. Replace the cause-chain assertion with an assertion that the overload's `cause` is null.
   - Rework "the overload is transient for a dispatcher because it is not an Axon non-transient exception". It should
     take the overload from the real exhausted path (`busFor(maxRetries = 1, ...)` over the scripted conflicting bus)
     and assert both that it is not an `AxonNonTransientException` and that
     `org.axonframework.common.ExceptionUtils.isExplicitlyNonTransient` returns false for it. That is the exact
     classification the connector uses for the error code.
   - The direct constructor call in that test goes away or becomes the one-argument form. Leave the tagged SUBS-07
     tests unchanged.
2. `OverloadIntegrationTest` (keep the class name, the single test function, its name and `@Tag("SUBS-07")`):
   - Let `Answer.Overloaded` also carry the failure it was classified from.
   - In the test body, for every overload, after the existing details assertions, call a private helper that asserts
     the hop properties of `<behavior>`. Take the expected text from `CommandOverloadedException(attempts = 2).message`,
     the main class that the suite already sees. Use `org.axonframework.messaging.core.RemoteHandlingException`, the AF
     core base that is on the suite's classpath. Do not name connector classes (`io.axoniq...`), because the suite has
     no compile dependency on the connector, and do not add one. Keep the store-text markers in one private constant
     list: `ConsistencyConditionException`, `Consistency condition is not met` and the simple name of the store exception
     class.
   - Keep `classify` returning `Answer.Overloaded` whenever `CommandOverloaded` details are present. Then a leak fails
     in the helper's assertion message with the offending text, not as an opaque `Unexpected`.
   - Update the class KDoc. The proof now also covers the remote descriptions and message (only the overload message,
     no Axon Server text) and the transient classification (D-34). Keep the KDoc's numbers (forty contenders, ten seats,
     5 ms) unchanged.
3. RED: run the commands of `<verify>` up to and including the integration run. Confirm that both suites fail on the
   new assertions: a non-null cause, a description with Axon Server's text, and `isExplicitlyNonTransient` true. Quote
   the failing assertion lines (the store text is not secret; never a token) in the SUMMARY. If the integration run
   shows the transient code was already used (`isExplicitlyNonTransient` false before the change), record that and
   word the ADR in Task 3 from that observation. Do not commit while red.
4. `CommandOverloadedException`: drop the `cause` parameter and build the exception from `attempts` only. Extend
   `org.axonframework.messaging.core.HandlerExecutionException` through its public
   `(message, null, CommandOverloaded(attempts))` constructor instead of `CommandExecutionException`. Its constructors
   require a non-null cause under the module's strict JSpecify mode (see `<context>`). The dispatcher keeps receiving a
   `CommandExecutionException` rebuilt by the connector, with the same details. Keep the class name, the package, the
   message function and the deliberate "not an `AxonNonTransientException`" point. Rewrite the KDoc: no cause, so
   that nothing the store said crosses the Axon Server hop, either as text (the connector copies every cause's
   message) or as classification (a non-transient cause would turn the error code into AXONIQ-4005). The store failure
   is logged by the scheduler and recorded by the decision record. The base class is used because of the non-null
   cause of `CommandExecutionException`. Task 3 adds the `UPSTREAM: UP-0018` marker and the record. Leave both out
   here, because the marker must name an existing record.
5. `ConflictRetry.kt`, `OverloadTranslatingRetryScheduler`: when the failure is a conflict, log it with
   `System.Logger.Level.WARNING` and the failure attached as the throwable. Name the command type
   (`message.type()`) and the attempt count `maxRetries + 1`, and no payload. Then fail the stream with the
   one-argument overload. Use a private companion `LOGGER: System.Logger` built from
   `System.getLogger(OverloadTranslatingRetryScheduler::class.java.name)`, the pattern of `DecisionRecordPublisher`.
   Update the class KDoc (the log, and why the overload carries no cause) and the sentence in the KDoc of
   `CONFLICT_RETRY_DECORATION_ORDER` if it still implies that the handling-side overload carries the store's
   exception. A non-conflict failure keeps passing through untouched.
6. GREEN: run all of `<verify>`. Format with `mise x -- ./gradlew :command-service:spotlessApply --console=plain`
   before the final run. Fix every detekt finding at the source. Add no `@Suppress`, no baseline and no new
   dependency.
7. Commit the four files (conventional commit, scope `quick-261129-ezd`, for example
   `fix(quick-261129-ezd): build the command overload without the store failure`).
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:test --tests '*ConflictRetryTest' --console=plain && mise x -- ./gradlew :command-service:integrationTest --tests '*OverloadIntegrationTest' --rerun --console=plain && mise x -- ./gradlew :command-service:detektMain :command-service:detektTest :command-service:detektIntegrationTest :command-service:spotlessCheck --console=plain && R=backend/command-service/src && M=$R/main/kotlin/io/github/aanbrn/courses/command/retry && T=$R/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt && O=$R/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt && test "$(grep -c -F 'CommandOverloadedException(maxRetries + 1, failure)' $M/ConflictRetry.kt)" -eq 0 && test "$(grep -c -F 'System.Logger' $M/ConflictRetry.kt)" -ge 1 && test "$(grep -c -F 'HandlerExecutionException(' $M/CommandOverloadedException.kt)" -ge 1 && test "$(grep -c -F '{ it is AppendEventsTransactionRejectedException } shouldBe true' $T)" -eq 0 && test "$(grep -c -F 'isExplicitlyNonTransient' $T)" -ge 1 && test "$(grep -c -F 'exceptionDescriptions' $O)" -ge 1 && test "$(grep -c -F 'RemoteHandlingException' $O)" -ge 1 && test "$(grep -c -F 'isExplicitlyNonTransient' $O)" -ge 1 && test "$(grep -c -F 'ConsistencyConditionException' $O)" -ge 1 && test "$(grep -c -F 'Tag("SUBS-07")' $O)" -eq 1  # chain exit status; at c65759d: old overload call 1 [HEAD=1 EXPECT==0], System.Logger in ConflictRetry 0 [HEAD=0 EXPECT>=1], HandlerExecutionException( 0 [HEAD=0 EXPECT>=1], cause-chain assertion 1 [HEAD=1 EXPECT==0], isExplicitlyNonTransient in unit test 0 [HEAD=0 EXPECT>=1], exceptionDescriptions 0, RemoteHandlingException 0, isExplicitlyNonTransient 0, ConsistencyConditionException 0 in the integration test [HEAD=0 EXPECT>=1], SUBS-07 tag 1 [HEAD=1 EXPECT==1 @c65759d GUARD MUTATION: removing or renaming the SUBS-07 tag of the single test function]</automated>
  </verify>
  <done>Both test classes were red on the old code for the new assertions and are green after the change. The overload has no cause, is not explicitly non-transient, and after the Axon Server hop carries only the overload message in the remote descriptions and message, with unchanged details. The scheduler logs the store failure at WARNING. detekt and Spotless are clean for the module. The four files are committed.</done>
</task>

<task type="auto">
  <name>Task 2: Subscribe and unsubscribe run through the Spring wiring of the service (T-03-33)</name>
  <files>backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt, docs/catalogues/business-rules.md, docs/catalogues/rejection-codes.md</files>
  <action>
1. In `CommandServiceComponentTest`, add two rule tests next to the existing ones. Each uses fresh IDs and names, as
   the class KDoc requires, and sends through the existing `send` helper, that is the Spring-wired `CommandGateway`
   with a fresh idempotency key per send (D-30, D-31):
   - Tags `@Tag("SUBS-01")` and `@Tag("SUBS-02")`, with a prose name such as "subscribing a registered student to an
     existing course succeeds once and then rejects the student as already subscribed". Register a student, create a
     course with a known `CourseId` (the `create(name, course)` helper), subscribe and expect `SubscribeResult.Subscribed`.
     Subscribe again and expect `SubscribeResult.Rejected(SubscribeRejection.ALREADY_SUBSCRIBED)`.
   - Tag `@Tag("SUBS-06")`, with a prose name such as "unsubscribing a subscribed student succeeds once and then rejects
     the student as not subscribed". Register, create, subscribe (expect `Subscribed`), unsubscribe and expect
     `UnsubscribeResult.Unsubscribed`. Unsubscribe again and expect
     `UnsubscribeResult.Rejected(UnsubscribeRejection.NOT_SUBSCRIBED)`.
   - Add private `subscribe(course, student)` and `unsubscribe(course, student)` helpers beside `register` and
     `create`. The second-send rejections are the proof that the Spring path sources the earlier events by the same
     criteria and tags as the fixture. A raw-UUID tag or a missing slice makes them fail.
   - Update the class KDoc. All four command slices are now dispatched through the Spring wiring, so the stereotype
     discovery of the service and `registerCommandSlices` of the fixture are proven to agree for every slice. Leave
     `SliceRegistrations.kt` unchanged; its KDoc already says the component test proves the agreement.
2. Regenerate the catalogues: `mise x -- ./gradlew :tooling:architecture:generateCatalogues --console=plain`. Check
   with `git diff` that the only catalogue changes are the new component entries: the two `component:` links in the
   SUBS-01 and SUBS-02 rows and the one in the SUBS-06 row of `business-rules.md`, and the new tests in the
   `already-subscribed` and `not-subscribed` rows of `rejection-codes.md`.
3. Run `<verify>`. Format with `mise x -- ./gradlew :command-service:spotlessApply --console=plain` first. Then commit
   the test and both pages together (scope `quick-261129-ezd`, for example
   `test(quick-261129-ezd): dispatch subscribe and unsubscribe through the Spring wiring`).
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:componentTest --tests '*CommandServiceComponentTest' --console=plain && mise x -- ./gradlew :command-service:detektComponentTest :command-service:spotlessCheck :tooling:architecture:architectureTest --console=plain && C=backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt && test "$(grep -c -F 'SubscribeStudent(' $C)" -ge 1 && test "$(grep -c -F 'UnsubscribeStudent(' $C)" -ge 1 && test "$(grep -c -F '@Tag("SUBS-06")' $C)" -ge 1 && test "$(grep -o -F 'component: [CommandServiceComponentTest:' docs/catalogues/business-rules.md | grep -c '')" -ge 7 && test "$(grep -o -F 'CommandServiceComponentTest:' docs/catalogues/rejection-codes.md | grep -c '')" -ge 4  # chain exit status; at c65759d: SubscribeStudent( 0 [HEAD=0 EXPECT>=1], UnsubscribeStudent( 0 [HEAD=0 EXPECT>=1], SUBS-06 tag 0 [HEAD=0 EXPECT>=1], component links in business-rules 4 [HEAD=4 EXPECT>=7], component tests in rejection-codes 2 [HEAD=2 EXPECT>=4]; architectureTest (CatalogueArchitectureTest, RuleTagArchitectureTest) passes at HEAD and must still pass</automated>
  </verify>
  <done>The two new component tests pass through the Spring `CommandGateway` with typed results and second-send rejections. The catalogues are regenerated and match the generator. The architecture tests, detekt and Spotless pass. The test and both pages are committed together.</done>
</task>

<!-- planner-discipline-allow: UP-0018 -->
<task type="auto">
  <name>Task 3: Record the causeless overload in ADR-0024, UP-0003 and the new UP-0018 with its marker</name>
  <files>docs/upstream/0018-command-execution-exception-nullable-cause.md, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt, docs/adr/0024-bounded-conflict-retry-and-typed-overload.md, docs/upstream/0003-remote-conflict-classification.md</files>
  <action>
Write all prose in English, in the style of the existing ADRs and records. Prose writes "Axoniq" (Vale rule
`Courses.Axoniq`); identifiers and URLs keep their form. Keep lines within 120 characters where Prettier allows.

1. Create `docs/upstream/0018-command-execution-exception-nullable-cause.md` from `docs/templates/upstream-record.md`
   (delete the template comment). Front matter: `id: "UP-0018"`, `product: "axon"`, `product-version: "5.4.2"`,
   `status: "open"`, `workaround: true`, `upstream: []`, `reported: null`, `updated: "2026-11-29"`. Title, in substance:
   the constructors of `CommandExecutionException` require a cause under JSpecify, although its base accepts none.
   Sections:
   - Symptom: Kotlin with `-Xjspecify-annotations=strict` rejects `null` for the cause. The impact here is that the
     overload that must not carry the store failure (T-03-10) cannot be a `CommandExecutionException`.
   - Minimal reproduction: a Kotlin subclass calling the three-argument constructor with `null`.
   - Root cause: `@NullMarked` package, `Throwable cause` without `@Nullable` on all four constructors, while
     `HandlerExecutionException` declares `@Nullable Throwable cause`.
   - Workaround: `CommandOverloadedException` extends `HandlerExecutionException` with a null cause. List the marker
     location.
   - Removal criteria: an Axon Framework release whose `CommandExecutionException` constructors accept a nullable
     cause.
   - How to verify removal: switch the supertype back and run `ConflictRetryTest` and `OverloadIntegrationTest`.

   Leave the optional upstream issue draft out. Publication needs the author's approval (UPS-03) and is not part of
   this task. Do not search for or post to any upstream issue. Put no tokens, user paths or e-mail addresses in the
   record.
2. In `CommandOverloadedException.kt`, put the comment line `// UPSTREAM: UP-0018` directly above the class
   declaration, with a short reason after the ID in the style of the existing markers (for example in `ConflictRetry.kt`
   and `SliceRegistrations.kt`).
3. ADR-0024, without changing the front matter `date`, status or the decision itself:
   - Rewrite the "The typed overload (D-34)" bullet of the Decision Outcome. `CommandOverloadedException` is built from
     the attempt count without a cause, and extends `HandlerExecutionException`, the base of `CommandExecutionException`
     that carries the details, because of UP-0018 (link the record). On the dispatcher the connector rebuilds it as a
     `CommandExecutionException` with the same details, so a caller still reads `getDetails(CommandOverloaded::class.java)`.
     Its message names the attempts only, and it is the only text that crosses the hop. With nothing non-transient on
     its chain, Axon Server reports it as transient (AXONIQ-4002). The scheduler logs the store failure at WARNING, and
     the decision record of the attempt records the conflict. The store failure never leaves the service.
   - Bring the "Confirmation" bullets for `ConflictRetryTest` and `OverloadIntegrationTest` in line with Tasks 1 and 2:
     no cause and not explicitly non-transient; after the hop, the remote descriptions and message carry only the
     overload message, with no Axon Server conflict text and no store class name, and the failure is transient.
   - Append a "More Information" bullet in the style of the existing 2026-11-28 entry: "The update of 2026-11-29
     (quick task 261129-ezd) ...". Until then the overload kept the store exception as its cause. The connector 5.4.2
     copies every cause's message into the error it sends and classifies the error by the cause chain, so a caller
     received Axon Server's conflict text and, contrary to the earlier wording of this ADR, the non-transient AXONIQ-4005.
     Base the classification wording on the RED observation of Task 1. The update closes T-03-10 of the phase 3
     security register. The decision (handling-side retry, typed transient overload) is unchanged.
4. UP-0003 "Workaround" section: reword the sentence about the overload. It now replaces the store exception with a
   `CommandOverloadedException` that carries no cause and whose details are `CommandOverloaded`, so the dispatcher gets
   a typed, transient error and none of the store's text. Reference UP-0018 for the base class. Set `updated:
   "2026-11-29"`. Leave the experiment paragraph unchanged; it describes the dispatch-side variant as observed.
5. Run `mise x -- ./gradlew spotlessApply --console=plain`, then `<verify>`. Commit the four files (scope
   `quick-261129-ezd`, for example `docs(quick-261129-ezd): record the causeless overload and UP-0018`).
6. Do not edit `03-SECURITY.md` or `STATE.md`. Re-verifying the register is the job of `/gsd-secure-phase 3`, and the
   quick workflow owns `STATE.md`. Name `/gsd-secure-phase 3` as the next step in the SUMMARY.
  </action>
  <verify>
    <automated>A=docs/adr/0024-bounded-conflict-retry-and-typed-overload.md && U=docs/upstream/0003-remote-conflict-classification.md && N=docs/upstream/0018-command-execution-exception-nullable-cause.md && K=backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt && test -f $N && test "$(grep -c -F 'id: "UP-0018"' $N)" -eq 1 && test "$(grep -c -F 'status: "open"' $N)" -eq 1 && test "$(grep -c -F 'UPSTREAM: UP-0018' $K)" -eq 1 && test "$(grep -c -F '261129-ezd' $A)" -ge 1 && test "$(grep -c -F 'UP-0018' $A)" -ge 1 && test "$(grep -c -F 'HandlerExecutionException' $A)" -ge 1 && test "$(grep -c -F 'AXONIQ-4002' $A)" -ge 1 && test "$(grep -c -F "and the store's exception stays on" $A)" -eq 0 && test "$(grep -c -F '`CommandOverloadedException`, a `CommandExecutionException`' $U)" -eq 0 && test "$(grep -c -F 'UP-0018' $U)" -ge 1 && test "$(grep -c '^updated: "2026-11-29"' $U)" -eq 1 && mise x -- vale --no-global --config .vale.ini $A $U $N | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $A $U $N $K && mise x -- editorconfig-checker $A $U $N $K && mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck :command-service:compileKotlin --console=plain  # chain exit status; at c65759d: UP-0018 file [HEAD=absent EXPECT==present], marker 0 [HEAD=0 EXPECT==1], ADR 261129-ezd 0, UP-0018 0, HandlerExecutionException 0, AXONIQ-4002 0 [HEAD=0 EXPECT>=1], old cause sentence 1 [HEAD=1 EXPECT==0], UP-0003 old overload sentence 1 [HEAD=1 EXPECT==0], UP-0003 UP-0018 0 [HEAD=0 EXPECT>=1], UP-0003 updated 2026-11-29 0 [HEAD=0 EXPECT==1]; Vale on ADR-0024 and UP-0003 is 0 errors, 0 warnings at HEAD</automated>
  </verify>
  <done>UP-0018 exists as an open record with its marker in `CommandOverloadedException.kt`. ADR-0024 and UP-0003 describe the causeless, transient overload and the 2026-11-29 correction. `checkAdrs`, `checkUpstreamRecords`, Spotless, Vale, typos and editorconfig-checker pass. The four files are committed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Command service -> Axon Server -> dispatcher | A handling-side failure is serialised by the connector (message, every cause's message, error code, details) and rebuilt on the dispatcher, the caller-facing side |
| Spring wiring <-> test fixture | Decision tests prove the fixture (`registerCommandSlices`); production runs the Spring stereotype discovery |
| Repository -> upstream projects | Upstream records may later become public issue text |

## STRIDE Threat Register

ASVS level 1, block on high. Quick-task IDs use the `T-ezd-NN` namespace. The two phase threats keep their register IDs,
because they are the same threats.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-03-10 | Information Disclosure | `CommandOverloadedException` across the Axon Server hop | medium | mitigate | Task 1 builds the overload without a cause (message holds only the attempt count); `ConflictRetryTest` asserts a null cause and no store text; `OverloadIntegrationTest` asserts on Axon Server that every remote description and the remote message end with the overload message and contain no `ConsistencyConditionException`, no `Consistency condition is not met` and no store class name |
| T-03-33 | Tampering | Fixture wired differently from the Spring service | medium | mitigate | Task 2 dispatches `SubscribeStudent` and `UnsubscribeStudent` through the Spring `CommandGateway`; second-send rejections prove that the Spring path sources by the same criteria and tags; with the existing register and create tests, all four slices are covered |
| T-ezd-01 | Information Disclosure | WARNING log of the store failure in `OverloadTranslatingRetryScheduler` | low | accept | The log stays inside the command service; the text is Axon Server's conflict text and the criteria's tag values, which are TypeIDs and normalised course names (catalogue data, ADR-0020); no payload is logged; the connector already logs the handling failure's message at INFO on the same service |
| T-ezd-02 | Denial of Service | The overload becomes transient (AXONIQ-4002) and could invite dispatcher-side retries | low | accept | Transient is the intent of D-34; no `RetryScheduler` component is registered on any dispatcher (ADR-0024, enhancer tests in `ConflictRetryTest`); the BFF answers 503 with `Retry-After` from Phase 5 |
| T-ezd-03 | Repudiation | A security test that passes on vulnerable code | medium | mitigate | Task 1 step 3 runs the new assertions on the unchanged code and requires them to fail (cause, store text, non-transient code); the failing lines are quoted in the SUMMARY |
| T-ezd-04 | Information Disclosure | UP-0018 record text | low | mitigate | Status `open`, no upstream post or search; no tokens, user paths or e-mail addresses; publication only after author approval (UPS-03, ADR-0013) |
| T-ezd-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install and no new dependency; logging uses the JDK `System.Logger`; tools come from the pinned `mise.toml` |
</threat_model>

<verification>
After all three tasks, run the project gate exactly as configured (`workflow.test_command`, about 15 to 45 minutes; the
`test_gate_timeout` is 2700 s):

`mise x -- ./gradlew build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`

It must pass with zero Qodana findings and no new suppression. Then run the CI lint steps locally on the tracked files,
as the CI Lint job does: `mise x -- editorconfig-checker`, `mise x -- reuse lint`,
`git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude` and
`git ls-files -z -- '*.md' | xargs -0 -r mise x -- vale --no-global --config .vale.ini`.

Record in the SUMMARY: the RED lines of Task 1, the gate outcome (including `> Task :command-service:integrationTest`
executed and `checkCoverageTiers` passing), and the Qodana result line.
</verification>

<success_criteria>
- T-03-10: after the Axon Server hop, no store text and no non-transient classification reaches the caller of an
  exhausted retry. This is proven by a test that was red on the old code.
- T-03-33: all four command slices are dispatched through the Spring wiring in the component suite.
- The catalogues, ADR-0024, UP-0003 and the new UP-0018 are consistent with the code, and every check of `build`
  passes.
- The full gate is green: detekt, coverage tiers, architecture tests, `:command-service:integrationTest --rerun` and
  Qodana with zero findings. No suppression, baseline or dependency was added.
</success_criteria>

<output>
Create `.planning/quick/261129-ezd-close-open-phase-3-threats-t-03-10-overl/261129-ezd-SUMMARY.md` when done
</output>
