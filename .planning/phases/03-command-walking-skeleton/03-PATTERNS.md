# Phase 3: Command Walking Skeleton - Pattern Map

**Mapped:** 2026-11-26
**Files analyzed:** 36 (new or modified, grouped by the eight plan groups of 03-RESEARCH.md)
**Analogs found:** 29 / 36

All analog paths below were verified with `git ls-files` (tracked source, no capability mirrors). Paths are relative to the
repository root `/Users/afanasyev/Development/axon5-dcb-courses`. `K` is shorthand for
`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel` and `C` for
`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command`.

Every Kotlin file starts with `// SPDX-License-Identifier: MIT` then `package ...` (see all analogs). Public contracts and
decision logic carry KDoc. Line width and formatting come from ktfmt via Spotless. Prose test names in backticks, suite
suffixes `*Test`, `*ComponentTest`, `*IntegrationTest`, `*ArchitectureTest`.

## File Classification

| New/Modified File | Role | Data Flow | Closest Analog | Match Quality |
|---|---|---|---|---|
| `K/Tags.kt` (modify: `COURSE_NAME`, `IDEMPOTENCY`, `DECISION`) | config (registry) | n/a | itself (`K/Tags.kt`) | exact |
| `K/MessageNamespace.kt` (modify: `DIAGNOSTICS`) | config (registry) | n/a | itself | exact |
| `K/IdempotencyKey.kt`, `MetadataKeys.kt` (new) | model (value class) | transform | `K/Rejection.kt` (`RejectionCode`), `K/TypedId.kt` | role-match |
| `K/CourseName.kt`, `Capacity.kt`, `StudentName.kt`, `normalizeCourseName` (new) | model (valid-by-construction) | transform | `K/Rejection.kt` (`RejectionCode` with `init { require }`) | role-match |
| `backend/contracts/events/.../CourseEvents.kt` (modify) + `StudentEvents.kt` (new) | model (event) | event-driven | `CourseEvents.kt` | exact |
| `backend/contracts/events/.../diagnostics/DecisionRecorded.kt` (new) | model (event) | event-driven | `CourseEvents.kt` | role-match (namespace differs) |
| `EventCatalogue.kt` (new) | config (registry) | n/a | `K/Tags.kt` | role-match |
| `backend/contracts/commands/.../CreateCourse.kt`, `RegisterStudent.kt`, `UnsubscribeStudent.kt` (new), `SubscribeStudent.kt` (modify) | model (command + sealed result) | request-response | `SubscribeStudent.kt` | exact |
| `C/capture/DecisionRecordPublisher.kt` (new) | service | pub-sub (queue, batch) | `C/capture/DecisionRecorder.kt` + `C/CommandServiceConfigurationEnhancer.kt` (`ConflictRetryExecutor`) | partial |
| `C/capture/DecisionCaptureEngine.kt`, `DecisionRecord.kt` (modify: knowledge marker, attempt, rejection) | service (decorator) | event-driven | itself | exact |
| `C/retry/ConflictRetry.kt` (modify), `FullJitterRetryPolicy.kt`, `ConflictRetryProperties.kt`, `CommandOverloadedException.kt` (new) | service / config | request-response | `C/retry/ConflictRetry.kt` | exact / role-match |
| `C/idempotency/IdempotencyInterceptor.kt`, `CommandFingerprint.kt`, `CommandOutcomes.kt` (new) | middleware | request-response | `C/testFixtures .../CapacityHarness.kt` (source + reduce on context) | partial |
| `C/KotlinTagResolver.kt` (modify: two-argument `resolve`) | utility | transform | itself | exact |
| `C/CommandServiceConfigurationEnhancer.kt` (modify) | config | n/a | itself | exact |
| `C/CommandServiceApplication.kt`, `CommandServiceConfiguration.kt`, `application.yml` (new) | config | n/a | `backend/command-service/src/testFixtures/.../CommandServiceTestApplication.kt` (wiring) | partial |
| `C/slice/registerstudent/*`, `createcourse/*`, `subscribe/*`, `unsubscribe/*` (new) | controller (command handler) + model (decision) | CRUD / request-response | spike 001 `Domain.kt` (see No Analog) + `CapacityHarness.kt` (rule order) | partial |
| `backend/command-service/build.gradle.kts` (modify) | config | n/a | itself | exact |
| `backend/command-service/src/test/.../slice/**Test.kt` (new) | test | request-response | `KotlinTagResolverTest.kt`, `capture/DecisionCaptureEngineTest.kt` | role-match |
| `backend/command-service/src/componentTest/.../*ComponentTest.kt` (new) | test | request-response | `tooling/test-support/src/componentTest/.../PostgresEnvironmentComponentTest.kt` | role-match |
| `backend/command-service/src/integrationTest/.../SubscribeRaceIntegrationTest.kt`, `NarrowBoundariesIntegrationTest.kt`, `IdempotencyIntegrationTest.kt` (new) | test | event-driven (concurrent) | `ConditionalAppendIntegrationTest.kt` | exact |
| `backend/command-service/src/testFixtures/.../CollectingDecisionRecorder.kt`, `CapacityHarness.kt` (modify/remove harness) | test support | n/a | itself | exact |
| `backend/serialization-jackson/src/test/resources/golden/*.json` + golden test (new) | test | transform | `JsonRoundTripTest.kt` | role-match |
| `tooling/architecture/src/architectureTest/.../MessageArchitectureTest.kt` (modify) | test (Konsist) | transform | itself | exact |
| `tooling/architecture/src/architectureTest/.../SliceArchitectureTest.kt`, `EventsPackageArchitectureTest.kt`, `RuleTagArchitectureTest.kt`, `DiagnosticsIsolationArchitectureTest.kt`, `EventModelPageArchitectureTest.kt` (new) | test (Konsist) | transform | `MessageArchitectureTest.kt` | exact |
| `tooling/architecture/src/main/.../RuleCatalogueGenerator.kt`, `RejectionCatalogueGenerator.kt` (new) | utility | batch / file-I/O | `build-logic/.../ComposeVersions.kt` + `GeneratedFileCheck.kt` | role-match |
| Root Kover aggregation (`build.gradle.kts` / `courses.root.gradle.kts`) | config | n/a | `build-logic/src/main/kotlin/courses.root.gradle.kts`, `courses.test-suites.gradle.kts` | role-match |
| `qodana.yaml`, `scripts/qodana.sh`, `governance/governed-paths.txt` (modify) | config | n/a | themselves | exact |
| `docs/event-model/*.md`, `*.mmd`, SVG, overview (new) | docs | n/a | `docs/templates/event-model-slice.md` | exact |
| Mermaid render + drift Gradle tasks (new, build-logic) | utility | file-I/O | `build-logic/.../ComposeVersions.kt`, `ContainerImageArguments.kt`, `governance/GeneratedFileCheck.kt` | role-match |
| `docs/adr/00NN-*.md`, `docs/catalogues/*.md` (new) | docs | n/a | `docs/templates/adr.md` | exact |
| `gradle/libs.versions.toml` (modify: BOM-managed aliases, `image-mermaid-cli`) | config | n/a | itself | exact |

## Pattern Assignments

### `K/Tags.kt` (modify)

**Analog:** itself (lines 11-17). Add constants; every `@EventTag` key must be a `Tags.*` reference (rule in
`MessageArchitectureTest`).

```kotlin
object Tags {
    /** The tag key of a course, equal to [CourseId.PREFIX]. */
    const val COURSE = CourseId.PREFIX
    /** The tag key of a student, equal to [StudentId.PREFIX]. */
    const val STUDENT = StudentId.PREFIX
}
```

Add `COURSE_NAME = "course-name"`, `IDEMPOTENCY = "idempotency"`, `DECISION = "decision"`, each with KDoc. The KDoc of the
object already anticipates "service tags ... added here by the slice that needs them". `MessageNamespace.kt`: add
`const val DIAGNOSTICS = "courses-diagnostics"` next to `COURSES` (lines 8-12), KDoc updated because it says "every message".

---

### `K/IdempotencyKey.kt`, `CourseName.kt`, `Capacity.kt`, `StudentName.kt` (model, transform)

**Analog:** `K/Rejection.kt` lines 4-34 (value class with `require` in `init`, KDoc with `@property` and `@throws`,
`toString` returns the canonical text).

```kotlin
private val REJECTION_CODE_FORMAT = Regex("^[a-z][a-z0-9]*(-[a-z0-9]+)*$")

@JvmInline
value class RejectionCode(val value: String) {
    init {
        require(REJECTION_CODE_FORMAT.matches(value)) { "Rejection code '$value' is not lower-case kebab-case" }
    }
    /** @return the code text */
    override fun toString(): String = value
}
```

Copy for `CourseName` (1-100 chars after trim, no control chars, display form kept, `normalized` via the single kernel
function NFKC, trim, collapse whitespace, `lowercase(Locale.ROOT)`), `Capacity` (1..1000), `StudentName` (1-100).
`IdempotencyKey(UUID)` follows `K/TypedId.kt` / `K/Ids.kt` for value-class-over-UUID with `parse` and canonical `toString`
(read those two files before writing; not excerpted here). Property tests: copy `TypeIdPropertyTest.kt` style
(kotest-property is already in suites).

---

### Events: `CourseEvents.kt` (modify), `StudentEvents.kt` (new), `diagnostics/DecisionRecorded.kt` (new)

**Analog:** `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt` lines 1-31.

```kotlin
@Event(namespace = MessageNamespace.COURSES, name = "StudentSubscribed", version = "1")
data class StudentSubscribed(
    @EventTag(key = Tags.COURSE) val courseId: CourseId,
    @EventTag(key = Tags.STUDENT) val studentId: StudentId,
)
```

Rules from the existing Konsist test: `namespace = MessageNamespace.COURSES` (amend for `DIAGNOSTICS`), `name` equals the
class name literal, `version` a non-empty literal, tag keys as `Tags.*`. New shapes per D-25:
`CourseCreated(@EventTag(Tags.COURSE) courseId, name: String, @EventTag(Tags.COURSE_NAME) normalizedName: String, capacity: Int)`,
`StudentRegistered(@EventTag(Tags.STUDENT) studentId, name)`, `StudentUnsubscribed` as `StudentSubscribed`. Events carry
permissive types only (D-20). `DecisionRecorded` has exactly one tag `@EventTag(key = Tags.DECISION)` over a plain `String`
(the command id, not a TypeID) and `namespace = MessageNamespace.DIAGNOSTICS`; its fields are Strings, Ints, Booleans and
lists of those.

---

### Commands: `CreateCourse.kt`, `RegisterStudent.kt`, `UnsubscribeStudent.kt` (new), `SubscribeStudent.kt` (modify)

**Analog:** `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt`
lines 12-37.

```kotlin
@Command(namespace = MessageNamespace.COURSES, name = "SubscribeStudent", version = "1")
data class SubscribeStudent(val courseId: CourseId, val studentId: StudentId)

@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, property = "@type")
sealed interface SubscribeResult {
    data object Subscribed : SubscribeResult
    data class Rejected(override val code: RejectionCode) : SubscribeResult, Rejection
}
```

Per command: one `@Command` data class (valid-by-construction input types, D-14), one sealed `*Result` with a single
`data object` success and a `Rejected(code)` case, plus a `*Rejection` object of `val`/`const` `RejectionCode` constants next
to it (D-17), for example `object SubscribeRejection { val STUDENT_NOT_FOUND = RejectionCode("student-not-found") ... }`.
Each command gets `idempotencyKey` through metadata, not a field (D-10).

---

### `C/capture/DecisionRecordPublisher.kt` (service, pub-sub with bounded queue)

**Analogs:** `C/capture/DecisionRecorder.kt` (interface to implement, lines 12-20) and
`C/CommandServiceConfigurationEnhancer.kt` lines 105-128 (owned daemon-thread resource closed at shutdown).

```kotlin
fun interface DecisionRecorder {
    fun record(record: DecisionRecord)
}
```

```kotlin
internal class ConflictRetryExecutor : AutoCloseable {
    private val threadNumber = AtomicInteger()
    val executor: ScheduledExecutorService =
        Executors.newScheduledThreadPool(THREADS) { task ->
            Thread(task, "conflict-retry-${threadNumber.incrementAndGet()}").apply { isDaemon = true }
        }
    override fun close() { executor.shutdownNow() }
}
```

Implementation contract (03-RESEARCH Pattern 1): `record()` never blocks and never throws (offer to `ArrayBlockingQueue`,
count drops); one daemon worker drains batches and calls `store.publish(null, batch)`; skip records with no `commandId`
(Pitfall 7); resolve `EventStore` lazily to avoid the recorder to engine to decorator cycle (Pitfall 4). Register it as a
`ComponentDefinition` with `.onShutdown` as `ConflictRetryExecutor` does (lines 78-83).

---

### `C/capture/DecisionCaptureEngine.kt`, `DecisionRecord.kt` (modify)

**Analog:** itself. Read both before editing (not excerpted: the engine file is large; use `Grep` for `source`,
`appendEvents`, `draftOf`). Changes: fold `ConsistencyMarker.RESOURCE_KEY` from source entries into a `knowledgeMarker` with
`lowerBound` (Pattern 6.1); store the rejection code via a `ResourceKey` read at finish (6.3). Keep the existing
`// UPSTREAM: UP-0001` marker comments and the `@Suppress` + trailing `// reason` form (Pitfall 10).

---

### `C/retry/ConflictRetry.kt` (modify), `FullJitterRetryPolicy.kt`, `ConflictRetryProperties.kt`, `CommandOverloadedException.kt` (new)

**Analog:** `C/retry/ConflictRetry.kt` lines 25-58.

```kotlin
const val CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10

fun conflictRetryScheduler(
    executor: ScheduledExecutorService,
    maxAttempts: Int = DEFAULT_MAX_ATTEMPTS,
): RetryScheduler =
    AsyncRetryScheduler(
        MaxAttemptsPolicy(
            FilteringRetryPolicy(ExponentialBackOffRetryPolicy(INITIAL_BACK_OFF_MILLIS)) { failure ->
                generateSequence(failure) { it.cause }.any { it is AppendEventsTransactionRejectedException }
            },
            maxAttempts,
        ),
        executor,
    )
```

Replace `ExponentialBackOffRetryPolicy` with `FullJitterRetryPolicy(base, cap, random)` (code in 03-RESEARCH Pattern 5, with
injectable `RandomGenerator`), take `base`, `cap`, `maxRetries` from `ConflictRetryProperties`
(`courses.command.retry.*`, defaults 5 ms, 250 ms, 25), and wrap the scheduler so exhaustion maps to
`CommandOverloadedException` (extends `CommandExecutionException`, details DTO `code = "command-overloaded"`; not
`AxonNonTransientException`). Keep the `// UPSTREAM: UP-0003` marker and the KDoc style (explain WHY the order is `MIN+10`).

---

### `C/idempotency/IdempotencyInterceptor.kt`, `CommandFingerprint.kt`, `CommandOutcomes.kt` (middleware, request-response)

**Analog (sourcing by criteria inside a unit of work and reducing):** `CapacityHarness.kt` lines 79-93.

```kotlin
val commandContext = Message.addToContext(context, command)
val criteria = EventCriteria.havingTags(Tag.of(Tags.COURSE, subscription.courseId.toString()))
val decision =
    eventStore
        .transaction(commandContext)
        .source(SourcingCondition.conditionFor(criteria))
        .reduce(CourseFacts()) { facts, entry -> (facts ?: CourseFacts()).plus(entry.message(), converter) }
        .thenCompose { facts -> beforeAppend().thenApply { facts } }
        .thenApply { facts -> decide(subscription, commandContext, checkNotNull(facts)) }
return MessageStream.fromFuture(
    decision.thenApply { result ->
        GenericCommandResultMessage(messageTypeResolver.resolveOrThrow(result), result)
    },
)
```

Use the interceptor body in 03-RESEARCH Pattern 4 (`MessageHandlerInterceptor<CommandMessage>`, `DelayedMessageStream.create`).
Register through `HandlerInterceptorRegistry.registerCommandInterceptor` in the enhancer (see Enhancer section). Slices
contain none of this code (D-10, D-26). The `Message.addToContext(context, command)` line shows how the capture reads the
command from a unit of work; keep that convention.

---

### `C/KotlinTagResolver.kt` (modify)

**Analog:** itself, lines 33-57 (one-argument `resolve` over kotlin-reflect). Extract the existing body into a private
`payloadTags(event)` and add the two-argument override (03-RESEARCH Code Examples, Pitfall 5):

```kotlin
override fun resolve(event: EventMessage, context: ProcessingContext?): Set<Tag> {
    val key = context?.let { Message.fromContext(it) }?.metadata()?.get(MetadataKeys.IDEMPOTENCY_KEY)
    return if (key == null) payloadTags(event) else payloadTags(event) + Tag.of(Tags.IDEMPOTENCY, key)
}
```

**Test analog:** `C/test KotlinTagResolverTest.kt` lines 20-55 (`resolver.resolve(event(...)) shouldBe setOf(Tag.of(...))`,
`TestIds.courseId(1)`). Add cases: key tag present in a command context, absent for a null context.

---

### `C/CommandServiceConfigurationEnhancer.kt` (modify)

**Analog:** itself, lines 52-92. Registration idioms to copy:

```kotlin
registry.registerComponent(TagResolver::class.java) { KotlinTagResolver() }
registry.registerDecorator(EventStorageEngine::class.java, CAPTURE_DECORATION_ORDER) { config, _, engine ->
    DecisionCaptureEngine(engine, config.getComponent(DecisionRecorder::class.java))
}
registry.registerDecorator(CommandBus::class.java, CONFLICT_RETRY_DECORATION_ORDER) { config, _, bus ->
    RetryingCommandBus(bus, conflictRetryScheduler(config.getComponent(ConflictRetryExecutor::class.java).executor))
}
```

Add: `HandlerInterceptorRegistry` decorator (`registerCommandInterceptor`), `CorrelationDataProviderRegistry.registerProvider`
(register in the enhancer, not lazily), the scheduler with properties. Pitfall 1: split the `GeneralConverter` registration
(lines 53-55) out so the Spring application does not register it (Boot's `JacksonConverterAutoConfiguration` already does);
expose `CoursesJsonModule` as a Boot Jackson module bean. Keep `// UPSTREAM:` marker comments.

---

### `C/CommandServiceApplication.kt`, `CommandServiceConfiguration.kt` (config)

**Analog (wiring only):** `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt`
(plain-Java registration of the enhancer plus recorder; read it for the `ComponentRegistry` shape). No Spring Boot
application exists yet, see No Analog Found. `build.gradle.kts` needs `org.jetbrains.kotlin.plugin.spring` (A1),
`axoniq-spring-boot-starter`, `axon-kotlin`, actuator, webflux; analog for dependency declaration style is
`backend/command-service/build.gradle.kts` lines 7-32 (`implementation(libs.axon.eventsourcing)`, `testFixturesApi(...)`,
`integrationTestImplementation(project(":tooling:test-support"))`). Add `componentTestImplementation(...)` the same way. The
KDoc of the enhancer says "Phase 3 exposes it as a Spring bean": declare it as a `@Bean ConfigurationEnhancer` in
`CommandServiceConfiguration`.

---

### Slices `C/slice/{registerstudent,createcourse,subscribe,unsubscribe}/` (command handler + decision model)

**Analog for handler rule order and appends:** `CapacityHarness.decide` lines 113-121 (the harness is replaced by the real
slice; delete it with the first slice, Pitfall 6).

```kotlin
private fun decide(command: SubscribeStudent, context: ProcessingContext, facts: CourseFacts): SubscribeResult =
    when {
        facts.capacity == null -> SubscribeResult.Rejected(RejectionCode(COURSE_NOT_FOUND))
        facts.subscribed >= facts.capacity -> SubscribeResult.Rejected(RejectionCode(COURSE_FULL))
        else -> {
            EventAppender.forContext(context).append(StudentSubscribed(command.courseId, command.studentId))
            SubscribeResult.Subscribed
        }
    }
```

Target shape (03-RESEARCH Patterns 2 and 3): `@EventSourced(idType = ...)` class with a
`@ForcedEntityCreator constructor()` (no payload; an `@InjectEntityId` parameter is allowed; the only creator on the
class; the line above `@EventSourced` carries a `// UPSTREAM: UP-0014` comment, D-26 as amended),
`companion object { @JvmStatic @EventCriteriaBuilder fun criteria(id) }` using `EventCriteria.either(...)` and
`andBeingOneOfTypes(eventName<...>())`, `@EventSourcingHandler` folds, and a `@CommandHandler` taking
`@InjectEntity` plus `EventAppender`, returning the sealed result via a straight `when` in D-16 order with constants from
the `*Rejection` object. Every slice, creation included, injects a decision (Pitfall 3). Slices never import each other.
Open Question 1 (composite ID resolver) is a spike test in the first slice. Concrete excerpts for the AF5 annotations come
from `.claude/skills/dynamic-consistency-boundaries/references/examples.md` section 1 and the spike 001 `Domain.kt` (see
No Analog Found); both excerpts show the plain `@EntityCreator`, which yields no entity without events in 5.4.2, so
slices use `@ForcedEntityCreator` instead (UP-0014).

---

### Slice decision tests (`*Test.kt`, AxonTestFixture given-when-then) (test, request-response)

**Analogs:** `C/test DecisionCaptureEngineTest.kt` and `KotlinTagResolverTest.kt` for structure and kotest matchers
(`io.kotest.matchers.shouldBe`), `TestIds` for deterministic IDs. Fixture API per 03-RESEARCH Pattern 7
(`whenever` and `exception` from `axon-kotlin-test`; `appendedWithTags` helper over `CollectingDecisionRecorder`).
Tag every decision test with `@Tag("SUBS-05")`-style requirement IDs (D-31). Register the enhancer on the fixture
configurer the way `CommandServiceTestApplication.start` does.

---

### Integration race tests (`SubscribeRaceIntegrationTest.kt`, `NarrowBoundariesIntegrationTest.kt`, `IdempotencyIntegrationTest.kt`)

**Analog:** `backend/command-service/src/integrationTest/.../ConditionalAppendIntegrationTest.kt` lines 38-70, 94-103.

```kotlin
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ConditionalAppendIntegrationTest {
    private lateinit var application: CommandServiceTestApplication
    private lateinit var pool: ExecutorService

    @BeforeAll
    fun startApplication() {
        application = CommandServiceTestApplication.onAxonServer(AxonServerEnvironment.address)
        pool = Executors.newFixedThreadPool(CONCURRENT_UNITS)
    }
    @AfterAll
    fun stopApplication() { pool.shutdownNow(); application.close() }

    @Test
    fun `an append with an outdated marker for overlapping criteria is rejected`() {
        val course = CourseId.random()          // fresh IDs, store never purged (D-16)
        val barrier = ArrivalBarrier(CONCURRENT_UNITS)
        ...
    }

    private fun seed(vararg events: Any) {
        application.unitOfWorkFactory.create().executeWithResult { context ->
            EventAppender.forContext(context).append(*events)
            CompletableFuture.completedFuture(Unit)
        }.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }
```

Copy the lifecycle, the fresh-ID discipline, `ArrivalBarrier` plus fixed pool, and `causeChain()`. Size the pool to the
contender count (40 for the SC2 test, 2 for narrow cases). Assert on records (`CollectingDecisionRecorder`), never on
timing (Pitfall 12). Use `maxRetries = 1` for the overload test.

---

### Konsist rules (new `*ArchitectureTest.kt`, amend `MessageArchitectureTest.kt`)

**Analog:** `tooling/architecture/src/architectureTest/.../MessageArchitectureTest.kt` lines 17-60, 77-85.

```kotlin
class MessageArchitectureTest {
    private val messageClasses: List<KoClassAndInterfaceAndObjectDeclaration> =
        ArchitectureScopes.backend().classesAndInterfacesAndObjects().filter { declaration ->
            declaration.annotations.any { it.name in MODULE_OF_MESSAGE_ANNOTATION }
        }

    @Test
    fun `every message names ...`() {
        messageClasses.assertTrue(strict = true) { declaration ->
            ...
            if (!namespaceIsRegistered) addFailureReason("${declaration.name}: namespace must be MessageNamespace.COURSES")
            namespaceIsRegistered && nameIsClassName && versionIsLiteral
        }
    }
```

Pitfall 2 fix, line 31: accept `MessageNamespace.DIAGNOSTICS` only for classes in the `diagnostics` package. New rules copy
this shape (`ArchitectureScopes.backend()`, `assertTrue(strict = true)`, `addFailureReason`): slice packages never import each
other; events package property types limited to IDs/`String`/`Int`/`Long`/`Boolean`/collections (D-20); every
`@EventTag` in `diagnostics` uses `Tags.DECISION` and nothing else does; decision tests carry a requirement-ID `@Tag`;
a golden file exists per event class; a page exists under `docs/event-model/` per `@CommandHandler` command. Update
`ScopeSanityArchitectureTest.kt` for new packages.

---

### Catalogue generators and drift checks (`RuleCatalogueGenerator`, `RejectionCatalogueGenerator`, Mermaid render task)

**Analogs:** `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersions.kt` (generator) and
`governance/GeneratedFileCheck.kt` (drift), with the task pair convention `generateComposeVersions` / `checkComposeVersions`.
Image pinning: `ContainerImageArguments.kt` and the `image-*` catalog entries read by `tooling/test-support/.../ContainerImages.kt`;
add `image-mermaid-cli` the same way (tag and digest). Pitfall 8: generated Markdown must be Prettier-stable. Read these
files at planning time; they were not excerpted here.

---

### Kover aggregation and Qodana

**Analogs:** `build-logic/src/main/kotlin/courses.test-suites.gradle.kts` (per-module Kover already applied) and
`courses.root.gradle.kts` (root-level check wiring); `qodana.yaml`, `scripts/qodana.sh`. Read before editing; the Kover
DSL (`rule`, `bound`, `CoverageUnit.BRANCH`, class-name globs) is in 03-RESEARCH "Kover notes". The isolated-projects
check (A2) is the first task. `governance/governed-paths.txt` must list every new governed file (D-27, Pitfall 11 for
module `build` paths in `qodana.yaml`).

---

### Event Modeling pages

**Analog:** `docs/templates/event-model-slice.md` (to be fixed per D-36) and `docs/templates/adr.md` for ADRs. Mermaid
sources as `.mmd` beside each page, light and dark SVG through `<picture>`.

## Shared Patterns

### Central decorators, no cross-cutting code in slices
**Source:** `C/CommandServiceConfigurationEnhancer.kt` lines 52-92
**Apply to:** capture, retry, idempotency, correlation data, tag resolver. All register through the one enhancer bean;
`// UPSTREAM: UP-000n` comments mark each workaround (ADR-0013).

### Typed business rejection
**Source:** `K/Rejection.kt` lines 12-34 and `SubscribeStudent.kt` lines 26-37
**Apply to:** all four result types and rejection-code objects. Rejection is a value, never an exception; overload is a
separate typed exception (D-34).

### Tag registry and event naming
**Source:** `K/Tags.kt`, `MessageNamespace.kt`, `CourseEvents.kt`
**Apply to:** every event class; keys only via `Tags.*`; message names fixed explicitly.

### Deterministic concurrency testing
**Source:** `CapacityHarness.kt` lines 158-178 (`ArrivalBarrier`), `ConditionalAppendIntegrationTest.kt`
**Apply to:** retry, race, narrow-boundary and idempotency integration tests; unit tests of retry timing inject a seeded
random.

### Test conventions
**Source:** `KotlinTagResolverTest.kt`; `TestNamingArchitectureTest.kt` (suffix rules)
**Apply to:** all tests: prose backtick names, kotest matchers, `TestIds`/`IdArbs` fixtures, requirement-ID tags on
decision and race tests only.

## No Analog Found

| File | Role | Data Flow | Reason |
|---|---|---|---|
| `C/CommandServiceApplication.kt`, `application.yml`, componentTest Spring context | config / test | request-response | No Spring Boot application, `@SpringBootTest` or `@ConfigurationProperties` exists in tracked source yet; use 03-RESEARCH "Component test shape" and Pitfall 1 |
| `@EventSourced` / `@EventCriteriaBuilder` / `@InjectEntity` slice classes | model / controller | CRUD | Tracked source has only the explicit-`CommandHandler` harness. The annotated model lives in `.planning/spikes/001-decision-record-capture/src/main/kotlin/spike/Domain.kt` (planning artifact, not a code analog to import); canonical text in `.claude/skills/dynamic-consistency-boundaries/references/examples.md` section 1 and 03-RESEARCH Pattern 2 |
| `FullJitterRetryPolicy`, `CommandOverloadedException` | service | request-response | Only Axon's own policies exist; code is in 03-RESEARCH Pattern 5 |
| `IdempotencyInterceptor`, `CorrelationDataProvider` | middleware | request-response | No handler interceptor exists yet; code is in 03-RESEARCH Pattern 4 |
| Konsist `@Tag` / golden-file / page-per-handler rules and the rule catalogue | test / utility | batch | No existing rule reads JUnit annotations or the file system of docs; the shape is `MessageArchitectureTest.kt` |
| Mermaid render Gradle task with a Docker image | utility | file-I/O | Closest is `ContainerImageArguments.kt` (image as task input); no task runs a container for output files yet |
| Golden JSON tests | test | transform | `JsonRoundTripTest.kt` is the nearest; the golden-per-class completeness check is new |

## Metadata

**Analog search scope:** `backend/**`, `tooling/**`, `build-logic/src/main`, `docs/templates` (tracked files via
`git ls-files`)
**Files scanned:** about 150 tracked files listed, 14 read in full or in part
**Pattern extraction date:** 2026-11-26
**Not read (read at planning time):** `DecisionCaptureEngine.kt`, `DecisionRecord.kt`, `CommandServiceTestApplication.kt`,
`TypedId.kt`, `Ids.kt`, `courses.test-suites.gradle.kts`, `courses.root.gradle.kts`, `qodana.yaml`, `ComposeVersions.kt`,
`GeneratedFileCheck.kt`, `JsonRoundTripTest.kt`
