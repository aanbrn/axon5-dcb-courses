---
last_mapped_commit: 941832b53cfbe23a80e6d06c96f446352e1c609a
last_mapped_at: 2026-12-06
---
<!-- refreshed: 2026-12-06 -->
# Architecture

**Analysis Date:** 2026-12-06

## System Overview

The repository holds the **command side** of a CQRS system built on Axon Framework 5 with Dynamic Consistency Boundaries (DCB). There are no aggregates. One Spring Boot service, `:command-service`, handles the four commands of the courses domain (`CreateCourse`, `RegisterStudent`, `SubscribeStudent`, `UnsubscribeStudent`). Commands reach it through Axon Server in DCB mode. The query service, automation service, BFF, frontend and docs site are planned (`.planning/ROADMAP.md`, Phase 4 onward; Phase 4 "Read Side & Live Queries" is the current phase) and do not exist yet.

`settings.gradle.kts` includes `:platform`, `:contracts-kernel`, `:contracts-events`, `:contracts-commands`, `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:backend-rules`, `:catalogues`, `:code-rules`, `:doctor` and `:command-service`. `:contracts-queries` has a `build.gradle.kts` and no sources.

```text
┌──────────────────────────────────────────────────────────────────────────┐
│ Command dispatchers: integration tests today, the planned BFF later       │
│ CommandGateway.send(command, metadata{idempotencyKey})                    │
└────────────────────────────────┬─────────────────────────────────────────┘
                                 │ gRPC, Axon Server (DCB context)
                                 ▼
┌──────────────────────────────────────────────────────────────────────────┐
│ command-service  `backend/command-service`                                │
│                                                                           │
│  ConflictRetryingCommandBus (decorates CommandBus, MIN_VALUE + 10)        │
│  `command/retry/ConflictRetry.kt`                                         │
│   └ RejectionCodeInterceptor → IdempotencyInterceptor                     │
│     `command/capture/`            `command/idempotency/`                  │
│      └ @CommandHandler + @EventSourced decision model, one per slice      │
│        `command/slice/<slice>/<Command>Slice.kt`                          │
│                                                                           │
│  EventStore → DecisionCaptureEngine (decorates @Internal                  │
│               EventStorageEngine) → DecisionRecordPublisher (async)       │
│  KotlinTagResolver · IdempotencyTagResolver · IdempotencyMetadataProvider │
│  DecisionReferenceProv. · wired by CommandServiceConfigurationEnhancer    │
└────────────────────────────────┬─────────────────────────────────────────┘
                                 │ conditional append (AppendCondition)
                                 ▼
┌──────────────────────────────────────────────────────────────────────────┐
│ Axon Server DCB event store (`compose/infra.yaml`; Testcontainers)        │
│ domain events (namespace `courses`)                                       │
│ DecisionRecorded diagnostic events (namespace `courses-diagnostics`)      │
└──────────────────────────────────────────────────────────────────────────┘

Shared libraries:  `backend/contracts/{kernel,commands,events,queries}`, `backend/serialization-jackson`
Test libraries:    `backend/test-support`, testFixtures of `:command-service` and `:contracts-kernel`
Governance:        `backend/backend-rules` (Konsist DCB rules), `backend/catalogues` (catalogue generator),
                   `tooling/code-rules` (repo-wide Konsist rules), `build-logic` (convention plugins, checks)
PostgreSQL:        runs in `compose/infra.yaml` for the planned query/automation services; no service uses it yet
```

## Component Responsibilities

| Component | Responsibility | File |
|-----------|----------------|------|
| `CommandServiceApplication` | Spring Boot entry point. The only HTTP surface is actuator health (D-28). | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt` |
| `CommandServiceConfiguration` | Spring beans: the enhancer with bound `ConflictRetryProperties`, the `DecisionRecordPublisher` as the `DecisionRecorder` through `registerDecisionRecorder` (`capture/DecisionRecorderRegistration.kt`), which closes it at `Phase.OUTBOUND_EVENT_CONNECTORS`, the `CoursesJsonModule` bean | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt` |
| `CommandServiceConfigurationEnhancer` | Axon `ConfigurationEnhancer`. Registers the converter (only if absent), `KotlinTagResolver` and its decorator `IdempotencyTagResolver`, `AttemptCounter`, both correlation data providers, both command interceptors, the capture decorator, `ConflictRetryExecutor` and the `ConflictRetryingCommandBus` decorator | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt` |
| `KotlinTagResolver` | Resolves `@EventTag` through kotlin-reflect so value-class IDs become TypeID strings: one tag for each non-null element of a tagged collection, none for a null value. Workaround UP-0004 (ADR-0056). | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt` |
| `UuidGeneratorIdentifierFactory` | Axon `IdentifierFactory` backed by the single UUIDv7 `UuidGenerator` (ADR-0025). Registered through `META-INF/services`. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt`, `backend/command-service/src/main/resources/META-INF/services/org.axonframework.common.IdentifierFactory` |
| `IdempotencyInterceptor` | Sources `idempotency=<key>` events inside the command's DCB transaction. First use proceeds, a resend with the same fingerprint gets the stored success, a reused key gets `idempotency-key-reused` (ADR-0021) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt` |
| `IdempotencyTagResolver`, `IdempotencyMetadataProvider`, `CommandFingerprint`, `CommandOutcomes`, `STATE_CHANGING_COMMANDS` | Add `idempotency=<key>` to every event appended in a keyed command, whatever tag resolver is registered. Stamp key and fingerprint into event metadata. Restore sealed result outcomes by reflection. List every state-changing command. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/` |
| `DecisionCaptureEngine`, `AttemptCounter` | Decorates the `@Internal` `EventStorageEngine`. Builds one `DecisionRecord` per attempt (sourcing criteria, sourced events, append condition, verdict, conflicting event). Workaround UP-0001/UP-0002/UP-0015 (ADR-0006, ADR-0020) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt` |
| `DecisionRecordPublisher` | Best-effort publisher. Bounded `ArrayBlockingQueue`, one daemon worker thread, batched `EventStore.publish(null, batch)`. Never delays or fails a command. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt` |
| `RejectionCodeInterceptor`, `DecisionReferenceProvider` | Put the returned rejection code on the record. Stamp `commandId`/`attempt` on appended events. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/` |
| `ConflictRetryingCommandBus`, `conflictRetryPolicy`, `FullJitterRetryPolicy`, `ConflictRetryProperties`, `CommandOverloadedException` | Handling-side bounded retry of DCB append conflicts composed on `CompletableFuture`s only (no message streams), spaced by capped full jitter. When retries run out the caller gets `CommandOverloadedException` carrying `CommandOverloaded(attempts)`. ADR-0024, UP-0003, UP-0021, UP-0026 | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/` |
| Slices | One narrow decision model, one ID resolver and one handler per command (ADR-0026) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/{createcourse,registerstudent,subscribestudent,unsubscribestudent}/` |
| `eventName<T>()` | Reads the `@Event` qualified name so criteria never hold type-name string literals | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/EventNames.kt` |
| Contracts | TypeID IDs, tag registry, value objects, commands with sealed results, events, event catalogue | `backend/contracts/{kernel,commands,events}/src/main/kotlin/io/github/aanbrn/courses/contracts/` |
| `CoursesJsonModule` / `coursesJsonMapper()` | Jackson 3 serialization of TypeIDs, value objects and sealed results (ADR-0007) | `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt` |
| `AxonServerEnvironment`, `PostgresEnvironment`, `ContainerImages` | JVM-wide Testcontainers singletons with catalog-pinned images; external Axon Server via `-Pcourses.axonserver.external` | `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/` |
| `BackendScopes` | Konsist scopes and tables that only the backend rules read | `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt` |
| Catalogue generator (`GenerateCatalogues.kt`) | Writes `docs/catalogues/*.md` from contracts and test tags | `backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/` |
| `ArchitectureScopes`, `KotlinCodeView`, `SuppressAnnotation`, `isTest` | Repository-wide Konsist scopes, the scopes of the contracts, the test suites of the backend and the source views, shared by the rule suites and the catalogue generator | `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/` |

## Pattern Overview

**Overall:** CQRS command side organised as DCB vertical slices. Every command has its own event-sourced decision model whose `@EventCriteriaBuilder` defines both the read filter and the conflict condition of the append. Cross-cutting behaviour (tagging, idempotency, decision capture, conflict retry) is wired around the slices by one Axon `ConfigurationEnhancer`.

**Key Characteristics:**
- **One narrow decision model per slice (ADR-0026).** `SubscriptionDecision.criteria` in `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt:141` is `EventCriteria.either(course axis, student axis)`.
- **Composite decision keys** are plain `data class`es (`NewCourseKey`, `SubscriptionKey`, `EnrolmentKey`), never value classes. They are resolved by an `EntityIdResolver` named in `@InjectEntity(idResolver = ...)`. A single-ID command uses `@TargetEntityId` on the command and `@EventSourced(idType = UUID::class)` (UP-0005, `slice/registerstudent/RegisterStudentSlice.kt:37`).
- **Always-initialised models (ADR-0026, UP-0014).** Every decision model has a `@ForcedEntityCreator` constructor, so a decision with no prior events still appends with a condition.
- **Business failures are values.** Handlers return a sealed result (`SubscribeStudentResult.Subscribed` / `SubscribeStudentResult.Rejected(code)`) and append through `EventAppender`. Rules are checked in a fixed order in a `when` expression (D-16).
- **Handlers hold only business rules (ADR-0026, D-10, D-26).** `SliceArchitectureTest` fails the build when a slice breaks it.
- **Location transparency (D-28).** Commands arrive over Axon Server. The service exposes no command REST API.
- **Contracts carry framework annotations as metadata only (ADR-0038).** `ContractsArchitectureTest` enforces it.
- **Upstream workarounds are marked** `// UPSTREAM: UP-NNNN` (also `# UPSTREAM:` in `gradle/libs.versions.toml`, `renovate.json5`) and tracked in `docs/upstream/` (ADR-0013). `checkUpstreamRecords` validates the markers.

## Layers

**Contracts kernel (`:contracts-kernel`):**
- Purpose: The shared vocabulary of every message.
- Location: `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/`
- Contains: TypeID value-class IDs (`Ids.kt`: `CourseId`, `StudentId`; `TypedId.kt`, `TypeId.kt`), the tag registry (`Tags.kt`: `course`, `student`, `course-name`, `idempotency`, `decision`), `MessageNamespace.kt` (`courses`, `courses-diagnostics`), `MetadataKeys.kt`, `Rejection.kt` (`Rejection`, `RejectionCode`), `IdempotencyRejection.kt`, `StateChangingCommand.kt`, valid-by-construction values (`CourseName.kt`, `StudentName.kt`, `Capacity.kt`, `IdempotencyKey.kt`, `IgnorableCodePoints.kt`; ADR-0022), the UUIDv7 generator (`UuidGenerator.kt`, `Version7UuidGenerator.kt`, selected through `ServiceLoader`).
- Depends on: `java-uuid-generator` only.
- Used by: every other contracts module, `:serialization-jackson`, `:command-service`.

**Contracts by message kind (`:contracts-commands`, `:contracts-events`, `:contracts-queries`):**
- Purpose: Commands with their sealed results and rejection tables; events; queries (empty).
- Location: `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/` (`CreateCourse.kt`, `RegisterStudent.kt`, `SubscribeStudent.kt`, `UnsubscribeStudent.kt`, `CommandOverloaded.kt`), `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/` (`CourseEvents.kt`, `StudentEvents.kt`, `EventCatalogue.kt`, `diagnostics/DecisionRecorded.kt`), `backend/contracts/queries/` (build script only).
- Depends on: `:contracts-kernel` (`api`), Axon/Jackson annotations (`compileOnly`, ADR-0038: commands use `axon-messaging`, `axon-modelling`, `jackson-annotations`; events use `axon-messaging`, `axon-eventsourcing`; queries use `axon-messaging`). Commands and events do not depend on each other (D-02).
- Used by: `:command-service`; later the query service (events + queries) and the BFF (commands + queries).

**Serialization (`:serialization-jackson`):**
- Purpose: The one Jackson 3 mapper shared by services (TypeID strings, `Capacity` as number, sealed results).
- Location: `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`
- Depends on: `:contracts-kernel` (`implementation`), `jackson-databind` (`api`), `jackson-module-kotlin`.
- Used by: `:command-service` (`compileOnly` + `runtimeOnly`). Golden JSON files in `backend/serialization-jackson/src/test/resources/golden/events/` pin every event version.

**Command service (`:command-service`):**
- Purpose: Decides commands and appends events.
- Location: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`
- Contains: Wiring in the root package (`CommandServiceApplication`, `CommandServiceConfiguration`, `CommandServiceConfigurationEnhancer`, `KotlinTagResolver`, `UuidGeneratorIdentifierFactory`); cross-cutting packages `capture/`, `idempotency/`, `retry/`; business slices under `slice/`.
- Depends on: `:contracts-commands`, `:contracts-events`, `axoniq-spring-boot-starter`, `axon-eventsourcing`, `axon-kotlin`, `axon-server-connector`, `spring-boot-starter-actuator`, `spring-boot-starter-webflux`, `kotlin-reflect` (`backend/command-service/build.gradle.kts`).
- Used by: Nothing at compile time. Its testFixtures are consumed by its own suites.

**Test support (`:test-support`):**
- Purpose: The JVM-backend infrastructure test library. As a test library its helpers live in `main`.
- Location: `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`
- Depends on: `testcontainers`, `axoniq-testcontainer`, `testcontainers-postgresql` (all `api`).
- Used by: `integrationTestImplementation` of `:command-service`.

**Governance modules (`:backend-rules`, `:catalogues`, `:code-rules`, `:doctor`, `build-logic`):**
- Purpose: Enforce structure, generate catalogues, check the developer environment, and supply convention plugins plus repository checks.
- Location: `backend/backend-rules/`, `backend/catalogues/`, `tooling/code-rules/`, `tooling/doctor/`, `build-logic/`
- Depends on: Konsist (`:backend-rules`, `:catalogues`, `:code-rules`), Testcontainers (`:doctor`). `:backend-rules` depends on `:catalogues` and both on `:code-rules`. Product code never imports them (`SliceArchitectureTest` "the command service imports no tooling package").

**Platform (`:platform`):**
- Purpose: `java-platform` that imports the Spring Boot, Axon, Axoniq, Testcontainers, Jackson, Kotlin, JUnit and Kotest BOMs, plus constraints for the Kotlin stdlib, `java-uuid-generator` and Konsist.
- Location: `platform/build.gradle.kts`
- Used by: every module through `courses.kotlin-jvm`.

## Data Flow

### Primary Command Path

1. A dispatcher calls `CommandGateway.send(command, metadata)` with `idempotencyKey` metadata (see `CommandServiceFixture.keyed(key)` used in `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt:254`). Axon Server routes it to the command service.
2. `ConflictRetryingCommandBus.dispatch` wraps the local handling segment, below the distributed bus (ADR-0024; `CONFLICT_RETRY_DECORATION_ORDER` in `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:36`, registered at `CommandServiceConfigurationEnhancer.kt:137`).
3. Handler interceptors run outermost first: `RejectionCodeInterceptor` wraps `IdempotencyInterceptor` (`CommandServiceConfigurationEnhancer.kt:108`).
4. `IdempotencyInterceptor.interceptOnHandle` parses the key. A missing or malformed key is a technical `MessageStream.failed`. It then sources `idempotency=<key>` through `eventStore.transaction(...)` of the same unit of work, so the key criterion joins the append condition. The result is proceed, restore success or reject with `idempotency-key-reused` (`idempotency/IdempotencyInterceptor.kt:68`).
5. Axon resolves the decision key (`@InjectEntity(idResolver = SubscriptionKeyResolver::class)`) and sources the model with its `@EventCriteriaBuilder` criteria (`slice/subscribestudent/SubscribeStudentSlice.kt:141`). `DecisionCaptureEngine.source` records the criteria and every sourced event (`capture/DecisionCaptureEngine.kt:81`).
6. The handler (`slice/subscribestudent/SubscribeStudentSlice.kt:203`) checks the rules in D-16 order and returns a sealed result. On success it calls `appender.append(event)` (`slice/subscribestudent/SubscribeStudentSlice.kt:217`).
7. On commit, `KotlinTagResolver` tags each event from its `@EventTag` properties, and `IdempotencyTagResolver` around it adds the idempotency key of the command (`idempotency/IdempotencyTagResolver.kt`). `IdempotencyMetadataProvider` and `DecisionReferenceProvider` add `idempotencyKey`, `commandFingerprint`, `commandId` and `attempt` metadata. The append with its `AppendCondition` passes through `DecisionCaptureEngine.appendEvents` to the Axon Server engine (`capture/DecisionCaptureEngine.kt:120`, commit at `:175`).
8. If a matching event was appended concurrently, the store rejects with `AppendEventsTransactionRejectedException`. Capture reads the conflicting event (retrying the read, UP-0015), records it and rethrows unchanged. `ConflictRetryingCommandBus.afterFailure` asks `conflictRetryPolicy` (`MaxAttemptsPolicy` over `FilteringRetryPolicy(FullJitterRetryPolicy, ::isConflict)`) and schedules the same command message again on `ConflictRetryExecutor` after the jittered delay, up to `max-retries` (default 25; `backend/command-service/src/main/resources/application.yml` `courses.command.retry`). When retries run out, it logs at `WARNING` and fails with `CommandOverloadedException(attempts)` with no cause (`retry/ConflictRetry.kt:168`). Non-conflict failures pass through unchanged.
9. When the unit of work ends, `DecisionCaptureEngine` hands the finished `DecisionRecord` to the `DecisionRecorder` (`capture/DecisionCaptureEngine.kt:349`). `DecisionRecordPublisher.record` enqueues it (`capture/DecisionRecordPublisher.kt:93`). The worker appends `DecisionRecorded` batches with `EventStore.publish(null, batch)`, which has no condition and is not captured (`capture/DecisionRecordPublisher.kt:144`).

### Resend of an Idempotent Command

1. The same command with the same key arrives (for example a client retry after a timeout).
2. `IdempotencyInterceptor` finds events tagged `idempotency=<key>`, compares their `commandFingerprint` metadata with `CommandFingerprint` of the message, and answers `CommandOutcomes.success(commandType)` without calling the handler. Nothing is appended.
3. A rejected first attempt appended nothing, so its resend is decided again (D-08).

### Test Wiring Path (no Spring)

1. `CommandServiceFixture` in `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt` builds an `AxonTestFixture` from `CommandServiceConfigurationEnhancer` plus `registerCommandSlices()` (`fixtures/SliceRegistrations.kt`) on an in-memory store.
2. Decision tests assert results and use `CollectingDecisionRecorder.shouldHaveAppended(type, tags...)` to assert tags and boundaries from the decision record.
3. `CommandServiceComponentTest` proves that Spring stereotype discovery and the explicit `registerCommandSlices()` agree.
4. Integration tests start `CommandServiceTestApplication` (`fixtures/CommandServiceTestApplication.kt`) against Axon Server from `AxonServerEnvironment`; races are orchestrated with `AppendBarrier` and `ArrivalBarrier`.

**State Management:**
- All domain state is events in Axon Server. Decision models are sourced per command and never cached.
- In-memory state is limited to components owned by the Axon configuration: `AttemptCounter` (bounded map of attempt numbers), the `ConflictRetryExecutor` thread pool (daemon threads `conflict-retry-N`, as many as `THREADS` in `CommandServiceConfigurationEnhancer.kt`) and the publisher queue plus its worker thread `decision-record-publisher`.

## Key Abstractions

**Decision model (per slice):**
- Purpose: The minimal state one invariant needs.
- Examples: `CourseCreationDecision` + `NewCourseKey` (`slice/createcourse/CreateCourseSlice.kt`), `StudentRegistrationDecision` (`slice/registerstudent/RegisterStudentSlice.kt`), `SubscriptionDecision` + `SubscriptionKey` (`slice/subscribestudent/SubscribeStudentSlice.kt`), `EnrolmentDecision` + `EnrolmentKey` (`slice/unsubscribestudent/UnsubscribeStudentSlice.kt`).
- Pattern: the decision model of ADR-0026, as in this example from `slice/createcourse/CreateCourseSlice.kt`:

```kotlin
@EventSourced(idType = NewCourseKey::class)
class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId private val key: NewCourseKey) {
    var nameTaken: Boolean = false
        private set

    @EventSourcingHandler
    fun on(event: CourseCreated) { if (event.normalizedName == key.normalizedName) nameTaken = true }

    companion object {
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(key: NewCourseKey): EventCriteria =
            EventCriteria.either(
                EventCriteria.havingTags(Tag.of(Tags.COURSE, key.courseId.toString()))
                    .andBeingOneOfTypes(eventName<CourseCreated>()),
                EventCriteria.havingTags(Tag.of(Tags.COURSE_NAME, key.normalizedName))
                    .andBeingOneOfTypes(eventName<CourseCreated>()),
            )
    }
}
```

**Command handler (per slice):**
- Purpose: Apply the slice's rules to the sourced model and append at most one event.
- Examples: `CreateCourseHandler` in `slice/createcourse/CreateCourseSlice.kt`, `SubscribeStudentHandler` in `slice/subscribestudent/SubscribeStudentSlice.kt`.
- Pattern: Spring `@Component` class with one `@CommandHandler fun handle(command, @InjectEntity(idResolver = XResolver::class) decision, appender: EventAppender): XResult = when { ... }`. The resolver is a top-level `class XResolver : EntityIdResolver<Key>` that throws `EntityIdResolutionException` for an unexpected payload.

**Command contract with sealed result:**
- Purpose: Typed command outcomes and stable rejection codes.
- Examples: `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt`
- Pattern: `@Command(namespace = MessageNamespace.COURSES, name = "<Class>", version = "1") data class X(...) : StateChangingCommand<XResult>`; `@JsonTypeInfo(use = SIMPLE_NAME, property = "@type") sealed interface XResult { data object <Success>; data class Rejected(override val code: RejectionCode) : XResult, Rejection }`; `object XRejection { val CODE: RejectionCode = RejectionCode("kebab-case") }` in the same file. Enforced by `CommandContractArchitectureTest`.

**Event contract:**
- Purpose: Stored facts tagged for DCB criteria.
- Examples: `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt`
- Pattern: `@Event(namespace, name, version) data class` with `@EventTag(key = Tags.X)` on ID properties; properties use permissive types only (`EventsPackageArchitectureTest`); every class is listed in `EventCatalogue.all` and has a golden file per version (`GoldenFileArchitectureTest`, ADR-0023).

**Typed IDs:**
- Purpose: Value classes over UUIDv7 whose `toString()` is a TypeID (`course_01h...`), used for tags and JSON.
- Examples: `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt`, `TypedId.kt` (`TypedIdCompanion.of/random/parse/parseOrNull`)
- Pattern: `@JvmInline value class XId(override val uuid: UUID) : TypedId` with `companion object : TypedIdCompanion<XId>(PREFIX, ::XId)`. New IDs come only from `UuidGenerator.instance` (`IdentifierArchitectureTest`).

**DecisionRecord / DecisionRecorded:**
- Purpose: Diagnostic snapshot of each command attempt for the DCB teaching UI.
- Examples: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt`, `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt`
- Pattern: Sealed `Outcome` (`Committed`, `NothingAppended`, `Conflict`, `Failed`) mapped to string constants in `DecisionOutcomes`. The event carries exactly one tag, `decision`, in the `courses-diagnostics` namespace (`DiagnosticsIsolationArchitectureTest`).

**Convention plugins:**
- Purpose: Every module's build behaviour, applied by id.
- Examples: `build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts`, `courses.detekt.gradle.kts`, `courses.test-suites.gradle.kts`, `courses.architecture-tests.gradle.kts`, `courses.coverage.gradle.kts`, `courses.governance.gradle.kts`, `courses.licences.gradle.kts`, `courses.formatting.gradle.kts`, `courses.diagrams.gradle.kts`, `courses.compose-versions.gradle.kts`, `courses.settings.settings.gradle.kts`.
- Pattern: Precompiled script plugins; task logic lives in typed task classes under `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/` and is covered by TestKit tests in `build-logic/src/functionalTest/`.

## Entry Points

**Command service:**
- Location: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt` (`main`)
- Triggers: JVM start. Config in `backend/command-service/src/main/resources/application.yml` (`axon.converter.general: jackson`, `axon.axonserver.servers: localhost:8124`, health endpoint only with probes, `courses.command.retry.{base,cap,max-retries}`).
- Responsibilities: Spring discovers `@Component` handlers and `@EventSourced` models. `CommandServiceConfiguration` installs the enhancer and the recorder.

**Local infrastructure:**
- Location: `compose.yaml` (includes `compose/infra.yaml` with `compose/versions.env`)
- Triggers: `docker compose up -d --wait`
- Responsibilities: Axon Server (`AXONIQ_AXONSERVER_STANDALONE_DCB=true`, ports 8024/8124 on 127.0.0.1), PostgreSQL (catalog entry `image-postgres`) with per-service databases from `compose/postgres/init/01-service-databases.sh`, and the optional `probe` profile.

**Build tools:**
- `./gradlew build`: every module's `check`, including all test suites, coverage rules and governance checks.
- `./gradlew :catalogues:generateCatalogues`: regenerates `docs/catalogues/*.md` (`backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt`).
- `./gradlew generateComposeVersions`: writes `compose/versions.env` from `gradle/libs.versions.toml` (`checkComposeVersions` guards drift).
- `./gradlew renderDiagrams` / `checkDiagrams`: renders `.mmd` sources to light/dark SVG and checks drift (ADR-0017).
- `./gradlew doctor` / `scripts/doctor.sh`: environment checks, including `testcontainersProbe` (`tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`).
- `scripts/qodana.sh`: the Qodana gate (`qodana.yaml`, `.qodana/profiles/courses.xml`).

**CI:**
- `.github/workflows/ci.yml`: jobs `build`, `integration-test`, `functional-test`, `compose-smoke`, `lint`, `doctor`, `upstream-records`, `secrets`, `qodana`, `dependency-review` (ADR-0057), aggregated by `ci-success`.
- `.github/workflows/governance.yml`: `governance` and `governance-success` (branch naming, governed paths).
- `.github/workflows/dependency-submission.yml`: `generate` and `submit`, the Gradle dependency graph of `main` (ADR-0045) and of pull requests from branches of this repository (ADR-0057).
- Also `codeql.yml`, `scorecard.yml`, `gradle-wrapper-validation.yml`, `labels.yml`, `settings-drift.yml`.

## Architectural Constraints

- **Threading:** Axon units of work are asynchronous (`CompletableFuture`/`MessageStream`). Conflict retries run on `ConflictRetryExecutor` (daemon threads, as many as `THREADS`, closed last at `Phase.EXTERNAL_CONNECTIONS`, waits `SHUTDOWN_WAIT_SECONDS` for scheduled retries; both constants in `CommandServiceConfigurationEnhancer.kt`). Decision records are published by one daemon worker.
- **Retry composes futures only (ADR-0024):** `ConflictRetryingCommandBus` builds no message stream (UP-0021) and replaces Axon's retry chain until UP-0026 is fixed (`retry/ConflictRetry.kt`).
- **Global state:** `UuidGenerator.instance` (lazy `ServiceLoader` singleton in `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt`) and `AxonServerEnvironment`/`PostgresEnvironment` objects in `backend/test-support`. Other shared components are registered in the Axon `ComponentRegistry`.
- **Circular imports:** None. `PackageCycleArchitectureTest` of `:code-rules` fails the build on a ring of packages in any Kotlin source set (ADR-0029). The capture/publisher cycle (recorder → engine → event store) is broken by lazy lookups in `DecisionRecordPublisher.forConfiguration`.
- **Explicit enhancer registration:** `CommandServiceConfigurationEnhancer` has no `META-INF/services` entry, so it never applies to another service's configuration on the classpath.
- **No `RetryScheduler` component (ADR-0024):** The enhancer registers none (`retry/ConflictRetry.kt:32`).
- **A `DecisionRecorder` is mandatory (ADR-0006):** The capture decorator resolves it when the storage engine is built, which the command service does at start, so a missing recorder stops startup.
- **New state-changing commands must be added to `STATE_CHANGING_COMMANDS`** (`idempotency/StateChangingCommands.kt`). `StateChangingCommandsTest` fails when one is missing.
- **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`).
- **Architecture rules fail the build:** Konsist suites in `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `RuntimeClasspathArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`), the catalogue checks in `backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt` and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).

## Anti-Patterns

### Cross-cutting code inside a slice

**What happens:** Idempotency checks, tagging, retry or record stamping are added to a handler or decision model.
**Why it's wrong:** It breaks D-10/D-26 (ADR-0026) and duplicates enhancer behaviour, and `SliceArchitectureTest` rejects it.
**Do this instead:** Extend the `idempotency/`, `capture/` or `retry/` package and wire it in `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`.

### Shared or wide decision models

**What happens:** One entity is injected by several commands, or criteria select every event of a tag.
**Why it's wrong:** It breaks the narrow boundary of ADR-0026, which `SliceArchitectureTest` enforces.
**Do this instead:** Give each slice its own model, as `slice/subscribestudent/SubscribeStudentSlice.kt` does (ADR-0026).

### Type names or tag keys as string literals

**What happens:** `QualifiedName("courses", "CourseCreated")` or `Tag.of("course", ...)` written by hand.
**Why it's wrong:** A rename silently desynchronises criteria from stored events. `MessageArchitectureTest` requires every `@EventTag` key to reference `Tags`.
**Do this instead:** Use `eventName<CourseCreated>()` (`slice/EventNames.kt`) and `Tags.COURSE` (`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Tags.kt`).

### Axon's default tag resolver or a value class as a composite key

**What happens:** Relying on `AnnotationBasedTagResolver` or declaring a composite decision key as a value class.
**Why it's wrong:** The default resolver tags the raw UUID, so criteria built from TypeIDs match nothing (UP-0004). A composite key needs stable `equals`/`hashCode` and is not a single TypeID.
**Do this instead:** Keep `KotlinTagResolver` registered and declare composite keys as `data class` (`SubscriptionKey`).

### Axon's retry chain in the retry path

**What happens:** Restoring Axon's `RetryingCommandBus` with `AsyncRetryScheduler`, registering a `RetryScheduler`, or rewriting `ConflictRetryingCommandBus` on `MessageStream`.
**Why it's wrong:** It brings back the hang and the dispatch-side retry that ADR-0024 replaced (UP-0021, UP-0026, UP-0003).
**Do this instead:** Keep `retry/ConflictRetry.kt` composing `CompletableFuture`s, and take the removal steps of UP-0021 only after a release that meets the Removal criteria of UP-0026.

### Production code in testFixtures

**What happens:** A class in `src/testFixtures` is used from a `main` source set or another production configuration.
**Why it's wrong:** It breaks the test-fixtures rule of ADR-0058, and `checkTestFixtures` fails the build.
**Do this instead:** Follow ADR-0058; `checkTestFixtures` names the offending classpath and edge.

## Error Handling

**Strategy:** Business rule failures are values (sealed `Rejected(code)` results with kebab-case `RejectionCode`). Technical failures are exceptions or failed `MessageStream`s.

**Patterns:**
- A missing or malformed idempotency key returns `MessageStream.failed` (D-12). It is never a business rejection.
- A reused idempotency key returns the command's own `Rejected(IdempotencyRejection.IDEMPOTENCY_KEY_REUSED)`.
- A DCB conflict is retried, then reported as `CommandOverloadedException`, a `HandlerExecutionException` whose details are `CommandOverloaded(attempts)` with code `command-overloaded` (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`, `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CommandOverloaded.kt`). It has no cause on purpose, so the connector does not leak the store's text (UP-0003).
- A retry rejected by a shutting-down executor fails the command with the rejection instead of leaving it waiting.
- Decision capture never changes outcomes. It rethrows the original failure after recording it, and a throwing recorder is logged, not propagated (`capture/DecisionCaptureEngine.kt:345`).
- The publisher drops and counts records on overload or store failure, and logs sizes and failure types, never payloads.

## Cross-Cutting Concerns

**Logging:** `System.Logger` in infrastructure classes (`ConflictRetryExecutor`, `ConflictRetryingCommandBus`, `DecisionCaptureEngine`, `DecisionRecordPublisher`). Logback is present only at test runtime (`src/*/resources/logback-test.xml`).
**Validation:** Valid-by-construction value classes in the kernel (`CourseName`, `StudentName`, `Capacity`, `IdempotencyKey`; ADR-0022). Construction validates, so slices never revalidate.
**Authentication:** Not applicable. There is no BFF yet.
**Observability:** Actuator health probes only. `DecisionRecorded` events are the diagnostic journal. OpenTelemetry and metrics are planned for Phase 12.
**Documentation coupling:** `EventModelPageArchitectureTest` requires a `docs/event-model/<command-kebab>.md` page, `.mmd` source and light/dark SVGs for every handled command. Every example on a page must cite an existing test. `CatalogueArchitectureTest` fails when `docs/catalogues/*.md` drift from the code.

---

*Architecture analysis: 2026-12-06*
