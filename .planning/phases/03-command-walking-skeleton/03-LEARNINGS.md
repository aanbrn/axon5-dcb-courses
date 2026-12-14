---
phase: 3
phase_name: "command-walking-skeleton"
project: "Axon 5 DCB Courses"
generated: "2026-12-14"
counts:
  decisions: 73
  lessons: 44
  patterns: 48
  surprises: 29
missing_artifacts: []
---

# Phase 3 Learnings: command-walking-skeleton

## Decisions

### Phase 3 starts with one end-to-end tracer (register-student)

The first plan crosses every layer in one task (kernel value type, command contract, event, JSON module, decision model,
slice registration, integration test on Axon Server) and accepts a 14-file scope exception.

**Rationale:** A horizontal "foundation" plan first would leave the slice unable to compile or run, and a tracer proves
the pattern every later slice copies.
**Source:** 03-01-PLAN.md

### Client-generated IDs; the decision never generates an ID (IDEM-02)

`RegisterStudent` carries a client-generated `StudentId` and the command never defaults it; `CreateCourse` likewise
carries a client-generated course ID. A duplicate ID is a typed business rejection, never an overwrite, so a create
command is safely repeatable with its key and a new key yields a rejection, never a second entity.

**Rationale:** The caller owns identity, so a retried or duplicated create cannot produce a second entity (IDEM-02).
**Source:** 03-01-PLAN.md, 03-01-SUMMARY.md, 03-UAT.md

### One narrow decision model per slice, restricted by `eventName<T>()` (ADR-0026)

Each slice has exactly one `@EventSourced` model with a companion `@JvmStatic @EventCriteriaBuilder`, criteria built
from `Tag.of(Tags.X, id.toString())` plus `andBeingOneOfTypes(eventName<E>())`. `eventName<T>()` reads namespace and
name from the `@Event` annotation, so criteria never hold type-name string literals. The handler is a single `when` and
holds no capture, retry or idempotency code (D-10, D-26). STATE records the phase outcome: every DCB invariant of the
walking skeleton lives in one narrow decision per command slice, and unique name, capacity and the per-student limit are
proven under real concurrency on Axon Server.

**Rationale:** A narrow boundary only conflicts with the commands that really compete for the same facts, and keeping
cross-cutting code out of slices keeps each slice a pure business rule.
**Source:** 03-01-PLAN.md, STATE.md

### Every decision model has a single `@ForcedEntityCreator` and registers in `registerCommandSlices()` (UP-0014)

The model's only creator is `@ForcedEntityCreator constructor(@InjectEntityId key)` (or the no-payload form for a
single-ID model), with an `// UPSTREAM: UP-0014` comment above `@EventSourced` and the slice file listed in the
Workaround section of `docs/upstream/0014-entity-creator-without-events.md`. Each new slice adds its registration to the
one `registerCommandSlices()` fixture function, and Spring discovers the same classes by stereotype. Quick task
261126-lvr prescribed `@ForcedEntityCreator` instead of the no-payload `@EntityCreator` across the phase artifacts
(D-26, research, patterns, plans 03-08, 03-12, 03-25) and recorded UP-0014.

**Rationale:** The append must always carry a consistency condition (non-null marker), even before any event of the
entity exists; the component test of plan 03-10 proves both registration paths agree.
**Source:** 03-01-SUMMARY.md,
03-08-PLAN.md, 03-08-SUMMARY.md, 03-12-PLAN.md, 03-12-SUMMARY.md, STATE.md

### Single-ID entities are registered with the underlying `UUID` (UP-0005 workaround)

`@TargetEntityId` on a value class resolves the unboxed UUID, so `@EventSourced(idType = UUID::class)` and
`EventSourcedEntityModule.autodetected(UUID::class.java, ...)` are used while the criteria builder takes the value-class
ID. Both places carry a `// UPSTREAM: UP-0005` marker and the record has `workaround: true` listing both locations
(ADR-0013).

**Rationale:** It works around the framework defect while keeping TypeID tag strings in the criteria.
**Source:**
03-01-PLAN.md, 03-01-SUMMARY.md

### Composite entity ID as an ordinary data class with a resolver named on the handler parameter

`NewCourseKey(courseId, normalizedName)` is registered as the id type and an `EntityIdResolver` is named on
`@InjectEntity(idResolver = ...)`; no entity-level resolver definition is needed. Plan 03-12 copied the shape for
`SubscriptionId` and `EnrolmentKey`.

**Rationale:** It settles RESEARCH Open Question 1 for every later slice; a plain data class (never a value class) works
as a composite key.
**Source:** 03-08-PLAN.md, 03-08-SUMMARY.md, 03-12-SUMMARY.md

### Business rejection is a returned value, with rejection codes in the contracts (D-07, D-16, D-17)

The handler returns `Rejected(code)` and appends nothing; the decision record shows `NothingAppended`. Codes live in an
`object <Name>Rejection` next to the command (`student-already-registered`, `course-already-exists`,
`course-name-taken`, the five subscribe codes, `not-subscribed`). `StateChangingCommand<R>` is a marker with no members
whose `R` is read by reflection for idempotent outcome restore. The codes are persisted and public; the KDoc of each
`RejectionCode` names its rule and requirement, and the generated catalogue takes the rule from that KDoc.

**Rationale:** Business failures are expected outcomes, not errors, and a released code is a public contract that must
never change meaning.
**Source:** 03-01-PLAN.md, 03-01-SUMMARY.md, 03-08-PLAN.md, 03-12-PLAN.md, 03-12-SUMMARY.md

### Rule order in a handler is a straight `when` and fixes the code of a repeated command (D-16)

Create-course checks `course-already-exists` before `course-name-taken`; the decision sets `courseExists` and
`nameTaken` independently, so an event matching both leaves the ID rule to win. Subscribe checks `student-not-found`,
`course-not-found`, `already-subscribed`, `student-course-limit-reached`, `course-full`.

**Rationale:** A fixed order makes the answer to any combination of broken rules deterministic, and tests cover every
adjacent pair.
**Source:** 03-08-PLAN.md, 03-08-SUMMARY.md, 03-12-PLAN.md, 03-12-SUMMARY.md

### The subscribe decision holds exact per-axis counts; the limit is a domain constant (D-15)

`seatsTaken` on the course axis, `coursesHeld` on the student axis and an `alreadySubscribed` flag set when an event
matches both axes; no derived, rounded or cached quantity exists. `MAX_COURSES_PER_STUDENT = 3` is a domain constant,
not configuration.

**Rationale:** Exact counts over the sourced events are the only state the invariants need, and a business limit is a
rule, not a setting.
**Source:** 03-12-PLAN.md, 03-12-SUMMARY.md

### Unsubscribe reads no existence facts and answers `not-subscribed` for unknown entities (D-18)

The unsubscribe boundary is one criterion with both tags restricted to the two subscription events. Unknown entities
have no subscription events for the pair, so they answer `not-subscribed`.

**Rationale:** The narrowest boundary cannot conflict with other students or courses.
**Source:** 03-12-PLAN.md,
03-12-SUMMARY.md

### Slices own their key type and import nothing from other slices (D-26)

`EnrolmentKey` and its resolver duplicate the shape of `SubscriptionId` on purpose, and an acceptance grep checks that
`slice.subscribe` is not referenced from the unsubscribe slice.

**Rationale:** Slice independence is worth a small duplication; later the architecture rules enforce it.
**Source:**
03-12-PLAN.md, 03-12-SUMMARY.md

### STUD-02 is split; COURSE-07 covers course existence (D-31)

STUD-02 is narrowed to student existence and the new COURSE-07 covers course existence, both mapped to Phase 3. Rejected
alternatives: STUD-03 for course existence, and two new IDs with STUD-02 retired. Tests carry `STUD-02` on
`student-not-found` cases and `COURSE-07` on `course-not-found` cases.

**Rationale:** One requirement per rule keeps test tags exact.
**Source:** 03-12-PLAN.md, 03-12-SUMMARY.md

### Test tags name business rules only, and only a requirement the test proves (TEST-15)

Unsubscribe tests carry `SUBS-06` only, because the unknown-student and unknown-course cases assert `not-subscribed` and
do not prove existence; `TEST-01` is not used as a tag. Freed-seat cases in `SubscribeStudentTest` carry `SUBS-06` next
to `SUBS-05` or `SUBS-03`. Decision tests are the sub-packages of `command.slice`; the root `slice` package holds shared
helpers whose tests stay untagged infrastructure tests.

**Rationale:** Tagging a test with a rule it does not prove, or tagging infrastructure tests to fill the catalogue,
would make the generated business specification lie.
**Source:** 03-12-PLAN.md, 03-12-SUMMARY.md, 03-24-PLAN.md,
03-24-SUMMARY.md

### Event properties use permissive types only (D-20)

Event properties may be IDs, `String`, `Int`, `Long`, `Boolean`, lists or sets of these, nullable forms and
events-module classes obeying the same rule. `StudentRegistered` carries `name: String`, never `StudentName`, while the
command carries the validated value type; validating kernel types (`CourseName`, `StudentName`, `Capacity`,
`IdempotencyKey`) are rejected in events by an architecture rule.

**Rationale:** Stored facts must stay readable after validation rules change (D-20, D-25).
**Source:** 03-01-PLAN.md,
03-14-PLAN.md, 03-14-SUMMARY.md

### `CourseCreated` records the uniqueness key

`CourseCreated(courseId, name, normalizedName, capacity)` carries the display name and the normalised name, and
`normalizedName` carries the `course-name` tag next to the `course` tag. The event version stays "1" because nothing was
persisted outside test containers. Decision and event both use the single `CourseName.normalized` function.

**Rationale:** The decision needs the normalised name as a tag (the one allowed denormalisation, D-21, D-25), and one
normalisation function prevents two keys for one name (D-13).
**Source:** 03-08-PLAN.md, 03-08-SUMMARY.md

### Kernel vocabulary lands before any mechanism uses it

Tag keys `course-name`, `idempotency`, `decision`, namespace `courses-diagnostics`, the four `MetadataKeys`
(`idempotencyKey`, `commandFingerprint`, `commandId`, `attempt`) and `IdempotencyKey` are defined and tested in plan
03-02.

**Rationale:** The idempotency mechanism (03-13) and the diagnostics plans then only consume them, so parallel plans do
not collide on the kernel.
**Source:** 03-02-PLAN.md, 03-02-SUMMARY.md

### `IdempotencyKey` accepts only the canonical lower-case UUID text, and `parse` stays version-agnostic

`parse` demands round-trip equality of `UUID.fromString(text).toString()` with `text`, refusing upper case, braces and
short forms. Scope is global in v1; a user scope later adds a second tag instead of changing the value (D-11). `parse`
accepts any canonical lower-case UUID version, because clients generate keys (D-12) and a key derived from a triggering
event (Phase 10) is computed, not generated.

**Rationale:** One key can never yield two tags (T-03-32), and a version check would refuse legitimate computed keys.
**Source:** 03-02-PLAN.md, 03-02-SUMMARY.md, 03-27-PLAN.md, 03-29-PLAN.md

### Test helpers fixed early so later plans touch no slice test

`shouldHaveAppended` is the one definition of an appended event's domain tags (last committed record's single event type
and every tag except `idempotency`, as an exact set). `CommandServiceTestApplication.send` takes a defaulted
`IdempotencyKey` parameter instead of an overload, and `CommandServiceFixture.keyed()` is the one place that builds the
idempotency metadata. Criteria in slice specifications are asserted by containment. `CommandServiceFixture.create`
builds an `AxonTestFixture` on `CommandServiceConfigurationEnhancer` and `registerCommandSlices()`.

**Rationale:** Plan 03-13 adds the idempotency tag and a key criterion to every decision without editing any slice test,
and decision tests prove the production wiring (T-03-33, D-12).
**Source:** 03-02-PLAN.md, 03-02-SUMMARY.md

### `normalizeCourseName` is the one public, one-way uniqueness-key function; collapse runs before trim

NFKC, collapse whitespace, trim, `lowercase(Locale.ROOT)`; no ICU4J (D-13). It is public because the decision, tagging
and Phase 8 renames must share it, and one-way because the result is persisted as the `course-name` tag value. The
plan's trim-then-collapse order was changed to collapse-then-trim to keep the function idempotent; the result is
identical for every input the plan describes, and the KDoc states why. ADR-0022 records it.

**Rationale:** A persisted key must be idempotent and locale-independent before any decision writes it; property tests
pin it first.
**Source:** 03-03-PLAN.md, 03-03-SUMMARY.md, 03-20-SUMMARY.md

### Value types cross JSON only through validating constructors

`StudentName`, `CourseName` and `Capacity` deserializers wrap the `IllegalArgumentException` (via
`weirdStringException`/`weirdNumberException`) so a bad value fails deserialisation with the original failure as cause.
A stored untrimmed name is refused, never repaired, and `Capacity` is read only from an integer JSON number
(`VALUE_NUMBER_INT`).

**Rationale:** An invalid value must not exist anywhere, including after a JSON hop (ADR-0022).
**Source:**
03-03-PLAN.md, 03-03-SUMMARY.md

### `knowledgeMarker` folds exactly like Axon's append position

The capture keeps the first marker, replaces `ORIGIN`, otherwise takes `lowerBound` (as
`DefaultEventStoreTransaction.updateAppendPosition`), so a decision that appends has
`knowledgeMarker == consistencyMarker`, and a decision that appended nothing records the position its knowledge ends at
(D-06 item 5, DEMO-01). Sourced marker entries are still kept out of `sourcedEvents`.

**Rationale:** Phase 11 must be able to reproduce what a rejected decision saw.
**Source:** 03-04-PLAN.md,
03-04-SUMMARY.md

### The rejection code reaches the record through a processing-context resource and a wrapping interceptor

`DecisionCaptureKeys.REJECTION_CODE` is a `Context.ResourceKey<String>` that the capture only reads at `finish`.
`RejectionCodeInterceptor` maps the result stream, puts the `Rejection` code on the context and never alters the result;
it is registered before the idempotency interceptor so it is outermost and `idempotency-key-reused` reaches the record
too (D-02).

**Rationale:** Slice code stays free of capture concerns (D-10, D-26).
**Source:** 03-04-PLAN.md, 03-04-SUMMARY.md,
03-16-PLAN.md, 03-16-SUMMARY.md

### Conflict retry: handling side, capped full jitter, configurable bounds (ADR-0024)

Delay before retry n is uniform in `[0, min(cap, base * 2^n)]` ms; defaults `courses.command.retry.base` 5 ms, `cap` 250
ms, `max-retries` 25, bound to `ConflictRetryProperties` and validated in `init`. Retry decorates the handling side at
`Int.MIN_VALUE + 10` because the conflict type is lost after the Axon Server hop (UP-0003); quick task 261128-9ax ran an
experiment with a dispatch-side `RetryPolicy` matching the conflict by message text, and quick task 261129-hsq folded
UP-0019 into UP-0003. ADR-0024 refines ADR-0006 without editing it and records the measured margin.

**Rationale:** A fixed 10 attempts with uncapped back-off failed beyond about 11 contenders (concern WR-01); 25 retries
leave margin over a 40-way race at capacity 10 with a worst-case wait near 6 s.
**Source:** 03-05-PLAN.md,
03-05-SUMMARY.md, 03-20-PLAN.md, 03-20-SUMMARY.md, STATE.md

### Only conflicts are retried; exhaustion is a typed, text-free `CommandOverloadedException`

Only a cause chain holding `AppendEventsTransactionRejectedException` is retried; other failures pass unchanged at once.
On exhaustion the caller gets a `CommandExecutionException` carrying `CommandOverloaded(attempts)` with code
`command-overloaded` (technical, not a `RejectionCode`), deliberately not an `AxonNonTransientException`; its message
never carries store text (T-03-10). Attempts are `maxRetries + 1`, translated at the scheduler boundary by
`OverloadTranslatingRetryScheduler` through `MessageStream.onErrorContinue`. `CommandOverloaded` carries
`@JsonIgnoreProperties(ignoreUnknown = true)` so its constant `code` property does not break reading the details across
the hop. Quick task 261129-ezd later closed T-03-10 (overload leaking store text across the hop) and T-03-33, and
261129-gpj prepared upstream reports for the Axon defects found on the way (UP-0018 and the connector's cause handling).

**Rationale:** The Phase 5 BFF can answer 503 with `Retry-After`; the code and details shape are costly to rename later
(D-34).
**Source:** 03-05-PLAN.md, 03-05-SUMMARY.md, 03-20-SUMMARY.md, STATE.md

### Diagram drift check compares a stamp, not rendered bytes (ADR-0017)

The first line of each rendered SVG is `<!-- diagram source-sha256=... image=... svg-sha256=... -->`; `checkDiagrams`
compares source hash, image reference and content hash. ADR-0017 records stamped light and dark SVG through `<picture>`,
Docker needed to render but not to check, and the revisit condition (GitHub renders Mermaid 11.15+ without an
overlapping toolbar). It became the first ADR of the phase so later ADRs follow without a gap.

**Rationale:** Drift is visible without Docker and without byte-identical rendering across arm64 and amd64 (D-36,
Pitfall 9); no `--platform` pin is needed, and the committed SVG reflects whoever rendered last.
**Source:**
03-06-PLAN.md, 03-06-SUMMARY.md, 03-09-PLAN.md, 03-09-SUMMARY.md

### `image-mermaid-cli` is pinned by tag and multi-arch index digest and is not a compose image

The catalog entry was re-resolved from the registry at execution time (OCI index digest).
`ComposeVersions.TEST_ONLY_IMAGES` became `NON_COMPOSE_IMAGES` (ryuk, mermaid_cli), keeping the image out of
`compose/versions.env`; Renovate tracks it through the existing `image-*` manager.

**Rationale:** Supply-chain pinning (T-03-20) without polluting the compose versions file.
**Source:** 03-06-PLAN.md,
03-06-SUMMARY.md

### Diagram rendering task design

`docker` is resolved to an absolute path through `ExecutableOnPath` (JDK-6413313 caches the daemon's PATH) and is an
`@Internal` task property, so tests substitute a fake script and a missing Docker fails only `renderDiagrams`. Host
uid/gid come from `com.sun.security.auth.module.UnixSystem`, so the task supports Unix-like hosts only. `renderDiagrams`
is documentation-group and outside `check`; `checkDiagrams` is verification-group, in `check`, and ordered
`mustRunAfter(renderDiagrams)`. The touched `courses.root.gradle.kts` and `.editorconfig-checker.json` (excluding
generated `-light`/`-dark` SVGs) are governed paths.

**Rationale:** Rendering needs Docker and is a developer action; checking must run everywhere.
**Source:**
03-06-PLAN.md, 03-06-SUMMARY.md

### Spring and licence additions where first needed

`spring-context` (for `@Component`) and `spring-boot` (for `@ConfigurationProperties`) are version-less catalog aliases
governed by the Spring Boot BOM and added as `implementation` of `:command-service`. `axoniq-spring-boot-starter` and
`axoniq-spring-boot-autoconfigure` get per-artifact exceptions in `governance/dependency-licences.json` and NOTICE lines
worded like the existing Axoniq entries; the file is governed, so the diff is read before merge. `StudentEvents.kt`
keeps its planned name with a reasoned `@file:Suppress("MatchingDeclarationName")`.

**Rationale:** The starter exposes Spring only at runtime, and governed changes need the author's review (D-31,
ADR-0012).
**Source:** 03-01-SUMMARY.md, 03-05-SUMMARY.md

### `DecisionRecorded` holds the record core only

The diagnostics event stores types, tags, criteria, markers and codes. The outcome is a plain string from
`DecisionOutcomes` and a failure is reduced to its simple class name; no payload, sourced event, conflicting event or
typed name is stored. The author ruled at UAT tests 2 and 117 that the normalised `course-name` tag value in criteria
and tags is acceptable under the prohibition, which closes the redaction question raised in plan 03-07.

**Rationale:** The shape stays permissive (D-20) and mitigates T-03-04.
**Source:** 03-07-PLAN.md, 03-07-SUMMARY.md,
03-UAT.md, 03-VERIFICATION.md

### Decision records are best-effort diagnostic events in the DCB context with a single tag (ADR-0020)

Each attempt is appended through `EventStore.publish(null, batch)` in the namespace `courses-diagnostics` with only the
`decision=<commandId>` tag, so the capture never records its own append, no idempotency tag is added, and a domain
criterion never selects the record (D-02, T-03-06). A record without a command id or command type is skipped. A separate
Axon Server context was rejected on probe evidence (`maxContexts: 1`, `403 [AXONIQ-1700]`), and the `RecordDecision`
fallback was not needed; ADR-0020 quotes only public probe output (T-03-25). The decorator plus `publish(null, ...)`
path is the one capture path (D-03 not needed).

**Rationale:** Diagnostics must never disturb a business decision; a promote would be forced only by an Axon release
that removes the `@Internal` seam without the public extension point of UP-0001.
**Source:** 03-07-PLAN.md,
03-07-SUMMARY.md, 03-20-PLAN.md, 03-20-SUMMARY.md, STATE.md

### Decision record publication is bounded and non-blocking

`record()` only maps and offers to a bounded `ArrayBlockingQueue` (capacity 10 000); one daemon worker drains batches of
up to 100. A full queue drops and counts, and a failed publish is counted and logged by exception type only, never the
throwable or a payload. A defaulted `shutdownTimeout` constructor parameter keeps the 5 s default but lets a test with a
store that never answers close the publisher quickly.

**Rationale:** Diagnostics must never delay or fail a command (D-01, T-03-05), and a throwable's message may echo a
payload.
**Source:** 03-07-PLAN.md, 03-07-SUMMARY.md

### The recorder closes in `Phase.OUTBOUND_EVENT_CONNECTORS`, not `EXTERNAL_CONNECTIONS`

Shutdown runs the highest phase first, so this phase is after command handling stops and before the Axon Server
connection stops. The plan text said `EXTERNAL_CONNECTIONS`, where the store connection itself stops and the last batch
could be lost. Spring configuration and the test application use the same phase.

**Rationale:** The publisher can still flush the last records, and production and tests shut down identically.
**Source:** 03-07-SUMMARY.md, 03-10-SUMMARY.md

### Namespace rule keyed by package

`MessageNamespace.DIAGNOSTICS` is accepted only in `io.github.aanbrn.courses.contracts.events.diagnostics`, and
`COURSES` is required everywhere else. Failure reasons name the class and the expected namespace.

**Rationale:** Diagnostics isolation is structural (RESEARCH Pitfall 2).
**Source:** 03-07-PLAN.md, 03-07-SUMMARY.md

### Awaitility joins the shared test toolchain with the first eventual-consistency test

The version-less, BOM-managed `awaitility` alias is added to every JVM test suite by `courses.test-suites` (plain
artifact, not the Kotlin DSL). ADR-0010 was amended from "if needed" to say Awaitility joined in Phase 3.

**Rationale:** The asynchronous publisher needs polling assertions, never sleeps.
**Source:** 03-07-PLAN.md,
03-07-SUMMARY.md

### Command service is a Spring Boot application with health-only HTTP (D-28)

`@SpringBootApplication(proxyBeanMethods = false)` with WebFlux (no servlet container), actuator exposing only `health`
with probes, converter `jackson`, Axon Server at `localhost:8124`, retry defaults written out in `application.yml`.
`bootBuildImage` and the Spring Boot Gradle plugin stay in Phase 6. Final classes work without `kotlin-allopen` or the
Kotlin Spring plugin (assumption A1 holds).

**Rationale:** Commands arrive over Axon Server (location transparency); the only HTTP surface is health.
**Source:**
03-10-PLAN.md, 03-10-SUMMARY.md

### Spring keeps Boot's `GeneralConverter`; the enhancer registers its own only if absent

The enhancer uses `registerIfNotPresent`, and `SpringComponentRegistry.hasComponent` also looks into the bean factory,
so in Spring Boot the converter built from Boot's mapper plus the `CoursesJsonModule` bean is the only one, while
plain-Java wiring and tests keep the project mapper. The planned enhancer split was not needed.

**Rationale:** One guard avoids a converter collision in both wirings (Pitfall 1, T-03-12).
**Source:** 03-10-PLAN.md,
03-10-SUMMARY.md

### Retry property binding is tested with `ApplicationContextRunner`

The test runs `ApplicationContextRunner` over `CommandServiceConfiguration` instead of a second full `@SpringBootTest`.

**Rationale:** It proves binding and bean creation at a fraction of the cost.
**Source:** 03-10-SUMMARY.md

### The capacity harness is retired in favour of `AppendBarrier`

A test-only `EventStorageEngine` decorator holds the first append of each command at an `ArrivalBarrier` after the
handler has sourced and decided and before the store is asked. `APPEND_BARRIER_ORDER = 1` sits outside the capture
decorator (order 0); it lives in `testFixtures`, is registered only when a test passes a barrier, and carries no
UPSTREAM marker because it works around no upstream defect. Retries are recognised by command identifier, because the
retry decorator re-dispatches the same message.

**Rationale:** Every contender decides on the same events, so contention is certain rather than timing-dependent (D-32,
T-03-37).
**Source:** 03-11-PLAN.md, 03-11-SUMMARY.md

### Idempotency check lives inside the command's DCB boundary (ADR-0021)

A central handler interceptor sources events tagged `idempotency=<key>` through the event store transaction of the
command's own unit of work, so the key criterion joins the append condition. A resend with the same key and fingerprint
returns the stored success and appends nothing; a rejected command changed nothing and is decided afresh; the same key
with another payload or command returns `idempotency-key-reused` of that command's result type (D-07, D-08, D-09;
ROADMAP SC3 was reworded to match D-08). ADR-0021 rejects a dedup table, business invariants as dedup, the key as a
field on every message (fallback K1, not needed) and rejection events tagged with the key.

**Rationale:** Two concurrent sends of one key conflict on append and the retry finds the first events (T-03-17, D-10);
the cost is one extra sourcing round trip and keys valid forever.
**Source:** 03-13-PLAN.md, 03-13-SUMMARY.md,
03-20-PLAN.md, 03-20-SUMMARY.md, STATE.md

### One kernel rejection code for key reuse; missing or malformed keys are technical errors

`IdempotencyRejection.IDEMPOTENCY_KEY_REUSED` is declared once in the kernel. A missing key, an upper-case key or a
non-canonical UUID text fails the command with `IllegalArgumentException` and appends nothing (D-12); an event of a key
without a fingerprint is an `IllegalStateException`, not a reuse.

**Rationale:** Every command result can carry the reuse code while catalogue uniqueness holds, and a protocol error is
never a business answer.
**Source:** 03-13-PLAN.md, 03-13-SUMMARY.md

### Fingerprint over canonical JSON of a tree, with an algorithm name

The fingerprint is `<command qualified name>#sha-256:<lower-case hex>` over canonical JSON with sorted properties.
Because a command arriving over Axon Server carries its payload as `byte[]`, both bytes and typed objects are turned
into a JSON tree and written with `JsonNodeFeature.WRITE_PROPERTIES_SORTED`, which changed the planned `fingerprintOf`
design. It is persisted with the first event, so it is a one-way decision.

**Rationale:** Property order and formatting never change it, both wirings agree, and the algorithm name keeps the
format evolvable.
**Source:** 03-13-PLAN.md, 03-13-SUMMARY.md

### Outcomes restored by reflection over the sealed result, keyed by command class

`CommandOutcomes` reads the `StateChangingCommand<R>` supertype argument, takes the single `data object` of `R` as
success and the subclass with one `RejectionCode` constructor argument as rejection, cached per class; any other shape
fails naming the class. It works on the command class (`success(commandType: Class<*>)`); for byte payloads the
interceptor finds the class in `STATE_CHANGING_COMMANDS` by message type name, and `CommandOutcomesTest` fails when a
contracts command is missing from that list.

**Rationale:** Generic code must build each command's own result type without a typed payload (RESEARCH Open Question
2).
**Source:** 03-13-PLAN.md, 03-13-SUMMARY.md

### The key tag comes from a `CommandMessage` only; idempotency is registered centrally

`KotlinTagResolver.resolve(event, context)` adds `idempotency=<key>` only when `Message.fromContext(context)` is a
`CommandMessage` with the key; events without a context (`DecisionRecorded`) carry none. The interceptor is registered
by decorating `HandlerInterceptorRegistry` and the metadata provider through
`CorrelationDataProviderRegistry.registerProvider`, not lazily; slices contain no `IdempotencyKey` or
`Tags.IDEMPOTENCY`.

**Rationale:** The correlation provider copies the key into event metadata, so an automation handler would otherwise tag
its events with the key of the event it handles; central registration keeps slices pure (D-10, D-26).
**Source:**
03-13-PLAN.md, 03-13-SUMMARY.md

### Scope exceptions accepted when parts only behave together

Plan 03-13 (11 files against a threshold of 10), plan 03-14 (five golden JSON data files) and plan 03-08 (a
compile-atomic event migration over 12 files) carry scope exceptions.

**Rationale:** The kernel code, fingerprint, outcomes, provider, interceptor, tag resolution and registration can only
be verified together by a resend; a changed constructor must change at every call site in one commit.
**Source:**
03-13-PLAN.md, 03-14-PLAN.md, 03-08-PLAN.md, 03-08-SUMMARY.md

### `EventCatalogue`, golden JSON per version and a D-25 tag table guard event evolution (ADR-0023)

`EventCatalogue.all` lists every `@Event` class and is walked by tests and a Konsist rule. Each event version has a
hand-written `golden/events/<Name>-v<version>.json` that must always deserialise to an equal object; version N requires
files for 1..N, and an old file is never regenerated. `EventTagsTest` compares tag sets of every catalogued event
through `resolve(event)` and `resolve(event, null)` against an explicit table. ADR-0023 adds: minimal facts, an optional
field with a default keeps the version, anything else is a new version plus an upcaster, and the actor goes in metadata;
it admits that the naming grammar (subject plus past-tense verb) is only a review convention.

**Rationale:** A new or changed event cannot skip a tag expectation, a golden file or the permissive-type rule (D-23,
T-03-38).
**Source:** 03-14-PLAN.md, 03-14-SUMMARY.md, 03-20-PLAN.md, 03-20-SUMMARY.md, 03-UAT.md

### `architectureTest` declares every file a rule reads as an input

Golden files, `docs/event-model/**`, `docs/catalogues/**` and `.planning/REQUIREMENTS.md` are declared inputs.
`serialization-jackson` gets `axon-messaging` as a `testImplementation` so `GoldenEventJsonTest` can read `@Event`.

**Rationale:** Undeclared inputs serve stale cached results (T-03-19); contracts carry Axon only as `compileOnly`, so
the annotation is absent at test runtime and reflection silently drops it.
**Source:** 03-14-PLAN.md, 03-14-SUMMARY.md

### Slice, command-contract and diagnostics-isolation architecture rules

Slice membership is the first package segment below `command.slice` (the root `slice` package is shared). Rules: no
cross-slice import, no capture/retry/idempotency import, exactly one `@EventSourced` per slice, each `@CommandHandler`
injects only a model of its own slice, the service imports no tooling, contracts import nothing of the service. Every
`@Command` implements `StateChangingCommand`; every `*Result` is sealed with one `data object` and one `Rejected`; every
`object *Rejection` lives in a command file. Only diagnostics events carry `Tags.DECISION`, and exactly one tag.

**Rationale:** A fifth slice is covered the moment its package exists, the contract rule guards the shape idempotency
restores by reflection, and no domain criterion can select a decision record (D-06, D-07, D-10, D-17, D-26, T-03-18).
**Source:** 03-15-PLAN.md, 03-15-SUMMARY.md

### A `@Suppress` reason has exactly two accepted forms

A `//` comment on the line where the annotation closes, or a `//` comment line directly above; KDoc and block comments
do not count, and the rule reads KotlinCodeView's masked text.

**Rationale:** A failure names a real omission to fix in place, never a reason to weaken the rule.
**Source:**
03-15-PLAN.md, 03-15-SUMMARY.md

### Decision reference by metadata; one shared `AttemptCounter`

Every event a command appends carries `commandId` and `attempt` metadata, so it names its decision record without
carrying it (D-04, SC4); `DecisionRecorded` carries neither. `DecisionCaptureEngine` takes the counter as a required
constructor parameter (no default), the enhancer registers one instance, the provider peeks and the capture advances;
the counter became public because Kotlin forbids an internal type in a public constructor.

**Rationale:** No second private counter can disagree, and an event and the record of its attempt agree on the attempt
number.
**Source:** 03-16-PLAN.md, 03-16-SUMMARY.md, 03-UAT.md

### Position-versus-marker convention for Phase 11

Observed on Axon Server 2026.1.8: the knowledge marker equals the token of the newest stored event when the decision
sourced, so an event was known exactly when `token <= marker`; sourcing a rejected decision's criteria and keeping
entries with `token <= knowledgeMarker` reproduces exactly what it saw.

**Rationale:** Phase 11 reconstruction must compare tokens, never sequences, with the marker.
**Source:**
03-18-SUMMARY.md, 03-UAT.md

### Concurrency proofs are never weakened; races are characterisations

No sequential dispatch where contention is the subject, no timing assertions, no swallowed exception, no store purge
between tests, no retry bound raised only to hide an exhausted race. All `CommandServiceTestApplication` factories take
a `retry` parameter so tests can run at `maxRetries = 1`; the overload test asserts at least one overload and stored
events equal to `Subscribed` results; race evidence goes to JUnit `TestReporter`. Tests for behaviour that already
exists record no RED commit. The verifier's judgment-tier verdicts on these prohibitions were PASS and the author
accepted them at UAT test 118.

**Rationale:** The proofs are the core value of the project; a RED that is only a compile error would be invalid
evidence.
**Source:** 03-17-PLAN.md, 03-17-SUMMARY.md, 03-18-PLAN.md, 03-18-SUMMARY.md, 03-UAT.md, 03-VERIFICATION.md

### The per-student limit is also raced on Axon Server

UAT test 122 offered to accept unit and overlap evidence or add a race; a second race in `SubscribeRaceIntegrationTest`
(one student, four courses) ends with exactly 3 subscribed and 1 `student-course-limit-reached`, with conflicts traced
to the student axis (quick task 261130-w50).

**Rationale:** The phase goal names all three invariants as proven under real concurrency.
**Source:** 03-UAT.md,
03-VERIFICATION.md

### Spring integration context is closed after its class

`CommandServiceIntegrationTest` uses `@DirtiesContext(classMode = AFTER_CLASS)`.

**Rationale:** Its handlers otherwise keep competing for commands of other classes on the shared Axon Server.
**Source:** 03-18-SUMMARY.md

### Event Modeling pages: rendered SVG, tests named, decision IDs kept out

The slice template embeds a `<picture>` (dark source on `prefers-color-scheme: dark`, light `<img>` with alt text) and a
Source link to the `.mmd`; each example ends with a `Test:` line (D-35, D-36). A page covers exactly the cases of its
test classes; diagrams hold only the frames the slice has (subscribe shows `StudentRegistered` and `CourseCreated` as
the facts it reads). Boundary tables list only decision-model criteria, copied from the `@EventCriteriaBuilder`, with a
note that the idempotency criterion is added by the service; codes come from the `*Rejection` object. Pages explain
rules in words instead of citing decision IDs such as D-18. The overview board shows each frame once, and overview and
slice diagrams must agree on every frame.

**Rationale:** Docs cannot drift from code (T-03-40), and public readers cannot resolve planning IDs.
**Source:**
03-09-PLAN.md, 03-09-SUMMARY.md, 03-19-PLAN.md, 03-19-SUMMARY.md, 03-23-PLAN.md, 03-23-SUMMARY.md

### Phase ADRs get fixed numbers and are written after the mechanisms exist

ADR numbers and file names were fixed in advance so sibling plans could link them in the same wave; quick task
261127-d2o (ADR-0019, Vale and typos) renumbered the Phase 3 ADRs to 0020..0024. Each ADR states what was built and
names the test or rule that confirms it in a Confirmation section. ADR-0022 records that input validation is not a
business rejection (the BFF maps construction failures to 400) and rejects ICU4J case folding.

**Rationale:** Sibling plans can link stable paths, and an ADR written after the fact records evidence, not intent.
**Source:** 03-20-PLAN.md, 03-20-SUMMARY.md, STATE.md

### One aggregated Kover report with tiered thresholds, enforced in two places

One root Kover report merges six backend modules over unit, component and integration suites. Bounds are 80/70
(lines/branches) for the whole backend (`koverVerify`) and 95/90 for the high tier, enforced by the build-logic
`CoverageTiersCheck` because `KoverVerifyRule` in 0.9.11 has no class filter. Exclusions are class patterns only, in the
governed `CoverageTiers.EXCLUDED_CLASSES`, each with a reason, and they win over tier patterns; a scope with no executed
line fails. Suite source sets are excluded in `courses.test-suites`, derived from `testing.suites`. Bounds were not
raised despite headroom, because a raise needs a decision of its own; the convention and tier code are governed paths
with matching ask rules.

**Rationale:** Coverage cannot be reached by lowering thresholds or by exclusions (D-32, T-03-26); thresholds only move
up.
**Source:** 03-21-PLAN.md, 03-21-SUMMARY.md

### Aggregated coverage runs in the integration-test job only

CI `build` excludes `:koverVerify` and `:checkCoverageTiers` because it skips the integration suite; `integration-test`
(renamed "Integration tests and coverage", same job id) runs the reports and both verifications, appends `summary.md` to
the step summary and uploads `coverage-report`. No coverage SaaS and no new third-party action. UAT test 123 confirmed
it on a real run.

**Rationale:** Integration tests contribute coverage the build job does not run.
**Source:** 03-21-PLAN.md,
03-21-SUMMARY.md, 03-UAT.md

### Generated, committed, drift-checked catalogues

`docs/catalogues/rejection-codes.md` lists every code with command, rule (first KDoc sentence) and proving tests, plus
`command-overloaded` in a separate table; `business-rules.md` lists only requirements that have a tagged test, in
REQUIREMENTS.md order. A test references a code directly or through a same-file helper. The generator is a pure
`generatedPages()` plus a top-level `main` in a cacheable `JavaExec`; `CatalogueArchitectureTest` is the check and the
task is the fix. Display width uses Unicode script/block sets, and Vale is switched off only around generated tables.

**Rationale:** Listing all ~90 requirements would bury the specification; the task and the drift test read the same
function.
**Source:** 03-22-PLAN.md, 03-22-SUMMARY.md, 03-24-SUMMARY.md

### Page and tag rules stricter than planned

`EventModelPageArchitectureTest` resolves a `Test:` name against the test classes in the page's Related tests section
and also requires diagram source, both SVGs and a `cmd` frame. Requirement tags must equal a REQUIREMENTS.md ID exactly
(`^[A-Z]+-[0-9]{2}$`), and a tag on an enclosing class applies to its functions. `IDEM-04` is tagged on the TypeID tests
that prove it, so the completeness check binds it from the first run.

**Rationale:** A missing diagram must fail `architectureTest`, not only `checkDiagrams` (DOC-05), and wrongly cased tags
must not slip through.
**Source:** 03-23-PLAN.md, 03-23-SUMMARY.md, 03-24-PLAN.md, 03-24-SUMMARY.md

### Axon annotations are covered by the pinned Qodana plugin alone

No Axon annotation goes into `.qodana/entry-points.xml` (only Spring `Bean` and `DynamicPropertySource`);
`checkQodanaProfile` rejects Axon entry points. Findings are fixed in place, never suppressed, baselined, excluded or
turned into entry points, and `failThreshold: 0` never changes. ADR-0018's Confirmation records the phase-end run.

**Rationale:** The plugin understands the annotations; entry points would hide real unused code.
**Source:**
03-25-PLAN.md, 03-25-SUMMARY.md

### Identifiers that are indexed or persisted are UUIDv7, from one kernel source (ADR-0025)

Author decision of 2026-11-30 (UAT gap G-03-114): every identifier Axon takes from `IdentifierFactory` and every
identifier project code generates is UUIDv7; third-party transient identifiers (connector instruction ids,
`UnitOfWorkFactory`, the `JdbcTokenStore` token, the update checker) are out of scope. Project code and Axon draw from
one kernel interface `UuidGenerator`, modelled on Axon's `IdentifierFactory`, so the dependency points from Axon's
factory to the kernel and never back. ADR-0025 is its own ADR: ULID is covered (UUIDv7 is its standardised successor),
KSUID and other non-128-bit formats are rejected (quick task 261130-l83).

**Rationale:** The command identifier is persisted and indexed; the kernel cannot call Axon (contracts carry Axon only
as `compileOnly`), and the 128-bit value type keeps the TypeID, UUID and PostgreSQL chain intact.
**Source:**
03-27-PLAN.md, 03-27-SUMMARY.md, 03-28-PLAN.md, 03-29-PLAN.md, 03-29-SUMMARY.md, 03-UAT.md, STATE.md

### Two generator operations named for what the caller needs

`timeOrdered()` serves identifiers whose order helps and which are no secret (entity IDs, Axon message identifiers);
`unguessable()` serves identifiers that must not be derivable from one another (idempotency keys). The security register
rests T-03-16 and AR-03-03 on UUIDv7 keys with 74 random bits drawn fresh per key.

**Rationale:** A counter step of a seen time-ordered UUID is the next valid one of the same millisecond, so a key never
uses it (RFC 9562 sections 6.2 and 6.9).
**Source:** 03-27-PLAN.md, 03-27-SUMMARY.md, 03-29-PLAN.md, 03-29-SUMMARY.md

### `Version7UuidGenerator` wraps JUG, orders under its own lock, and never runs backwards

It is an internal object over JUG 5.2.0 (`timeBasedEpochGenerator()` for `timeOrdered()`,
`timeBasedEpochRandomGenerator()` for `unguessable()`), so JUG types stay private and callers depend on the interface;
no v4 or test variant and no setter exist. `timeOrdered()` reads the clock and counts inside
`synchronized(timeOrderedGenerator)`. At UAT test 115 the author chose the fix of review finding WR-01 (clock
regression) over narrowing the contract, and the verified truth is now strictly increasing UUIDv7 under a regressing
clock.

**Rationale:** JUG reads the clock before taking its lock, and the ordering promise and the code must agree.
**Source:**
03-27-PLAN.md, 03-27-SUMMARY.md, 03-29-PLAN.md, 03-29-SUMMARY.md, 03-UAT.md, 03-VERIFICATION.md

### `UuidGenerator.instance` is a lazy property selected once through `ServiceLoader`

No registration selects the default, one replaces it, more than one fails at first use with a message naming them.
Lookup goes through the interface's own class loader (not thread-dependent), and two registrations fail instead of
warning, unlike Axon. The `lazy` initializer reports the same clear message on every access.

**Rationale:** Callers are companion functions and a static framework factory (no injection point); no mutable global is
needed, and classpath order must never silently decide every identifier.
**Source:** 03-27-PLAN.md, 03-27-SUMMARY.md,
03-29-PLAN.md

### `UuidGeneratorIdentifierFactory` lives in the command service for now

The adapter returns `UuidGenerator.instance.timeOrdered().toString()`, is named for its source rather than a UUID
version, and is registered through `META-INF/services`. It sits next to `KotlinTagResolver`; the phase that adds the
second JVM (Phase 4) must move it to a shared module, as ADR-0025 and the IDEM-04 ROADMAP row record.
`IdentifierArchitectureTest` guards no JDK random UUID call, no JUG import outside the generator file and exactly one
`IdentifierFactory` subclass.

**Rationale:** Contracts cannot host it (D-04), and a one-class module would touch three governed files for a minor gap.
**Source:** 03-28-PLAN.md, 03-28-SUMMARY.md, 03-29-PLAN.md

### Standing obligations live in the ROADMAP row of the requirement

IDEM-04 states the one-source rule and the Axon clause, and its ROADMAP row carries obligations: identifiers only
through `UuidGenerator`, exactly one `IdentifierFactory` per JVM, Phase 4 moves the factory, the frontend generates
UUIDv7 keys with unguessable bits, Phase 6 proves both `ServiceLoader` lookups in built images. Each plan that changes
requirement text or tagged tests regenerates `business-rules.md`. The DOC-03 row likewise carries the ADR rule.

**Rationale:** Plan-phase carries the row into later must-haves and `read_first`, so the obligation survives archiving.
**Source:** 03-27-PLAN.md, 03-27-SUMMARY.md, 03-28-PLAN.md, 03-29-PLAN.md, 03-29-SUMMARY.md

### ADRs that depart from aggregate practice carry a `Coming from aggregates` subsection

Plan 03-26 (UAT gap G-03-20) added a three-to-five-sentence bridge at the end of the Context of ADR-0020 to ADR-0024,
with per-ADR contrasts (knowledge marker versus sequence number, dedup table versus key tag, set validation versus
course-name tag, one stream versus one fact with several tags, stream-version versus criteria conflict). Aggregates are
never a Considered Option, and the guard sits in `docs/templates/adr.md` and the DOC-03 ROADMAP row; ADR-0025 has no
bridge because an aggregate design uses the same extension point. The author found these texts too technical (G-03-116),
so plans 03-30 to 03-32 replaced the shape (next items).

**Rationale:** No upstream artifact required the comparison (DOC-03 content-neutral, template audience-neutral, plan
03-20 mechanism-only), so the obligation must travel with every new ADR.
**Source:** 03-26-PLAN.md, 03-26-SUMMARY.md,
03-29-PLAN.md, 03-UAT.md

### Scenario-led subsection first in the Context, reading on its own (AD-2, AD-3)

Each subsection gets two to four short paragraphs, opens `## Context and Problem Statement`, and the rest of the Context
moves unchanged under `### In this project`. It tells one concrete courses-domain moment, the aggregate design, the
visible consequence and the DCB answer; it cites no decision, upstream, gap or ADR identifier and no other section.
Diagrams, code and the full cross-scenario comparison stay with DOC-07 and DOC-08 (Phase 13). ADR-0020 is framed the
other way round: the decision record is a cost DCB adds that aggregates give almost for free. The template covers the
inverted and the leave-out cases. ADR-0020, 0021, 0022, 0023, 0024 and 0026 were rewritten; the author accepted all six
at UAT test 124.

**Rationale:** The diagnosis of G-03-116 found the root cause in the brief (abstract DCB-vocabulary contrasts, capped
length, placement at the end); a level-3 heading at the start would otherwise swallow the paragraphs after it.
**Source:** 03-30-PLAN.md, 03-31-PLAN.md, 03-31-SUMMARY.md, 03-32-PLAN.md, 03-32-SUMMARY.md, 03-UAT.md, STATE.md

### A fresh-agent reader test with a majority of three replaced the sentence count (AD-1, AD-5), later removed

An independent reader agent (seeing only the subsection and a reader definition) retells scenario, aggregate outcome and
DCB answer, and a judge agent checks the retelling against points. A term fails only when at least two of three readers
report it; at least two readers must find the text clear and two judges each heading conveyed. Reader and judge run as
print-mode `claude -p --safe-mode --tools ""` with a fixed JSON schema validated with jq. The gate lived in standing
scripts `scripts/adr/reader-test.sh` and `scripts/adr/shape-check.sh` with shell tests, outside governed paths because
no CI job can run the reader test. Superseded after the phase: on 2026-12-12 the author ruled that no check lets a model
decide whether a text is clear; `reader-test.sh` was removed (quick task 261212-vcw) and reader-role reviews give
findings only (ADR-0013 amendment).

**Rationale:** A reader agent varies from run to run, so a single run decides nothing; nothing in the old gate measured
comprehension.
**Source:** 03-30-PLAN.md, 03-30-SUMMARY.md, 03-31-PLAN.md, 03-32-PLAN.md, STATE.md

### Fix a failing text, never the gate; no dictated drafts

A failing reader test is fixed in the ADR text, never in a prompt, point, script or test; after three failed rounds a
task stops as blocked. Plans give the reader, the shape and the points to convey, but no subsection text, and forbid
reusing old wording. One ADR per task keeps each task under a third of the context budget even at its cap.

**Rationale:** Dictated drafts were part of the root cause, and weakening the gate would make its verdict meaningless.
**Source:** 03-30-PLAN.md, 03-30-SUMMARY.md, 03-31-PLAN.md, 03-32-PLAN.md

### AD-6: show the label consequence inside Alice's story (ADR-0023)

After two halts at the three-round cap, the author changed the last With DCB point: show that labels are stored with
every event and never rewritten, so a renamed label would hide Alice's earlier subscriptions from her limit of three
courses, told inside the mechanism paragraph with no mention of the ADR's rules. The Decision Outcome stays unchanged.
ADR-0026 likewise says "a small piece of code" instead of "decision model" in the subsection.

**Rationale:** Pointers to rules elsewhere counted as outside references, while dropping them made the point vanish from
retellings.
**Source:** 03-32-PLAN.md, 03-32-SUMMARY.md

### Non-decision ADR edits add a dated note; the date rule was later corrected

An edit that changes no decision appends a last More Information bullet "The update of YYYY-MM-DD (plan, UAT gap)
changed no decision." with what moved. Plans 03-26 and 03-29 also kept `status` and `date` untouched, but review finding
WR-23 (fixed) noted that the front matter `date` is defined as the day of the last update, so the shape check now
accepts a bumped date.

**Rationale:** Readers must see that wording changed but no decision did.
**Source:** 03-26-PLAN.md, 03-29-PLAN.md,
03-29-SUMMARY.md, 03-30-PLAN.md, 03-REVIEW-DISPOSITION.md, 03-REVIEW-FIX.md

### Review loop rule: fix warnings, defer info

Under the author's rule of 2026-11-30, warnings of the phase reviews are fixed and info findings deferred; the author
stopped the review-and-fix loop after five rounds of the identifier rule. Of 65 findings, one stays open (IN-05, the
`UuidGenerator` substitution path with a single implementation). WR-12, WR-13, IN-20, WR-14 and IN-21 were later fixed
by quick task 261212-hgg, which turned the identifier rules into ArchUnit checks over compiled classes.

**Rationale:** Each regex fix opened new bypasses, so the right fix was a different technique, not another round.
**Source:** 03-REVIEW-DISPOSITION.md, 03-VERIFICATION.md, STATE.md

---

## Lessons

### A no-payload `@EntityCreator` does not create the entity

`AnnotationBasedEventSourcedEntityFactory` returns `null` for a no-arg creator when no first event exists unless it is
`@ForcedEntityCreator`; the first registration failed with `EntityNotFoundException` (recorded against AF 5.4.2 in the
summary).

**Context:** RESEARCH Pattern 2 prescribed `@EntityCreator` for every slice; quick task 261126-lvr corrected the phase
artifacts and recorded UP-0014.
**Source:** 03-01-SUMMARY.md, STATE.md

### The Axoniq starter exposes Spring and Spring Boot at runtime only

`@Component` and `@ConfigurationProperties` did not compile against the starter; compile-time catalog entries were
needed, and parallel plans editing the same lines conflict textually.

**Context:** The plans assumed Spring Boot was on the main classpath.
**Source:** 03-01-SUMMARY.md, 03-05-SUMMARY.md

### Plans leave out files their dependencies force them to touch

Plan file lists missed `governance/dependency-licences.json`, `NOTICE`, `build.gradle.kts`, `gradle/libs.versions.toml`,
`ComposeVersionsFunctionalTest.kt`; testFixtures helpers needed their own
`testFixturesImplementation(libs.kotest.assertions.core)`; a new `@Suppress` rule forced fixes in `TypedId.kt` and
`Doctor.kt` outside the plan.

**Context:** Each was a mechanical consequence of the planned change under the repository gates.
**Source:**
03-01-SUMMARY.md, 03-02-SUMMARY.md, 03-05-SUMMARY.md, 03-06-SUMMARY.md, 03-15-SUMMARY.md

### kotest pitfalls under JUnit and `-Werror`

A property with `filter` can loop forever against a stub whose `toString()` is empty, leaving a spinning worker. A test
whose body returns a non-`Unit` value (`runBlocking { checkAll ... }` as an expression body) is silently skipped.
Deprecated matchers (`longs.shouldBeBetween`) fail under `-Werror`, and `Codepoint.ascii()` did not compile as an `Arb`
receiver.

**Context:** Use block bodies, stubs that cannot starve a filter, and the `comparables` variants; the retry test KDocs
state the rule.
**Source:** 03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-05-SUMMARY.md, 03-27-PLAN.md

### JSON edge cases need explicit tests

A top-level JSON `null` never reaches a Jackson deserializer, so the null-capacity case is tested inside a message. A
constant property beside a constructor property (`CommandOverloaded.code`) needed `@JsonIgnoreProperties` and a
round-trip test.

**Context:** Both cross the Axon Server hop as JSON and were untested by the plans.
**Source:** 03-03-SUMMARY.md,
03-05-SUMMARY.md

### A `ThreadLocalRandom` must not be captured on another thread

The plan's default `ThreadLocalRandom.current()` was evaluated on the building thread while retries run on executor
threads; an internal `CurrentThreadRandom` resolves it per draw, and a division guard keeps `base * 2^n` from
overflowing.

**Context:** Retry back-off in plan 03-05.
**Source:** 03-05-SUMMARY.md

### Acceptance greps must survive formatting

`: CommandExecutionException\(` counted 0 after ktfmt moved the call; a JVM method name cannot contain a colon, so test
names use commas.

**Context:** Plan acceptance criteria written against unformatted code.
**Source:** 03-05-SUMMARY.md, 03-28-SUMMARY.md

### mermaid-cli needs a writable home under a host user

The documented `-u <uid>:<gid>` command crashed with `chrome_crashpad_handler: --database is required`; `-e HOME=/tmp`
fixed it. Render tests with the build cache need a random `%%` comment so a cache hit does not skip the fake `docker`.

**Context:** Found only by a manual run against the real image on arm64.
**Source:** 03-06-SUMMARY.md

### The first full build surfaces detekt, Spotless and editorconfig findings in new code

`ThrowsCount`, `ReturnCount`, `MagicNumber` (including positional literals and probe counts), `OutdatedDocumentation`,
`TooGenericExceptionCaught` (fixed with `runCatching(...).fold(...)`), `DoubleMutabilityForCollection`,
`TooManyFunctions`, undocumented companions; ktfmt reflow of KDoc and trailing commas; editorconfig-checker on
raw-string indentation.

**Context:** Recurred in plans 03-01, 03-06, 03-07, 03-10, 03-11, 03-13, 03-15, 03-17, 03-18, 03-21, 03-22, 03-24 and
03-28; each was fixed in code, never suppressed.
**Source:** 03-01-SUMMARY.md, 03-06-SUMMARY.md, 03-07-SUMMARY.md,
03-10-SUMMARY.md, 03-11-SUMMARY.md, 03-13-SUMMARY.md, 03-15-SUMMARY.md, 03-17-SUMMARY.md, 03-18-SUMMARY.md,
03-21-SUMMARY.md, 03-22-SUMMARY.md, 03-24-SUMMARY.md, 03-28-SUMMARY.md

### TDD evidence needs care

RED commits need compile scaffolding (for a component test: dependencies, logback file and application class), because a
compile failure is not RED evidence. Tests pinning behaviour that already shipped pass at once, and RED tests can pass
against a skeleton (happy paths, annotation-tagged events with Axon's default resolver); some properties pass on
identity stubs by construction. Substitute evidence is a mutation check. When a test source set cannot compile under the
green gate, the red run can be observed without being committed.

**Context:** Many plans were `type: execute` with TDD mode off, so `tdd-red-evidence` was advisory or not run (and in
03-10 the JUnit XML was overwritten by GREEN).
**Source:** 03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-04-SUMMARY.md,
03-06-SUMMARY.md, 03-07-SUMMARY.md, 03-08-SUMMARY.md, 03-10-SUMMARY.md, 03-12-SUMMARY.md, 03-27-SUMMARY.md

### Rules that conform on the tree cannot show failure

A Konsist rule passing on a conforming tree has no natural RED; the evidence is a violating-fixture run with its failure
message, or pure helpers with negative-case tests, or synthetic probes.

**Context:** Plans 03-14, 03-15 and the identifier rules of 03-28.
**Source:** 03-14-SUMMARY.md, 03-15-SUMMARY.md,
03-28-SUMMARY.md

### Requirements and bookkeeping drift across plans

`IDEM-01` stayed open after 03-02 (mechanism in 03-13) and `DOC-05` stayed open while sibling plans declared it. At plan
03-24 more domain requirements were complete than the plan text said. At verification REQUIREMENTS.md still showed 14 of
20 phase IDs unchecked although the code satisfied all.

**Context:** `requirements.ready-ids` and the completeness check read files at run time.
**Source:** 03-02-SUMMARY.md,
03-06-SUMMARY.md, 03-24-SUMMARY.md, 03-VERIFICATION.md

### A plan's own test wording can race the code it tests

"Capacity 2, the third `record()` returns at once and the drop counter is 1" depends on whether the worker already took
the first record; a latch in the fake store fixes it.

**Context:** Publisher tests of plan 03-07.
**Source:** 03-07-SUMMARY.md

### A grep gate does not prove a no-names guarantee

An eighth test publishes records whose sourced events, conflicting event and failure message contain a typed name, and
asserts the published events name only outcome, failure type and code.

**Context:** The plan's mitigation of T-03-04 was a grep for payload fields.
**Source:** 03-07-SUMMARY.md

### Do not assert behaviour a later plan delivers

A first draft asserted a rejection code on a real duplicate registration before any hook set it; the mapping was proven
by publishing a record that carries a code.

**Context:** Plan 03-07 preceded the hook of plan 03-16.
**Source:** 03-07-SUMMARY.md

### Wiring tests assert by type and description, and a mutation check proves they bite

`describeTo` of the capture engine names the delegate and recorder but not itself; removing `@Bean` from
`coursesJsonModule` made the TypeID test fail.

**Context:** Component test of plan 03-10.
**Source:** 03-10-SUMMARY.md

### Retry hides a conflict from the caller, so tests assert its effect

The old "a conflict is re-raised unchanged" test now proves the property through the conflict record and the retried
second attempt.

**Context:** Plan 03-11 retired the capacity harness.
**Source:** 03-11-SUMMARY.md

### Parallel plans collide on shared registrations and comments

Registering the real `SubscribeStudentHandler` made every test still registering the Phase 2 `CapacityHarness` fail with
`DuplicateCommandHandlerSubscriptionException`; plan 03-11 retired the harness, but neither plan depended on the other.
A stale comment naming the deleted harness survived in a file owned by a parallel plan, and
`AxonServerSerializationIntegrationTest` had to read other events until `SubscribeStudent` existed.

**Context:** Run a full build after merging both and treat a duplicate subscription as a merge-order problem.
**Source:** 03-11-SUMMARY.md, 03-12-SUMMARY.md

### The resolver depends on the payload being the deserialised command

`NewCourseKeyResolver` reads `message.payload()` as `CreateCourse` and throws otherwise; Spring and Axon Server plans
had to confirm it with commands arriving from Axon Server.

**Context:** Composite-key decisions.
**Source:** 03-08-SUMMARY.md

### The transaction keeps the first context it is asked for

`DefaultEventStoreTransaction` tags events with the context it receives first; the interceptor asked before the handler
added the command, so the key criterion matched nothing and every resend was decided again, silently. Fix: pass
`Message.addToContext(context, message)` to `eventStore.transaction`.

**Context:** Idempotency interceptor of plan 03-13.
**Source:** 03-13-SUMMARY.md

### Axon Server delivers command payloads as bytes; in-memory proof is not enough

The connector delivers the payload as `byte[]`, so designs that assume a typed payload work in memory and fail over Axon
Server. Concurrent same-key proofs and the byte path of the resend were deferred to the Axon Server plans 03-17 and
03-18.

**Context:** Plan 03-13 changed `fingerprintOf` and `CommandOutcomes` signatures.
**Source:** 03-13-SUMMARY.md

### Konsist resolution details

A parent name carries its type arguments (`StateChangingCommand<R>`); `KoTypeDeclaration.packagee` is the package of the
mentioning file, so resolve through `asClassDeclaration()?.packagee`; `Konsist.scopeFromFile` takes a
repository-relative path and doubles an absolute one.

**Context:** Plans 03-15 and 03-23.
**Source:** 03-15-SUMMARY.md, 03-23-SUMMARY.md

### A cached Spring test context steals commands on a shared Axon Server

Spring caches the context per JVM, so its handlers stayed registered and received later classes' commands; 12 tests
failed until the context was dirtied after the class.

**Context:** Plan 03-18.
**Source:** 03-18-SUMMARY.md

### Axon provides correlation data once, at the start of handling

The provider is asked before the capture advances the counter, so an event and the record of its attempt agree; a
default constructor value would have reintroduced a second counter.

**Context:** Plan 03-16.
**Source:** 03-16-SUMMARY.md

### Defaults leave a wide retry margin

At `maxRetries = 25` the 40-way race over five runs had maximum attempts 7, 7, 8, 7, 8 with 191 to 217 conflicts and no
exceptions, more than three times margin; ADR-0024 records it next to the derivation.

**Context:** Evidence A8, D-33.
**Source:** 03-17-SUMMARY.md, 03-20-SUMMARY.md

### Full-build duration dominates plan time

Full builds took 12 to 22 minutes under parallel executors (machine load above 30), mostly
`:build-logic:functionalTest`; a Qodana run with a fresh work directory was stopped after 19 minutes and left to the
post-merge gate; local `check` took 21 min cold. Even documentation-only gap plans spent most of their time in
`./gradlew build`.

**Context:** Each plan ends with a green full build as a wave-boundary gate.
**Source:** 03-01-SUMMARY.md,
03-07-SUMMARY.md, 03-09-SUMMARY.md, 03-13-SUMMARY.md, 03-14-SUMMARY.md, 03-19-SUMMARY.md, 03-21-SUMMARY.md,
03-26-SUMMARY.md, 03-27-SUMMARY.md, 03-28-SUMMARY.md, 03-29-SUMMARY.md

### The worktree sandbox constrains git and ledger writes

Compound git commands (even a heredoc containing "digit") are refused, so git runs one command per call; the plan-head
ledger in the shared `.git` could not be written and was measured with `git rev-list --count` from the base; helper
scripts stay outside the repository.

**Context:** Recurred across executors of the whole phase.
**Source:** 03-01-SUMMARY.md, 03-11-SUMMARY.md,
03-17-SUMMARY.md, 03-22-SUMMARY.md, 03-24-SUMMARY.md, 03-26-SUMMARY.md, 03-28-SUMMARY.md, 03-29-SUMMARY.md,
03-31-SUMMARY.md, 03-32-SUMMARY.md

### Known flaky and pre-existing issues

`GeneratedFileCheckFunctionalTest` and `AskRulesCheckHooksFunctionalTest` failed once each and passed on rerun;
`ForbiddenVoid` at `DecisionRecordPublisherTest.kt:273` fails only when run alone; a detekt "452 compiler errors found
during analysis" message did not fail the build (later made fatal by `DetektCompilerErrorGate`, quick task 261213-wqa).

**Context:** Left untouched by the plans, worth a look when the area is next touched.
**Source:** 03-01-SUMMARY.md,
03-13-SUMMARY.md, 03-14-SUMMARY.md, 03-15-SUMMARY.md, 03-21-SUMMARY.md, 03-22-SUMMARY.md, STATE.md

### Documented facts need checks against sources

All 41 `Test:` names of plan 03-19 were checked by script, which plan 03-23 made a permanent rule; a draft stated
capacity 1 to 10 while `Capacity` allows 1 to 1000. Whether prose matches the tests' cases still needs reading.

**Context:** Event Modeling pages.
**Source:** 03-19-SUMMARY.md, 03-23-SUMMARY.md

### Vale, typos and Prettier shape prose

Vale rejected "unsubscriptions", "tokened", "denormalisation", "deserialise", "injectable", "will", capital "I",
possessives like "JUG's", "unguessability", plurals of ULID and KSUID, "e.g." and "i.e."; typos flagged "mis-cased".
Prettier with `proseWrap: preserve` does not enforce 120-column ADR lines; reflow once with `--prose-wrap always`, which
stays stable under Spotless.

**Context:** Reword rather than extend the vocabulary.
**Source:** 03-19-SUMMARY.md, 03-20-SUMMARY.md, 03-24-SUMMARY.md,
03-26-PLAN.md, 03-29-PLAN.md, 03-29-SUMMARY.md

### Kover counts suite source sets as production code

`componentTest` and `integrationTest` classes dragged the backend to 48.1 % lines; excluding them took it to 97.6 %.
Raising high-tier branches from 83.1 % to 91.4 % took nine behaviour-asserting test files in the owning modules. A
`.gitignore` `coverage/` pattern hid the `buildlogic/coverage/` source package.

**Context:** Plan 03-21.
**Source:** 03-21-SUMMARY.md

### Prettier-stable generated tables need display-width padding

Expectations were produced by Prettier 3.10.1 itself: wide CJK counts twice, combining marks zero, separators at least
three dashes, pipes escaped.

**Context:** `MarkdownTable` of plan 03-22.
**Source:** 03-22-SUMMARY.md

### Probe controls should be minimal

A control returning constant `42` also tripped `SameReturnValue`; the Qodana launcher refuses a directory that already
contains `.idea/`.

**Context:** Phase-end Qodana probe of plan 03-25.
**Source:** 03-25-SUMMARY.md

### JUG's epoch generator is not strictly increasing under contention

It reads the clock before taking its lock; a reproduction (8 threads, 5,000 draws each) showed 26 order violations. The
fix was the lock inside `timeOrdered()`.

**Context:** Plan 03-27 assumed strict order within the JVM.
**Source:** 03-27-SUMMARY.md, 03-29-PLAN.md

### An eager initializer hides a `ServiceLoader` selection error

Two registrations surface once as `ExceptionInInitializerError` and then as opaque `NoClassDefFoundError`; a `lazy`
property reports the clear message every time.

**Context:** `UuidGenerator.instance`.
**Source:** 03-27-SUMMARY.md

### One concept, one place in test helpers

Both generator specifications share `UuidV7Bits.kt`; review findings IN-08 and IN-11 later removed further duplicates of
the UUIDv7 assertion helper and the thread helper.

**Context:** Plans 03-27, 03-28 and the review fixes.
**Source:** 03-27-SUMMARY.md, 03-REVIEW-DISPOSITION.md

### Placement decisions weigh governed-file cost

A new shared module for one class would touch three governed files and the ADR-0009 layout; a recorded move obligation
was preferred.

**Context:** `UuidGeneratorIdentifierFactory`.
**Source:** 03-28-PLAN.md

### The brief, not the wording, caused the "too technical" ADR sections

The G-03-20 fix dictated abstract mechanism contrasts in DCB vocabulary, capped them at a few sentences and gated them
by counting sentences; every check tested presence, position and sentence count, none comprehension, and the author's
reading failed it again (G-03-116). The old ADR-0022 text failed a reader test with 12 unexplained terms, while a
scenario-led probe passed three of three.

**Context:** Two gap rounds on the same ADR sections.
**Source:** 03-30-PLAN.md, 03-UAT.md

### Reader-test findings about plain writing

The same text can pass once and fail once, which the majority rule absorbs. Phrases that point at rules elsewhere count
as outside references, a closing paragraph of its own is left out of retellings, a term defined in place ("decision
model") is still counted as unexplained, and the writer's own wording ("This ADR therefore asks...") can be an outside
reference. ADR-0020 needed three rounds; "facts" and "canonical form" stayed one-reader hints.

**Context:** Rounds of plans 03-30 to 03-32.
**Source:** 03-30-SUMMARY.md, 03-31-SUMMARY.md, 03-32-SUMMARY.md,
03-32-PLAN.md

### An edit after a passing check invalidates its evidence

Review fix IN-37 changed one phrase of ADR-0020 after its passing reader round; the verifier flagged that only the shell
tests ran. The later disposition records that the reader test was rerun after IN-37 and passed in round 1. Review fixes
WR-20 to WR-24 also broke plan 03-30's byte-identity rule for the scripts.

**Context:** Verification of the gap plans and review rounds.
**Source:** 03-VERIFICATION.md, 03-REVIEW-FIX.md,
03-REVIEW-DISPOSITION.md

### Regex-based architecture rules keep leaking

Five review rounds on `IdentifierArchitectureTest` each found new bypasses (`Uuid.Companion` spellings, anonymous
subclasses in argument lists, nested parentheses, headers with `=`); the durable fix was a type-resolved check over
compiled classes.

**Context:** Review findings WR-01, WR-02, WR-04, WR-06, WR-08, WR-12, WR-13, IN-20.
**Source:**
03-REVIEW-DISPOSITION.md, 03-VERIFICATION.md, STATE.md

### Concurrency test helpers need bounded waits and an exact interrupt contract

`inParallel` waited without a bound (a deadlock hangs the build), re-set the interrupt flag before `awaitTermination`,
lost the root cause when an earlier task hung, and returned silently when a worker survived shutdown; fixes added a
single deadline and tests for each case.

**Context:** Review findings WR-07, WR-09, WR-11, WR-14, WR-15, WR-18, IN-21.
**Source:** 03-REVIEW-DISPOSITION.md

### Skill text that agents obey needs review like code

The skill told agents every non-zero Qodana exit means findings (the script also exits 1 and 2 for launcher errors),
contradicted itself on `build-logic` changes, and named an unset `$QODANA_WORK_DIR`.

**Context:** Review findings WR-16, WR-17, WR-19; IN-26 notes the skill is not a governed path.
**Source:**
03-REVIEW-DISPOSITION.md

### A gate script must accept both shapes of its base

`shape-check.sh` false-failed `rest-of-context-unchanged` when the base was already in the new shape, passed when the
last line was altered by appended text, and always failed an ADR without `## Decision Drivers`; a wrong-shaped
structured answer left an empty verdict file.

**Context:** Review findings WR-20 to WR-24, each fixed with test cases.
**Source:** 03-REVIEW-DISPOSITION.md,
03-REVIEW-FIX.md

---

## Patterns

### Slice anatomy

Contract in `contracts-commands` (command + sealed result + rejection object), event in `contracts-events`, decision
model and handler in `command.slice.<name>`, an integration test on Axon Server and a given-when-then specification;
rules are a single `when` over the sourced model.

**When to use:** Every new command slice.
**Source:** 03-01-SUMMARY.md

### Entity registered with the UUID while criteria take the value class

Register the entity with the underlying `UUID` id type and let `criteria(id: <Value>Id)` use the TypeID string tag.

**When to use:** Any slice whose `@TargetEntityId` is a value-class ID, until UP-0005 is fixed.
**Source:**
03-01-SUMMARY.md

### Composite-ID decision

`@EventSourced(idType = Key::class)` plus `@ForcedEntityCreator constructor(@InjectEntityId key)` plus
`@EventCriteriaBuilder fun criteria(key)` plus `@InjectEntity(idResolver = KeyResolver::class)`, with a plain data class
key and a no-argument resolver reading the command payload.

**When to use:** Any decision spanning more than one ID.
**Source:** 03-08-SUMMARY.md, 03-12-SUMMARY.md

### Either-of-two-tags criteria for uniqueness

`EventCriteria.either` of the ID tag and the `course-name` tag, each restricted to `CourseCreated`; the boundary is "the
events that touched this ID or this normalised name".

**When to use:** Uniqueness of a value across entities.
**Source:** 03-08-PLAN.md, 03-08-SUMMARY.md

### Two-axis decision and narrow pair decision

Subscribe uses `either(course axis, student axis)` with exact counts per axis; unsubscribe uses one criterion with both
tags (AND) restricted to the two subscription events.

**When to use:** Choose the narrowest boundary that still holds the invariant.
**Source:** 03-12-SUMMARY.md

### One fixture function registers all slices

`EventSourcingConfigurer.registerCommandSlices()` is shared by `CommandServiceTestApplication.start` and
`CommandServiceFixture.create`.

**When to use:** Every slice registration, so decision, integration and Spring component tests agree.
**Source:**
03-01-PLAN.md, 03-02-SUMMARY.md

### Slice specification on `AxonTestFixture`

`fixture.given().event(..).whenever().command(payload, keyed()).then().success().resultMessagePayload(..).events(..)`,
then `recorder.shouldHaveAppended(..)`; boundary assertions check the record's `sourcedEvents`. Tests generate fresh
keys and repeat with the same key.

**When to use:** Every decision test, with prose names and a requirement tag.
**Source:** 03-02-SUMMARY.md

### Property tests pin value types and one-way functions

Draw from the whole Unicode range mixed with tricky code points; pin idempotence, whitespace invariance, locale
independence (`tr-TR` default) and exact bounds. Through the fixture: for capacity c in 1..10 and n in 0..c,
`Subscribed` iff n < c.

**When to use:** Any valid-by-construction value, persisted normalisation or counting rule.
**Source:**
03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-12-PLAN.md, 03-12-SUMMARY.md

### Valid-by-construction value class with `of` factory

`@JvmInline value class` with `init { require(...) }`, a trimming `of(raw)`, `toString()` returning the value and a
`MAX_LENGTH` constant.

**When to use:** Names and bounded numbers.
**Source:** 03-01-PLAN.md, 03-03-SUMMARY.md

### Pin new fields in a separate test file

`DecisionRecordCoreTest` instead of editing a test file another plan migrates; resource behaviour tested by putting it
on the context inside a unit of work.

**When to use:** Extending code whose existing tests another plan owns.
**Source:** 03-04-PLAN.md, 03-04-SUMMARY.md

### Deterministic retry tests

Drive the retrying bus over a scripted `CommandBus` that fails on demand, with a seeded `SplittableRandom` and a zero
base where timing would only slow the test.

**When to use:** Any retry or back-off branch (D-32).
**Source:** 03-05-PLAN.md, 03-05-SUMMARY.md

### Typed errors that cross the hop carry a machine-readable details class

A `code` and data in a details class of the contracts module (`CommandOverloaded`), not in exception text.

**When to use:** Any failure a dispatcher or the BFF must map.
**Source:** 03-05-SUMMARY.md

### Properties classes validate in `init`

`@ConfigurationProperties` data classes with defaults fail at binding, hence at startup.

**When to use:** Every service setting.
**Source:** 03-05-SUMMARY.md

### Generator task plus Docker-free stamp check, with a fake executable

Compare facts (source hash, image reference, content hash) instead of re-rendered bytes, report
`path: reason; run ./gradlew renderDiagrams`; TestKit supplies a fake `docker` through a task property, complemented by
one real manual run.

**When to use:** Any committed generated artifact, and build-logic tasks that shell out.
**Source:** 03-06-SUMMARY.md

### Best-effort journal with a bounded queue and lazy store lookup

`record()` maps and offers to a bounded queue, one daemon worker drains batches, drops and failures are counted,
`close()` drains for a bounded time; `forConfiguration` resolves `EventStore` lazily to break the recorder, engine and
store cycle. Test applications take a recorder factory whose shutdown handler closes it in the outbound-connector phase.

**When to use:** Diagnostics that must never delay or fail the main path.
**Source:** 03-07-PLAN.md, 03-07-SUMMARY.md

### Test double through `java.lang.reflect.Proxy`

The double fails on any call the code under test must not make.

**When to use:** Narrow use of a wide Axon interface.
**Source:** 03-07-SUMMARY.md

### Read the store the way a projection does

Source in a unit of work through `EventStore.transaction(context).source(SourcingCondition)` and convert payloads with
the application's converter; the store returns no tags, so a tag is proven by sourcing with a criterion that holds it.

**When to use:** Component and integration tests of stored facts.
**Source:** 03-07-PLAN.md, 03-10-SUMMARY.md,
03-18-PLAN.md, 03-18-SUMMARY.md

### Compile-atomic migration of an event shape

A changed event constructor migrates at every call site in one commit, with the tag test renamed and the JSON round trip
asserting the new field.

**When to use:** Any event shape change before events are persisted.
**Source:** 03-08-PLAN.md, 03-08-SUMMARY.md

### Deterministic contention proof on Axon Server

Fixed pool sized to the contenders, `ArrivalBarrier` and `AppendBarrier` holding the first append round, fresh IDs per
test with the store never purged, results classified by cause chain into a sealed `Answer` with `Unexpected` asserted
empty, assertions on records and stored events (exact number of conflicts, one winner, every retry preceded by a
conflict). Seed with the barrier off, clear the recorder, then arm a new barrier; default wiring registers no barrier,
so test wiring equals production.

**When to use:** Any race on Axon Server, including the 12-way name race, the 40-way capacity race and the same-key
races.
**Source:** 03-11-PLAN.md, 03-11-SUMMARY.md, 03-17-PLAN.md, 03-17-SUMMARY.md, 03-18-SUMMARY.md

### No-false-conflict proof on records

Assert `attempt == 1` and no `Conflict` record for disjoint decisions held at the barrier.

**When to use:** Proving narrow boundaries (TEST-01).
**Source:** 03-17-PLAN.md, 03-17-SUMMARY.md

### Spring wiring via `ConfigurationEnhancer` beans

The enhancer and the recorder enhancer are beans of a `proxyBeanMethods = false` configuration; a component test
replaces Axon Server with `axon.axonserver.enabled=false` and an in-memory engine registered through a
`ConfigurationEnhancer` bean, and a recorder decorator collects records. HTTP checks use the JDK `HttpClient`
(`/actuator/env` 404).

**When to use:** Spring-level tests of Axon wiring without extra dependencies.
**Source:** 03-10-PLAN.md,
03-10-SUMMARY.md, 03-18-SUMMARY.md

### Handler interceptor sourcing a criterion in the command's transaction

Source the criterion via the event store transaction of the same context and short-circuit with
`DelayedMessageStream.create` and `GenericCommandResultMessage`.

**When to use:** Any cross-cutting rule that must stay inside the DCB boundary without slice code.
**Source:**
03-13-PLAN.md, 03-13-SUMMARY.md

### Canonical JSON for hashing

Turn objects and bytes into a JSON tree and write it with sorted properties at every level before hashing.

**When to use:** Fingerprints that must match across in-memory and Axon Server paths.
**Source:** 03-13-SUMMARY.md

### Correlation provider and registry decoration; result hooks map the stream

Stamp metadata with a `CorrelationDataProvider`, register interceptors by decorating `HandlerInterceptorRegistry` (first
registered is outermost), and hand result facts to capture with an interceptor that maps the result with `onNext` and
never alters it.

**When to use:** Any central cross-cutting stamp or hook.
**Source:** 03-13-SUMMARY.md, 03-16-SUMMARY.md

### Reflection over the sealed result type

Restore success and rejection from `StateChangingCommand<R>`, cache per class, with a completeness test over the
contracts package.

**When to use:** Generic code that must build a command's own result type.
**Source:** 03-13-PLAN.md, 03-13-SUMMARY.md

### Registry mirrored by a rule and walked by tests

A registry object (`EventCatalogue`, `STATE_CHANGING_COMMANDS`), a rule that every class is listed, and tests that
require an expectation row and a golden file per entry.

**When to use:** So a new event or command cannot skip tags, goldens or outcome lists.
**Source:** 03-14-SUMMARY.md,
03-13-SUMMARY.md

### Architecture rule evidence: helpers, violating fixtures and probes

Keep rule logic in pure helpers with negative-case tests; apply a throwaway violating edit per rule and record its
failure message; write synthetic sources to a `@TempDir` read with `Konsist.scopeFromExternalDirectory`, or a probe with
one call in code, one in a comment and one in a string; name expected in-scope files so an empty scope fails.

**When to use:** Rules that pass on the tree by design.
**Source:** 03-14-SUMMARY.md, 03-15-PLAN.md, 03-15-SUMMARY.md,
03-22-SUMMARY.md, 03-24-SUMMARY.md, 03-28-PLAN.md, 03-28-SUMMARY.md

### Rule styles and masked source text

Per-declaration rules use `assertTrue(strict = true)` with `addFailureReason`; group rules use a violation list with a
non-empty guard; text rules read the `KotlinCodeView` mask and take values from the same offsets of the raw text.

**When to use:** Every Konsist rule.
**Source:** 03-15-SUMMARY.md, 03-22-SUMMARY.md

### Boundary tables copied from the decision model, one example per ordering pair

Copy criteria from `@EventCriteriaBuilder` and codes from the `*Rejection` object; give a Given/When/Then example per
rule and per ordering pair, each ending with `Test:`. Page structure: command and caller, `<picture>` diagram with
Source link, examples, boundary table, rejection-code table, related tests and ADRs.

**When to use:** Every Event Modeling slice page.
**Source:** 03-09-SUMMARY.md, 03-19-PLAN.md, 03-19-SUMMARY.md

### Measured margin next to the derivation in an ADR

Record measurements (maximum attempts 7, 7, 8, 7, 8 against 26) beside the derivation of a bound.

**When to use:** Any mechanism with a measured safety margin.
**Source:** 03-20-SUMMARY.md

### Two enforcers sharing constants; a temporary raise proves the gate bites

When a tool cannot express a rule, enforce it with a build-logic task over the tool's report reading the same constants;
raise a bound to 99 % once to see both fail, then revert. An inert skeleton in the RED commit makes TestKit fail on
behaviour.

**When to use:** Quality gates the tool cannot express directly.
**Source:** 03-21-SUMMARY.md

### Generator and drift pair

A pure `generatedPages()` feeds the writer task and the drift test; pages begin with "Generated by ./gradlew
generateCatalogues; do not edit by hand." When requirement text or tagged tests change, regenerate and check
`git diff --exit-code -- docs/catalogues/`. One reader (`RuleCatalogue.testFunctions`) serves the catalogue, the tag
rule and the prose-name rule.

**When to use:** Any generated, committed documentation.
**Source:** 03-22-SUMMARY.md, 03-24-SUMMARY.md, 03-27-PLAN.md,
03-28-PLAN.md

### Phase-end gate confirmation with a probe copy

Run Qodana on the committed HEAD, then on a `git archive HEAD` copy with one unannotated control member; exactly the
control (plus its duplicate) must be reported.

**When to use:** Proving a zero-findings gate is not blind.
**Source:** 03-25-PLAN.md, 03-25-SUMMARY.md

### Governed-path pairing

A new convention or tier package gets a `governed-paths.txt` entry and a matching ask rule.

**When to use:** Any new enforcement code.
**Source:** 03-21-PLAN.md

### `ServiceLoader`-selected extension point with an adapter

A kernel interface with a companion `instance` chosen once by `ServiceLoader` over its own class loader (none: default,
one: replace, several: fail), and a stateless adapter implementing the framework factory registered in
`META-INF/services` with an SPDX comment line.

**When to use:** An extension point used by companion functions and static framework factories, keeping the kernel
framework-free.
**Source:** 03-27-PLAN.md, 03-27-SUMMARY.md, 03-28-PLAN.md, 03-28-SUMMARY.md

### Counter-step test for unguessability

Read the 74 random bits of a UUIDv7 as one number and compare same-millisecond neighbours: time-ordered ones differ by
one, unguessable ones never do; concurrency tests start tasks behind a latch.

**When to use:** Testing generator guarantees.
**Source:** 03-27-PLAN.md, 03-27-SUMMARY.md

### Three-level proof of an infrastructure wiring

Prove it on the real store, inside the running Spring context and in a unit specification; infrastructure tests carry no
requirement tag, the unit specification carries the requirement.

**When to use:** Process-wide wiring such as the identifier factory.
**Source:** 03-28-PLAN.md, 03-28-SUMMARY.md

### Tracer task then repeat

Task 1 proves the format end to end on one artifact and runs every gate once; later tasks repeat the shape. A cap-halted
task resumes with a fresh cap after a revision, keeping the earlier record.

**When to use:** Gap-closure and multi-artifact plans.
**Source:** 03-01-PLAN.md, 03-26-PLAN.md, 03-27-PLAN.md,
03-28-PLAN.md, 03-29-PLAN.md, 03-30-PLAN.md, 03-32-PLAN.md, 03-32-SUMMARY.md

### Scenario-led `Coming from aggregates` subsection, including the inverted case

One concrete courses-domain moment, how an aggregate design models it, what visibly goes wrong, what DCB does, with
every DCB term avoided or explained in place and sentences a reader takes in at one pass; when DCB adds a cost, show
what aggregates give for free and what DCB adds. Omit it when aggregates would decide the same way.

**When to use:** Any ADR whose decision departs from aggregate practice.
**Source:** 03-26-PLAN.md, 03-30-PLAN.md,
03-31-PLAN.md, 03-32-SUMMARY.md

### Region-scoped acceptance gates and a no-decision-change diff

Acceptance criteria use awk over a section region; `shape-check.sh <ADR> [<base>]` checks placement, room, stand-alone
reading and, against a base in either shape, that front matter, title, the rest of the Context and everything from
Decision Drivers on are unchanged apart from appended lines.

**When to use:** Documentation edits that must not change a decision.
**Source:** 03-26-PLAN.md, 03-30-PLAN.md,
03-REVIEW-FIX.md

### Points block per ADR as the judge's checklist

Each ADR plan keeps its points in a `<!-- points-NNNN:begin -->` block under Scenario, With aggregates, With DCB; the
writer tells it in its own words.

**When to use:** Measured writing tasks with an independent checker.
**Source:** 03-30-PLAN.md, 03-31-PLAN.md,
03-32-PLAN.md

### Scripts as plan blocks and shell tests with a stand-in tool

Plans hold scripts between marker lines, extracted with an awk `blk` function and compared byte for byte with `cmp`;
shell tests put a stand-in `claude` first on PATH or run in a scratch git repository, print one `ok`/`FAIL` line per
case and end with `<n> passed, <m> failed`.

**When to use:** Repository scripts specified in a plan.
**Source:** 03-30-PLAN.md, 03-31-PLAN.md

### Keep tool output out of the executor's context

Send long output to a temp directory and print only the directory and the last line; read the verdict file only after a
failure.

**When to use:** Long gate runs inside an agent's context budget.
**Source:** 03-30-PLAN.md, 03-32-PLAN.md

### Compact record of every round in the SUMMARY

Per round: directory, result, compact verdict; for the passing round the retelling, missed points and one-reader-only
reports; reverted texts are kept.

**When to use:** Iterative, non-deterministic gates.
**Source:** 03-30-PLAN.md, 03-32-SUMMARY.md

### TDD record in the summary

Each summary lists the RED commit with failing counts and why it failed, the GREEN commit and REFACTOR status, with the
`tdd-red-evidence` verdict where run.

**When to use:** Every TDD task.
**Source:** 03-08-SUMMARY.md, 03-12-SUMMARY.md

### Plan pattern analogs and judgment-verified prohibitions

Plans name a pattern analog file per new test class, carry judgment-verified prohibitions as must-haves and tag each
acceptance criterion with an expected value against HEAD; the verifier surfaces prohibition verdicts as human items,
never as silent passes.

**When to use:** Plans whose quality cannot be fully machine-checked.
**Source:** 03-17-PLAN.md, 03-18-PLAN.md,
03-VERIFICATION.md

### Re-verification by byte identity

The re-verification proved with `git diff --stat <previous> HEAD -- . ':!.planning' ':!docs' ':!scripts/adr'` that
backend and tooling were unchanged, so earlier fresh runs of every suite still describe HEAD, and ran only the new
tooling itself.

**When to use:** Re-verifying a phase after documentation-only gap plans.
**Source:** 03-VERIFICATION.md

### Test conventions for new Kotlin tests

Block bodies and backticked prose names; named constants for version 7 and the IETF variant; `spotlessApply` from the
root before verifying.

**When to use:** Every new Kotlin test.
**Source:** 03-27-PLAN.md, 03-28-PLAN.md

---

## Surprises

### The framework needs `@ForcedEntityCreator`, not the researched `@EntityCreator`

All three tracer tests failed with `EntityNotFoundException` on first registration.

**Impact:** Every later slice, the research and the plans switched to `@ForcedEntityCreator` (UP-0014); the non-null
marker of Pitfall 3 still holds.
**Source:** 03-01-SUMMARY.md, STATE.md

### Kotlin `trim()` and Unicode `\s` disagree on U+0085

Trim-then-collapse turned `"a\u0085"` into `"a "`, and a second pass gave `"a"`.

**Impact:** The order changed to collapse then trim before the one-way key persisted anything.
**Source:**
03-03-SUMMARY.md

### Actual token use was far below every estimate

Estimated versus actual tokens: 03-01 95000/30000, 03-02 85000/9500, 03-03 60000/7400, 03-04 55000/5500, 03-05
90000/10600, 03-06 75000/11464, 03-07 took 62 min for 11 890 tokens, 03-13 100000/13500, 03-14 85000/21000, 03-15
75000/7300, 03-16 70000/6500, 03-17 75000/8600, 03-18 85000/14000, 03-19 90000/16000, 03-20 80000/13400, 03-21
100000/19000, 03-22 75000/13300, 03-23 70000/8600, 03-24 90000/30900, 03-25 40000/900, 03-26 65000/3500, 03-27
80000/11000, 03-28 90000/14000, 03-29 65000/9000, 03-30 59000/14000, 03-31 67000/3500, 03-32 66000/9000. Plan 03-09 took
about 25 min, mostly the build.

**Impact:** Estimates ran several times too high, because plans were prescriptive and held the content; duration was
dominated by the full build.
**Source:** 03-01-SUMMARY.md, 03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-04-SUMMARY.md,
03-05-SUMMARY.md, 03-06-SUMMARY.md, 03-07-SUMMARY.md, 03-09-SUMMARY.md, 03-13-SUMMARY.md, 03-14-SUMMARY.md,
03-15-SUMMARY.md, 03-16-SUMMARY.md, 03-17-SUMMARY.md, 03-18-SUMMARY.md, 03-19-PLAN.md, 03-19-SUMMARY.md,
03-20-SUMMARY.md, 03-21-SUMMARY.md, 03-22-SUMMARY.md, 03-23-SUMMARY.md, 03-24-SUMMARY.md, 03-25-SUMMARY.md,
03-26-PLAN.md, 03-26-SUMMARY.md, 03-27-PLAN.md, 03-27-SUMMARY.md, 03-28-PLAN.md, 03-28-SUMMARY.md, 03-29-PLAN.md,
03-29-SUMMARY.md, 03-30-SUMMARY.md, 03-31-SUMMARY.md, 03-32-SUMMARY.md

### Some plans needed no deviations at all

The decision-record core (03-04) worked on the first design, and plan 03-09 needed no deviations.

**Impact:** The publisher and hook built on the record without rework; documentation plans over a ready pipeline are
cheap.
**Source:** 03-04-SUMMARY.md, 03-09-SUMMARY.md

### A test worker kept spinning after the plan finished

The looping kotest property left a Gradle worker at about 100 % CPU that the executor could not kill.

**Impact:** The orchestrator or author had to clean it up by hand.
**Source:** 03-02-SUMMARY.md

### The first open questions resolved on the first run

`@InjectEntity(idResolver = ...)` instantiated the resolver at once, and Spring's bean factory counted as present for
`registerIfNotPresent`.

**Impact:** No entity-level resolver definition and no enhancer split were needed.
**Source:** 03-08-SUMMARY.md,
03-10-SUMMARY.md

### Without the tag resolver, a duplicate registration succeeds

In the bare Spring RED run, student events were untagged, so a duplicate registration returned `Registered`; course
events worked through Axon's default resolver.

**Impact:** The component test proves the production tag resolver is wired, via the student rule.
**Source:**
03-10-SUMMARY.md

### Parallel executors share more than expected

A shared scratch log name collided with another executor's output, the commit ledger lives in the shared `.git`, and
three sibling builds against the same Docker and Gradle daemons took 22 minutes.

**Impact:** Executors need unique log names, and ledger metadata may need measuring by hand.
**Source:**
03-10-SUMMARY.md, 03-11-SUMMARY.md, 03-19-SUMMARY.md

### Silent failure mode of the key tag

Without the context fix every resend was decided again with no error; 7 of 11 `IdempotencyTest` tests failed after the
first implementation.

**Impact:** The fix had to be found from tests, since nothing failed loudly.
**Source:** 03-13-SUMMARY.md

### The plan's object-based idempotency design would not have worked on Axon Server

`fingerprintOf` over a payload object and `CommandOutcomes.success(command: Any)` needed a typed command that only the
in-memory wiring has; `SORT_CREATOR_PROPERTIES_FIRST` turned out to change nothing.

**Impact:** The signatures changed to bytes-or-tree and command class.
**Source:** 03-13-SUMMARY.md

### Task 2 of 03-13 had no RED run

Fingerprint, outcome and tag tests were written after the implementation by the plan's order.

**Impact:** Teeth were checked by mutation instead.
**Source:** 03-13-SUMMARY.md

### The existing tree held unexplained suppressions

Two `@Suppress` annotations without reasons were found only when the new rule ran.

**Impact:** Production sources outside the plan's file list were fixed.
**Source:** 03-15-SUMMARY.md

### An overload is certain at `maxRetries = 1`

Avoiding every overload would need nine further commits before thirty commands source again within 5 ms.

**Impact:** The overload assertion is not timing-based.
**Source:** 03-17-SUMMARY.md

### The observed marker is the newest token

Marker 8 for a decision that sourced right behind the journal entry of token 8, with known events at 5 and 7 and a later
subscription at 10.

**Impact:** It fixed the Phase 11 convention of comparing tokens.
**Source:** 03-18-SUMMARY.md

### Docker unreachable from the executor shell

Runs used the orchestrator's tunnelled `DOCKER_HOST` with Testcontainers overrides; the first two attempts failed to
start Ryuk, cause unknown.

**Impact:** Integration runs from executors are fragile.
**Source:** 03-21-SUMMARY.md

### The coverage gate depends on the integration suite

Excluding `:command-service:integrationTest` fails `checkCoverageTiers` (89.8 % against 90 %); the CI job's 30-minute
timeout had to be confirmed by a real run, which UAT test 123 later did.

**Impact:** Coverage verification belongs to the job that runs every suite.
**Source:** 03-21-SUMMARY.md,
03-24-SUMMARY.md, 03-UAT.md

### Generator and drift test race in one invocation

Running `generateCatalogues` with `architectureTest` failed the drift test once.

**Impact:** Run them separately.
**Source:** 03-24-SUMMARY.md

### A slice rule read literally flagged infrastructure tests

"Every test class under `command.slice`" demanded tags on `EntityIdResolversTest` and `EventNamesTest`.

**Impact:** Decision tests were redefined as the sub-packages of `command.slice`.
**Source:** 03-24-SUMMARY.md

### The phase-end Qodana run found nothing

Zero problems over 53 modules with the Axon plugin 0.10.1 covering all six Axon annotations.

**Impact:** No source fix was needed.
**Source:** 03-25-SUMMARY.md

### UUIDv4 identifiers came from an AND of omissions

`IdempotencyKey.random()` called the JDK v4 generator by plan choice, and no module registered an Axon
`IdentifierFactory`, so the persisted and indexed command identifier was v4; the only v7 generator was private to
`TypedIdCompanion`. The missing aggregate bridge was likewise an AND of three omissions.

**Impact:** Gap plans 03-26 to 03-29 and ADR-0025.
**Source:** 03-26-PLAN.md, 03-27-PLAN.md, 03-28-PLAN.md,
03-29-PLAN.md, 03-UAT.md

### Class loaders and duplicate registrations behave differently than expected

Under the Spring Boot launcher a common-pool thread carries another context class loader, and Axon's `IdentifierFactory`
only warns on a second registration; neither lookup has run under a built image's launcher.

**Impact:** `UuidGenerator` uses its own class loader and fails on two registrations; the check is carried to Phase 6.
**Source:** 03-27-PLAN.md, 03-28-PLAN.md, 03-28-SUMMARY.md, 03-29-PLAN.md

### Out-of-scope gaps flagged by the gap plans

D-26 had no ADR and the slice pages carry no aggregate bridge; Qodana runs only at the post-merge gate.

**Impact:** ADR-0026 was later written and rewritten in the scenario shape; a todo links slice pages to DOC-07.
**Source:** 03-26-SUMMARY.md, 03-27-SUMMARY.md, 03-28-SUMMARY.md, 03-30-PLAN.md, STATE.md

### ADR-0023 hit the three-round cap twice

Six failed rounds over two dispatches until the author decided AD-6, then a pass in round 1 with no reader reports.

**Impact:** A content decision, not wording, unblocked the gate.
**Source:** 03-32-SUMMARY.md, 03-32-PLAN.md

### Passing first time was normal for most rewritten ADRs

ADR-0021 and ADR-0024 passed in round 1, ADR-0022 needed one revision; one judge missed a point in a passing round of
ADR-0020; the first ADR-0024 draft had five paragraphs, merged before the check.

**Impact:** The scenario shape works once the brief is right.
**Source:** 03-30-SUMMARY.md, 03-31-SUMMARY.md,
03-32-SUMMARY.md

### No DCB term of the reader definition survived

No passing subsection uses tag, criteria, consistency marker, append condition, sourcing or consistency boundary; the
append condition is told as "write only if nothing the read covered has changed".

**Impact:** Plain words carry DCB to aggregate readers.
**Source:** 03-30-SUMMARY.md, 03-31-SUMMARY.md, 03-32-SUMMARY.md

### The only ROADMAP change was the DOC-03 row

Plan 03-31 edited just that line; the template lost the sentence cap and the per-scenario sentence.

**Impact:** The rule stays true after archiving.
**Source:** 03-31-SUMMARY.md

### Many UAT items could not be auto-passed

Several SUMMARY coverage blocks used verification kinds `command`, `component` or `integration`, outside the allowed
set, so UAT tests 4 to 16 needed a human pass despite claimed evidence.

**Impact:** The author passed them by hand; coverage blocks must use the allowed kinds.
**Source:** 03-UAT.md

### The phase took ten review rounds

Review findings ran to WR-24 and IN-41 (65 in total), across the identifier rule, `inParallel`, skills and the ADR gate
scripts.

**Impact:** The author's "fix warnings, defer info" rule ended the loop; later quick tasks closed deferred items.
**Source:** 03-REVIEW-DISPOSITION.md

### The NFKC name-length edge is still untested

The normalised course name is unbounded as a tag value (U+FDFA expands to 18 code points), and no test runs it on Axon
Server.

**Impact:** It may touch SC1 ("never as technical errors"); it needs a test or a bound under a tracked id.
**Source:**
03-VERIFICATION.md
