---
status: diagnosed
trigger: "identifiers-not-uuidv7: Every identifier generated in a service process is a UUIDv7, matching the entity ID policy (IDEM-04, ADR-0007): `IdempotencyKey.random()` and the Axon message identifiers that `GenericMessage` takes from `org.axonframework.common.IdentifierFactory`."
created: 2026-11-30T00:00:00Z
updated: 2026-11-30T00:30:00Z
---

## Current Focus

bug_class: Bohrbug (deterministic: every generation call yields v4; no timing involved)
hypothesis: CONFIRMED. Two independent generation paths produce UUIDv4, and both follow from the v7 rule (IDEM-04, ADR-0007) being scoped to entity IDs only: (1) IdempotencyKey.random() calls UUID.randomUUID() as plan 03-02 prescribed, locked by IdempotencyKeyTest and cited by AR-03-03; (2) no META-INF/services/org.axonframework.common.IdentifierFactory is registered in any module, so Axon's static IdentifierFactory falls back to DefaultIdentifierFactory (UUID.randomUUID) for every command, event, query and result message identifier, including the persisted event identifiers and the commandId used as decision tag and metadata
test: done (probe: DefaultIdentifierFactory, 1000/1000 v4; no service file in repo or any cached jar; grep of all generation sites)
expecting: n/a
next_action: return ROOT CAUSE FOUND to the orchestrator (goal: find_root_cause_only); no fix applied

reasoning_checkpoint:
  hypothesis: "Identifiers are v4 because (a) IdempotencyKey.random() uses UUID.randomUUID() by plan choice and (b) no project module registers an IdentifierFactory, so Axon's ServiceLoader-resolved singleton is DefaultIdentifierFactory, whose generateIdentifier() is UUID.randomUUID(); the v7 policy text never covered either identifier"
  confirming_evidence:
    - "IdempotencyKey.kt:31 = IdempotencyKey(UUID.randomUUID()); KDoc :27 says version 4; IdempotencyKeyTest.kt:66-69 asserts version 4"
    - "probe against axon-common-5.4.2.jar: factory=DefaultIdentifierFactory, version 4: 1000"
    - "no META-INF/services/org.axonframework.common.IdentifierFactory in the repo or any jar of ~/.gradle/caches/modules-2"
    - "GenericMessage.java:94 is the only identifier source of every new Generic*Message; TaggedEventConverter.java:81 stores it as the DCB event identifier; DecisionReferenceProvider.kt:35 persists the command identifier as commandId"
    - "ADR-0007/IDEM-04/PROJECT.md:120 say UUIDv7 for entity IDs only; D-11 and ADR-0021:50 say 'UUID' with no version; plan 03-02:109 prescribes UUIDv4"
  falsification_test: "a service file registering another factory on a runtime classpath, or IdentifierFactory.getInstance() returning a non-default class in the command service JVM, or IdempotencyKey.random() returning v7; none observed"
  fix_rationale: "(diagnose-only) generating keys with a v7 generator and registering one v7 IdentifierFactory per JVM addresses both generation paths at their source; widening the written policy addresses why the gap passed planning, review and UAT automation"
  blind_spots: "not run under bootJar/Paketo (Spring Boot LaunchedClassLoader as context class loader during the static initializer); not checked that no other library on a future service classpath registers its own factory (ServiceLoader first-wins, only a WARN); direct UUID.randomUUID() calls in Axon/connector (event-processor unit-of-work ids, gRPC instruction ids, error-response message ids, JdbcTokenStore config token id, update-checker ids) stay v4 and cannot be changed by the factory"
  candidate_causes:
    - "code: IdempotencyKey.random() uses UUID.randomUUID() (kernel main)"
    - "config: no META-INF/services/org.axonframework.common.IdentifierFactory registration in any module (Axon default v4)"
    - "spec/process: v7 rule (IDEM-04, ADR-0007) worded for entity IDs only; D-11, ADR-0021, ADR-0020 silent on version; plan 03-02 chose v4; threat register AR-03-03 depends on v4"
    - "environment: none (eliminated; behaviour is identical in every JVM)"
  and_gate: "yes: the symptom names two identifier families, each with its own independent cause (code for keys, missing config for Axon ids); fixing one leaves the other v4. Both share the upstream spec gap"

## Symptoms

expected: Every identifier generated in a service process is a UUIDv7, matching the entity ID policy (IDEM-04, ADR-0007): `IdempotencyKey.random()` (backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt:31, today `UUID.randomUUID()`) and the Axon message identifiers that `GenericMessage` takes from `org.axonframework.common.IdentifierFactory` (axon-common 5.4.2), whose `DefaultIdentifierFactory` generates UUID v4 unless a custom implementation is registered through `META-INF/services/org.axonframework.common.IdentifierFactory` (resolved once in a static initializer via ServiceLoader; more than one implementation only logs a warning).
actual: User reported: Why do we use UUID v4 when we agreed on v7? Axon has IdentifierFactory and its default implementation generates UUID v4, which means we can provide our own, more correct implementation.
errors: None reported
reproduction: Test 114 in UAT (.planning/phases/03-command-walking-skeleton/03-UAT.md)
started: Discovered during UAT

## Eliminated

- hypothesis: a custom IdentifierFactory is already registered somewhere on a runtime classpath (project module or third-party jar) but is shadowed or loaded in the wrong order
  evidence: no META-INF/services/org.axonframework.common.IdentifierFactory in the repository or in any non-sources jar of ~/.gradle/caches/modules-2; the probe resolves DefaultIdentifierFactory
  timestamp: 2026-11-30T00:17:00Z

- hypothesis: IdempotencyKey.random() generates identifiers in a running service process (production path)
  evidence: no caller in any src/main source set; every caller is in test, testFixtures, componentTest or integrationTest (D-12: the client generates the key, the service only parses it)
  timestamp: 2026-11-30T00:07:00Z

## Evidence

- timestamp: 2026-11-30T00:05:00Z
  checked: .planning/debug/knowledge-base.md (Phase 0)
  found: two entries (decision-capture-conflict-null, detekt-build-logic-errors); no keyword overlap with UUID / IdentifierFactory / identifier version
  implication: no known-pattern candidate; investigate from scratch

- timestamp: 2026-11-30T00:06:00Z
  checked: backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt and TypedId.kt
  found: IdempotencyKey.random() (line 31) = IdempotencyKey(UUID.randomUUID()), KDoc line 27 says "random UUID (version 4)"; TypedIdCompanion.random() (TypedId.kt:48) = uuidV7.generate() over one shared Generators.timeBasedEpochGenerator() (TypedId.kt:80). parse() (line 43-47) accepts any UUID version, only canonical lower-case text is enforced
  implication: the kernel has two generators side by side; entity IDs are v7, idempotency keys are v4. The v7 generator is private to TypedIdCompanion, so no shared generator exists that IdempotencyKey or an IdentifierFactory could reuse

- timestamp: 2026-11-30T00:07:00Z
  checked: every caller of IdempotencyKey.random() in the repository (grep)
  found: callers only in src/test, src/testFixtures (CommandServiceFixture.keyed:53, CommandServiceTestApplication.send:78), src/componentTest and src/integrationTest; no caller in any src/main source set
  implication: at runtime in a service process today, no idempotency key is generated (D-12: the client generates the key and the service parses it); the v4 keys appear in test JVMs and are persisted only in test stores. The function is still public API of the kernel, so the first production caller (the BFF in a later phase, or the UI if it reuses the rule) would inherit v4

- timestamp: 2026-11-30T00:08:00Z
  checked: axon-common-5.4.2-sources.jar org/axonframework/common/IdentifierFactory.java and DefaultIdentifierFactory.java
  found: IdentifierFactory.INSTANCE is resolved once in a static initializer: ServiceLoader over the thread context class loader first, then over the IdentifierFactory class loader; first implementation wins, a second one only logs a WARN; fallback DefaultIdentifierFactory.generateIdentifier() = UUID.randomUUID().toString(). Implementation must be public, no-arg, extend the abstract class IdentifierFactory. DefaultAxonApplication.verifyIdentifierFactory() (DefaultAxonApplication.java:173-178) touches getInstance() at configuration start and wraps a failure in IllegalArgumentException
  implication: no project file registers META-INF/services/org.axonframework.common.IdentifierFactory, so every IdentifierFactory-generated identifier is v4; the hook is classpath-global per JVM and is decided when the class is first initialised

- timestamp: 2026-11-30T00:09:00Z
  checked: grep IdentifierFactory over the extracted 5.4.2 sources of axon-messaging, -eventsourcing, -modelling, -conversion, -update, axon-server-connector, axoniq-distributed-messaging, axoniq-spring-boot-autoconfigure, axonserver-connector-java 2026.1.1, axon-kotlin, axon-spring, axon-spring-boot-autoconfigure
  found: three callers: GenericMessage.java:94 (every message built without an explicit identifier), axon-server-connector QueryConverter.java:258 (query response message id), LoggingSpanFactory.java:142 (span id, only if that span factory is used)
  implication: a registered factory changes command, event, query and result message identifiers built through the identifier-less GenericMessage constructors

- timestamp: 2026-11-30T00:10:00Z
  checked: grep UUID.randomUUID over the same extracted Axon / Axoniq sources
  found: direct v4 calls that bypass IdentifierFactory: UnitOfWorkFactory.java:39,71 (unit of work identifier), JdbcTokenStore.java:201 / JpaTokenStore.java:468 / InMemoryTokenStore.java:56 (token store identifier), axon-server-connector CommandConverter.java:194 (default result message id when the result has none), :280 (message id of a converted message), axonserver-connector-java ControlChannelImpl:158, CommandChannelImpl:280,310,333, QueryChannelImpl:249,312,362,383,406,419,621 (gRPC instruction / subscription / message ids), axon-update UpdateChecker:170 and MachineId:64,75 (installation and machine ids)
  implication: a META-INF/services IdentifierFactory cannot make every identifier in the process v7; these sites are hard-coded v4 in third-party code

- timestamp: 2026-11-30T00:11:00Z
  checked: project main sources for message construction and identifier use (grep Generic*Message(, identifier(), UnitOfWorkFactory)
  found: DecisionRecordPublisher.kt:143 builds GenericEventMessage(type, payload) (id from IdentifierFactory); IdempotencyInterceptor.kt:123 builds GenericCommandResultMessage(type, outcome) (id from IdentifierFactory); DecisionReferenceProvider.kt:35 and DecisionCaptureEngine.kt:330 read command message identifier() as commandId
  implication: the command message identifier is persisted (decision=<commandId> tag, commandId metadata on every appended event, per UAT tests 47/80); its version is decided by the IdentifierFactory of the JVM that built the command message (the sender), not by the command service

- timestamp: 2026-11-30T00:14:00Z
  checked: Axon message construction paths in axon-messaging 5.4.2 (grep new Generic*Message()
  found: GenericCommandMessage(type,payload,metadata) (:68,:88), GenericEventMessage(type,payload,metadata) (:70), GenericQueryMessage (:53), GenericQueryResponseMessage (:84,:104), GenericResultMessage (:59), GenericSubscriptionQueryUpdateMessage (:54,:89) and MessageStreamResolverUtils all delegate to GenericMessage(type, payload, ...) -> IdentifierFactory. DefaultCommandGateway.java:103-106 builds the command message; EventPublishingUtils.asEventMessage (:55,:83), used by ProcessingContextEventAppender (:70,:82) and DefaultEventGateway (:63), builds every event an entity handler appends. axon-server-connector TaggedEventConverter.java:81 sends eventMessage.identifier() as the DCB event identifier; CommandConverter.java:95 sends command.identifier()
  implication: every command id, domain event id (persisted in Axon Server), DecisionRecorded event id and command result id is produced by IdentifierFactory; one registered factory covers all of them

- timestamp: 2026-11-30T00:16:00Z
  checked: search of the repository and of every non-sources jar in ~/.gradle/caches/modules-2 for META-INF/services/org.axonframework.common.IdentifierFactory
  found: none anywhere
  implication: falsification test for "a v7 factory is already registered somewhere" negative; DefaultIdentifierFactory is in force in every JVM of the project

- timestamp: 2026-11-30T00:17:00Z
  checked: probe /tmp/claude-idf/probe/Probe.java run against axon-common-5.4.2.jar + slf4j-api (java single-file launch through mise)
  found: "factory=org.axonframework.common.DefaultIdentifierFactory", "version 4: 1000" (1000 of 1000 identifiers are v4)
  implication: direct observation confirms Axon message identifiers are UUIDv4 today

- timestamp: 2026-11-30T00:19:00Z
  checked: policy texts: docs/adr/0007-kotlin-ids-tags-and-serialization.md (lines 11-12, 51-54), .planning/REQUIREMENTS.md:84 (IDEM-04), docs/catalogues/business-rules.md:53, .planning/PROJECT.md:120, 03-CONTEXT.md D-11 (line 102), docs/adr/0021-idempotency-keys-inside-the-decision.md:50, docs/adr/0020-decision-records-as-diagnostic-events.md:66,76
  found: ADR-0007, IDEM-04 and PROJECT.md state UUIDv7 only for entity IDs (TypeID). D-11 and ADR-0021:50 say "a value class over a UUID" with no version. ADR-0020 uses commandId (the message identifier) as tag value and metadata with no version. No document states a version for Axon message identifiers; no ADR mentions IdentifierFactory
  implication: the v7 policy was never extended beyond entity IDs; the gap is a policy-scope gap, not a regression

- timestamp: 2026-11-30T00:20:00Z
  checked: origin of v4 for the key: .planning/phases/03-command-walking-skeleton/03-02-PLAN.md:109, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt:65-72, 03-SECURITY.md:57 (T-03-16) and :96 (AR-03-03)
  found: plan 03-02 prescribed "random() (UUIDv4 through UUID.randomUUID())"; IdempotencyKeyTest "a random key is a version 4 UUID and no two random keys are equal" pins version 4 (UUID_VERSION_4 = 4); accepted risk AR-03-03 for T-03-16 (key guessing across callers, global scope) cites "random UUID v4" as its basis
  implication: v4 was a deliberate plan choice, locked by a test and by the threat register; the fix must update the test, the KDoc and AR-03-03 / T-03-16 rationale, not just the generator call

- timestamp: 2026-11-30T00:22:00Z
  checked: tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt:46-53 and ContractsArchitectureTest (`contracts production sources import only the Axon annotation packages`, `contracts build scripts declare Axon and Jackson only as compileOnly or test dependencies`)
  found: contracts production code may import only five Axon annotation packages; org.axonframework.common is not among them, and the kernel build script may not depend on Axon at runtime
  implication: an IdentifierFactory subclass cannot live in contracts-kernel; it needs a module with axon-common at runtime: today only :command-service; later also query, automation and BFF services. The kernel can still own the shared UUIDv7 generator (pure JUG, already an implementation dependency of the kernel)

- timestamp: 2026-11-30T00:24:00Z
  checked: JUG 5.2.0 sources com/fasterxml/uuid/impl/TimeBasedEpochGenerator.java construct() and TimeBasedEpochRandomGenerator; gradle/libs.versions.toml:23 (java-uuid-generator 5.2.0)
  found: TimeBasedEpochGenerator (the one TypedIdCompanion uses) draws 74 random bits once per millisecond and then increments them by one for each further UUID in the same millisecond (monotonic, synchronized, throws on overflow); TimeBasedEpochRandomGenerator (Generators.timeBasedEpochRandomGenerator()) draws fresh random bits on every call
  implication: for message ids the monotonic generator is fine; for IdempotencyKey (global scope, AR-03-03 relies on unguessability) a monotonic v7 makes a key generated in the same millisecond predictable from a seen key, so the key generator choice is part of the fix design

- timestamp: 2026-11-30T00:26:00Z
  checked: unit-of-work, token-store, connector and update-checker identifier sites that bypass IdentifierFactory
  found: SimpleCommandBus.java:110 creates the command unit of work with command.identifier() (so it follows the factory); SimpleQueryBus.java:123, SubscribingEventProcessor.java:190 and the pooled streaming processor tasks use UnitOfWorkFactory.create() = UUID.randomUUID() (transient, not persisted; relevant from Phase 4); JdbcTokenStore.java:199-201 persists a v4 config-token id once per token store (Phase 4 query service); QueryChannelImpl.java:383 only fills an empty message id (Axon always sets one through QueryConverter.java:132); axon-update (a dependency of axon-messaging) is switched off by AXONIQ_UPDATE_CHECKER_DISABLED in build-logic/src/main/kotlin/courses.test-suites.gradle.kts:62 and compose/infra.yaml:16
  implication: after a fix, the remaining v4 ids are third-party protocol or bookkeeping ids outside the factory's reach; the UAT truth "every identifier generated in a service process" needs a precise scope (application-generated ids and Axon message ids) and a documented exception list

- timestamp: 2026-11-30T00:27:00Z
  checked: Axon identifier-generation guide 5.x (docs.axoniq.io/identifier-generation-guide/5.0, 5.2, 5.3) via web search
  found: Axon documents the META-INF/services registration as the way to replace the default factory; the implementation must be public, no-arg, extend IdentifierFactory and be thread-safe; Axon ships no UUIDv7 factory
  implication: a custom factory uses a documented public extension point, not an @Internal SPI, so no upstream record (ADR-0013) is required for it

## Resolution

root_cause: |
  Two independent causes (AND-gate), both rooted in a policy scope gap.
  1. Code (idempotency keys): IdempotencyKey.random() in backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt:31 calls UUID.randomUUID() (UUIDv4), as plan 03-02 (03-02-PLAN.md:109) prescribed; IdempotencyKeyTest.kt:65-72 pins version 4 and 03-SECURITY.md AR-03-03 (T-03-16) cites "random UUID v4" as its basis. Today it has no production caller (only tests and fixtures, D-12), so the v4 keys exist in test JVMs; the first production caller (BFF fallback in Phase 5, D-12) would inherit v4.
  2. Missing configuration (Axon message ids): no module registers META-INF/services/org.axonframework.common.IdentifierFactory, so IdentifierFactory's static initializer (axon-common 5.4.2) falls back to DefaultIdentifierFactory, whose generateIdentifier() is UUID.randomUUID(). Every message built without an explicit id goes through GenericMessage.java:94: command messages (DefaultCommandGateway), domain events appended by entities (EventPublishingUtils.asEventMessage), DecisionRecorded events (DecisionRecordPublisher.kt:143), command results (IdempotencyInterceptor.kt:123) and query/response messages. Persisted consequences: the DCB event identifier in Axon Server (TaggedEventConverter.java:81) and the command identifier stored as the decision=<commandId> tag and the commandId metadata (DecisionReferenceProvider.kt:35, DecisionCaptureEngine.kt:330). The command id is generated in the JVM that sends the command, so the BFF (Phase 5) needs the same registration.
  Shared upstream cause: IDEM-04, ADR-0007 and PROJECT.md:120 state UUIDv7 only for entity IDs (TypeID); D-11, ADR-0021:50 and ADR-0020 say "UUID" without a version and no document mentions IdentifierFactory, so planning, review and UAT automation had no rule to check against.
fix:
verification:
files_changed: []
