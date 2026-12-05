---
last_mapped_commit: eff94c57e3a97c22c38c71ca396bbe7d315c776b
last_mapped_at: 2026-12-05
---
<!-- refreshed: 2026-12-05 -->
# Architecture

**Analysis Date:** 2026-12-05

## System Overview

The repository holds a **command side** today. One Spring Boot service, `:command-service`, handles the commands of the courses domain through Axon Server (DCB context). There is no query service, automation service, BFF, frontend or docs site yet. `settings.gradle.kts` lists only `:platform`, `:contracts-*`, `:serialization-jackson`, `:test-support`, `:architecture-rules`, `:code-rules`, `:doctor` and `:command-service`. `:contracts-queries` exists as a project with a `build.gradle.kts` and no sources.

```text
┌──────────────────────────────────────────────────────────────────────┐
│  Command dispatchers (integration tests now; the planned BFF later)  │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ gRPC (Axon Server, DCB context)
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│ command-service  `backend/command-service`                           │
│  RetryingCommandBus (conflict retry)        `command/retry/`         │
│   └ RejectionCodeInterceptor → IdempotencyInterceptor                │
│       `command/capture/`        `command/idempotency/`               │
│        └ @CommandHandler + @EventSourced decision model per slice    │
│            `command/slice/<slice>/<Slice>Slice.kt`                   │
│  EventStore → DecisionCaptureEngine (decorates EventStorageEngine)   │
│  KotlinTagResolver, DecisionReferenceProvider, IdempotencyMetadata…  │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ conditional append (AppendCondition)
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│ Axon Server DCB event store (compose/infra.yaml; Testcontainers)     │
│ domain events + DecisionRecorded diagnostic events                   │
└──────────────────────────────────────────────────────────────────────┘

Shared libraries: `backend/contracts/{kernel,commands,events}`, `backend/serialization-jackson`
Test-only libraries: `backend/test-support`, testFixtures of command-service and contracts-kernel
Governance: `backend/architecture-rules` (Konsist DCB rules), `tooling/code-rules`, `build-logic`
```

## Component Responsibilities

| Component | Responsibility | File |
|-----------|----------------|------|
| `CommandServiceApplication` | Spring Boot entry point. HTTP serves only actuator health. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt` |
| `CommandServiceConfiguration` | Spring beans: the enhancer (with `ConflictRetryProperties`), the `DecisionRecorder` registration (`DecisionRecordPublisher`), the `CoursesJsonModule` | `.../command/CommandServiceConfiguration.kt` |
| `CommandServiceConfigurationEnhancer` | Axon `ConfigurationEnhancer`. Registers the converter (if absent), `KotlinTagResolver`, `AttemptCounter`, correlation providers, command interceptors, the capture decorator, `RecorderGuard`, `ConflictRetryExecutor` and the `RetryingCommandBus` decorator | `.../command/CommandServiceConfigurationEnhancer.kt` |
| `KotlinTagResolver` | Tags events from `@EventTag` through kotlin-reflect, so value-class IDs become TypeID strings. Also adds the idempotency key tag. Workaround UP-0004. | `.../command/KotlinTagResolver.kt` |
| `UuidGeneratorIdentifierFactory` | Axon identifier factory backed by the single UUIDv7 generator (ADR-0025) | `.../command/UuidGeneratorIdentifierFactory.kt` |
| `IdempotencyInterceptor` | Sources `idempotency=<key>` events inside the command's DCB transaction. Lets a first use through, replays the success of a resend, rejects a reused key (ADR-0021) | `.../command/idempotency/IdempotencyInterceptor.kt` |
| `IdempotencyMetadataProvider`, `CommandFingerprint`, `CommandOutcomes` | Stamp the key and fingerprint into event metadata. Restore sealed result outcomes. | `.../command/idempotency/` |
| `DecisionCaptureEngine` | Decorates the `@Internal` `EventStorageEngine`. Builds one `DecisionRecord` per attempt (criteria, sourced events, append condition, verdict, conflicting event). Workaround UP-0001/UP-0002 (ADR-0020) | `.../command/capture/DecisionCaptureEngine.kt` |
| `DecisionRecordPublisher` | Best-effort async publisher of `DecisionRecorded` events. Never delays or fails a command. | `.../command/capture/DecisionRecordPublisher.kt` |
| `RejectionCodeInterceptor`, `DecisionReferenceProvider`, `AttemptCounter` | Put rejection codes on the record. Stamp `commandId`/`attempt` on appended events. | `.../command/capture/` |
| `ConflictRetry` / `FullJitterRetryPolicy` / `CommandOverloadedException` | Bounded retry of DCB append conflicts on the handling side with capped full jitter. When retries run out the caller gets `CommandOverloadedException` (ADR-0024, UP-0003) | `.../command/retry/` |
| Slices | One narrow decision model + handler per command (ADR-0026) | `.../command/slice/{createcourse,registerstudent,subscribe,unsubscribe}/` |
| Contracts | TypeID IDs, tags, value objects, commands with sealed results, events, event catalogue | `backend/contracts/{kernel,commands,events}` |
| `CoursesJsonModule` / `coursesJsonMapper()` | Jackson 3 serialization of TypeIDs and contracts (ADR-0007) | `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt` |

## Pattern Overview

**Overall:** CQRS command side with DCB vertical slices. There are no aggregates. Cross-cutting concerns live in one Axon `ConfigurationEnhancer`, not in slices.

**Key Characteristics:**
- Each command gets its own `@EventSourced` decision model. Its `@EventCriteriaBuilder` lists exactly the tags and event types the invariant needs (`SubscriptionDecision.criteria` in `slice/subscribe/SubscribeStudentSlice.kt` is `EventCriteria.either(course axis, student axis)`).
- Handlers hold only business rules. They return a sealed result (`SubscribeResult.Subscribed` / `.Rejected(code)`) and append through `EventAppender`. Tagging, idempotency, capture and retry are wired around them (D-10, D-26).
- Location transparency: commands arrive over Axon Server, and the service exposes no command REST API (D-28).
- Upstream workarounds are marked `// UPSTREAM: UP-000N` and tracked in `docs/upstream/` (ADR-0013).

## Layers

**Contracts (`backend/contracts/*`):**
- Purpose: The message language shared by all services.
- Location: `backend/contracts/kernel` (IDs `Ids.kt`, `TypeId.kt`, `Tags.kt`, `Rejection.kt`, `IdempotencyKey.kt`, `MetadataKeys.kt`, `StateChangingCommand.kt`, value objects `CourseName`, `StudentName`, `Capacity`), `backend/contracts/commands` (`CreateCourse.kt`, `RegisterStudent.kt`, `SubscribeStudent.kt`, `UnsubscribeStudent.kt`, `CommandOverloaded.kt`), `backend/contracts/events` (`CourseEvents.kt`, `StudentEvents.kt`, `EventCatalogue.kt`, `diagnostics/DecisionRecorded.kt`).
- Depends on: Axon and Jackson annotations only (metadata-only rule, ADR-0009 D-04).
- Used by: command-service, serialization-jackson, architecture-rules.

**Serialization (`backend/serialization-jackson`):** The Jackson module and mapper, used by the service at runtime and by golden JSON tests.

**Command service (`backend/command-service`):** Wiring (root package `command`) plus the `idempotency`, `capture`, `retry` and `slice` packages.

**Infrastructure:** Axon Server and PostgreSQL in `compose/infra.yaml`. Image references come from `compose/versions.env`, which is generated from the version catalog.

## Data Flow

### Primary Command Path

1. A dispatcher sends a command with `IdempotencyKey` metadata through Axon Server. The service's `CommandBus` is decorated by `RetryingCommandBus` at `CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10`, below the distributed bus (`CommandServiceConfigurationEnhancer.kt`, `retry/ConflictRetry.kt`).
2. Handler interceptors run outermost first. `RejectionCodeInterceptor` wraps `IdempotencyInterceptor` (registered via a `HandlerInterceptorRegistry` decorator).
3. `IdempotencyInterceptor` reads the key. A missing or bad key is a technical failure. It sources `idempotency=<key>` in the unit of work's event-store transaction, so the key criterion joins the append condition. Then it does one of three things: proceed, return the stored success, or reject with `idempotency-key-reused` (`idempotency/IdempotencyInterceptor.kt`).
4. Axon resolves the entity ID (`@InjectEntity(idResolver = SubscriptionIdResolver::class)` for composite keys) and sources the decision model with its `@EventCriteriaBuilder` criteria. `DecisionCaptureEngine` records the sourcing condition and events.
5. The handler checks the rules in a fixed order (D-16) and returns a sealed result. On success it calls `appender.append(event)`.
6. On commit, `KotlinTagResolver` tags the events. `IdempotencyMetadataProvider` and `DecisionReferenceProvider` add metadata (key, fingerprint, `commandId`, `attempt`). The append carries an `AppendCondition` and goes through `DecisionCaptureEngine` to the Axon Server engine.
7. If a concurrent matching append happened, the store rejects with `AppendEventsTransactionRejectedException`. Capture records the conflicting event and rethrows. `RetryingCommandBus` re-dispatches with full jitter, up to `max-retries` (default 25, `application.yml` `courses.command.retry`). When retries run out it throws `CommandOverloadedException`.
8. When the unit of work ends, `DecisionCaptureEngine` hands a `DecisionRecord` to the `DecisionRecorder` (`DecisionRecordPublisher`), which appends `DecisionRecorded` asynchronously.

**State Management:**
- All domain state is events in Axon Server. Decision models are rebuilt per command and never cached.
- In-memory state is limited to configuration-owned components (`AttemptCounter`, `ConflictRetryExecutor` thread pool, publisher queue).

## Key Abstractions

**Decision model (per slice):**
- Purpose: The minimal state for one invariant.
- Examples: `CourseCreationDecision` + `NewCourseKey` (`slice/createcourse/CreateCourseSlice.kt`), `StudentRegistrationDecision` (`slice/registerstudent/RegisterStudentSlice.kt`), `EnrolmentDecision` + `EnrolmentKey` (`slice/unsubscribe/UnsubscribeStudentSlice.kt`), `SubscriptionDecision` in `slice/subscribe/SubscribeStudentSlice.kt`.
- Pattern: `@EventSourced(idType = ...)` class, `@ForcedEntityCreator` constructor (UP-0014), `@EventSourcingHandler` folds, companion `@JvmStatic @EventCriteriaBuilder` filtered by `eventName<T>()` (`slice/EventNames.kt`).

**Typed IDs and tags:** Value classes over UUIDv7 rendered as TypeID (`contracts/kernel/Ids.kt`, `TypeId.kt`), tag names in `Tags` (ADR-0007, ADR-0025).

**Sealed command results and rejection codes:** `Rejection` / `IdempotencyRejection` in the kernel. Catalogues are generated to `docs/catalogues/` by `backend/architecture-rules/.../catalogue/GenerateCatalogues.kt`.

**DecisionRecord:** `command/capture/DecisionRecord.kt` holds the diagnostic snapshot, published as `contracts/events/diagnostics/DecisionRecorded.kt` (ADR-0020).

## Entry Points

**Command service:**
- Location: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt` (`main`)
- Triggers: JVM start. Config in `backend/command-service/src/main/resources/application.yml` (Axon Server `localhost:8124`, health only).
- Responsibilities: Spring discovers slices (`@Component` handlers, `@EventSourced` models). `CommandServiceConfiguration` installs the enhancer.

**Test application:** `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt` builds plain Axon configurations for tests (with `SliceRegistrations.kt`, `CommandServiceFixture.kt`).

**Tools:** `tooling/doctor` (environment check, `scripts/doctor.sh`), `GenerateCatalogues.kt` in architecture-rules.

## Architectural Constraints

- **Threading:** Axon async units of work. Conflict retries run on `ConflictRetryExecutor` (4 daemon threads, `conflict-retry-N`). The decision publisher is non-blocking.
- **Global state:** None at module level. Shared components are registered in the Axon `ComponentRegistry`.
- **Enhancer registration:** The enhancer is registered explicitly. There is no `META-INF/services` entry, so it does not leak into other services' configurations.
- **Never register a `RetryScheduler` component.** It would add Axon's dispatch-side retry on top of the handling-side one.
- **A `DecisionRecorder` must be registered.** `RecorderGuard` fails startup at `Phase.EXTERNAL_CONNECTIONS` without one.
- **Test fixtures (ADR-0010):** `src/testFixtures` holds only test helpers consumed by other modules' tests. Any code a `main` source set needs lives in `main`. This is enforced by the `checkTestFixtures` task (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt`). `:test-support` is itself a test library, so its helpers sit in its `main`.
- **Architecture rules:** Konsist suites in `backend/architecture-rules/src/architectureTest/` (slice, contracts, events package, identifiers, diagnostics isolation, catalogue, rule tags, golden files, event-model pages) fail the build on violations.

## Anti-Patterns

### Cross-cutting code inside a slice

**What happens:** Adding idempotency checks, tagging, retry or record stamping in a handler.
**Why it's wrong:** It breaks D-10/D-26 and duplicates enhancer behaviour. The architecture tests reject it.
**Do this instead:** Extend `CommandServiceConfigurationEnhancer.kt` or its `idempotency`/`capture`/`retry` packages.

### Shared or wide decision models

**What happens:** Reusing one entity across commands, or sourcing all events of a tag.
**Why it's wrong:** It widens the consistency boundary and causes false conflicts (ADR-0026).
**Do this instead:** Give each slice its own model, with criteria restricted by `andBeingOneOfTypes(eventName<...>())` as in `SubscribeStudentSlice.kt`.

### Production code in testFixtures

**What happens:** Placing a class in `src/testFixtures` that `main` code uses.
**Why it's wrong:** It violates ADR-0010, and `checkTestFixtures` fails.
**Do this instead:** Put it in `main` of the owning module.

## Error Handling

**Strategy:** Business rule failures are values (sealed `Rejected(code)` results, not exceptions). Technical failures are exceptions.

**Patterns:**
- A missing or malformed idempotency key gives `MessageStream.failed`, a technical error (D-12).
- A DCB conflict is retried, then reported as `CommandOverloadedException` (typed overload, serialized as `CommandOverloaded`).
- Capture never changes outcomes. It rethrows the original failure.

## Cross-Cutting Concerns

**Logging:** `System.Logger` in infrastructure classes (e.g. `ConflictRetryExecutor`). Logback only at test runtime.
**Validation:** Valid-by-construction value types in the kernel (`CourseName`, `StudentName`, `Capacity`, ADR-0022).
**Authentication:** Not applicable yet. There is no BFF.
**Observability:** Actuator health probes only. `DecisionRecorded` events serve as diagnostics.

---

*Architecture analysis: 2026-12-05*
