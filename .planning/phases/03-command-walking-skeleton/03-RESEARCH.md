# Phase 3: Command Walking Skeleton - Research

**Researched:** 2026-11-26
**Domain:** Axon Framework 5.4.2 DCB decisions on Axon Server, decision-record publication, central idempotency, conflict retry, Kover/Konsist/Qodana quality gates, Event Modeling pipeline
**Confidence:** HIGH for Axon mechanics (read from 5.4.2 sources and probed against the pinned Axon Server image); MEDIUM for Kover DSL, Qodana plugin mount and cross-architecture SVG determinism (flagged below)

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

Numbering restarts at D-01 for Phase 3. "Phase 2 D-nn" refers to `02-CONTEXT.md`.

#### Decision records (DEMO-01, SC4)

- **D-01:** A decision record is **diagnostics, best-effort**, not a business fact. Losing a record on a crash between
  the domain append and the record publication is acceptable. The domain journal stays free of records wherever the
  chosen mechanism allows.
- **D-02 (primary):** The `DecisionRecorder` implementation publishes a technical event `DecisionRecorded` into the
  DCB context `default`, after the attempt's outcome is known, outside the command's unit of work:
  - it carries **only its own tag** (`decision=<commandId>`), never a domain tag (`course`, `student`, `course-name`,
    idempotency), so no domain decision's criteria can ever select it;
  - its type lives in a namespace distinct from `courses` (for example `courses-diagnostics`), so the explorer and any
    projection can filter it by type;
  - it stores only the **record core**: command type and id, attempt, sourcing criteria, the position the decision's
    knowledge ends at, append criteria and consistency marker, outcome (committed with marker after commit, nothing
    appended with rejection code, conflict, failure) and the tags of appended events. `sourcedEvents` and the
    conflicting event are **not** stored, because both are reconstructible from criteria and positions in the
    append-only journal;
  - records of every attempt are published, including conflicts and rejections.

  — **Reversibility:** one-way — the event type, namespace and tag key are persisted with the first record and read by
  the Phase 4 projection and the Phase 11 explorer.
- **D-03 (fallback):** If research rules out D-02, the recorder dispatches a `RecordDecision` command through the
  `CommandGateway` to the query service, which stores the record in its database. Weakness to document: the read side
  handles a command and records are lost while the query service is unavailable.
- **D-04:** Every domain event carries a **reference** to its decision record in metadata (`commandId`, `attempt`). This
  satisfies SC4 ("every appended event carries ... its decision record") without putting the record itself on the event.
- **D-05 (rejected, with evidence):** A separate Axon Server context `decisions`. Live probe on 2026-11-26 against the
  pinned `axonserver:2026.1.8-nonroot` image licensed with an AxonIQ Platform **Individual** token:
  `/v1/public/me` reports `maxContexts: 1`, `maxReplicationGroups: 1`; `POST /v1/context` returns
  `403 [AXONIQ-1700] Maximum number of contexts reached`. Without a token the limit is also 1 (spike 004). Making the
  token mandatory would overturn Phase 2 D-25/D-47, ADR-0005, CI and Testcontainers (each tokened container also takes a
  node slot in the Platform workspace). Also rejected: a database in the command service (blurs its role), metadata and
  logs only (loses rejections and conflicts), OpenTelemetry traces in Tempo (pulls Phase 12 forward, trace store is not a
  system of record), a stream broker (new infrastructure for diagnostics).
- **D-06:** Research must verify for D-02:
  1. isolation: `DecisionRecorded` without domain tags is never selected by domain criteria (`havingTags` without type
     filter included); decide whether decisions additionally restrict by type (`andBeingOneOfTypes`), and how a Konsist
     or reflection rule guarantees the tag isolation;
  2. publication from the capture path without capturing the record's own append (no recursion) and without blocking a
     command thread;
  3. the Phase 4 projection path (plain streaming processor; Phase 3 tests read records from the journal);
  4. tags of appended events carried in the record (the store does not return tags on sourcing, which DEMO-02 needs);
  5. reconstructibility: Axon Server can source by criteria up to a given position, and what "position of knowledge" a
     decision that appended nothing has (today the marker is captured only on append);
  6. explorer filtering of the technical namespace.

#### Idempotency (IDEM-01, IDEM-02, SC3)

- **D-07:** The idempotency key is the **only** idempotency mechanism, **mandatory** on every state-changing command and
  valid **forever**. Business invariants (`already-subscribed`, `course-already-exists`) stay business rules, not a
  deduplication mechanism. A repeated request with its original key returns the original success even after later
  changes (subscribe → unsubscribe → resend the first subscribe returns `Subscribed` and appends nothing). Automation
  commands (Phase 10) derive a deterministic key from the triggering event. — **Reversibility:** costly — every command
  contract and the BFF contract depend on it.
- **D-08:** **Rejections are not replayed.** The key protects against a repeated state change only. A rejected command
  changed nothing, so a resend with the same key is decided afresh (it may succeed if a seat was freed). Rejected
  alternative: recording rejection events tagged with the key (journal growth, roughly doubled conflicts in the
  last-seat race, rejection events in the domain contract).
  **SC3 wording to update in ROADMAP.md:** "Re-sending a state-changing command with the same idempotency key returns
  the original outcome and appends no new events; a rejected command changed nothing and is decided afresh."
- **D-09:** Same key, different command: the metadata of key-tagged events stores a **command fingerprint** (command type
  plus a hash of the canonical payload). A resend whose fingerprint differs returns the typed rejection
  `idempotency-key-reused` (BFF maps it to 422 in Phase 5).
- **D-10 (primary):** The key travels in **command metadata**, handled by a **central mechanism** like decision capture;
  slices contain no idempotency code:
  - an interceptor in the **same unit of work** sources events by the key tag; when found, it short-circuits with the
    original outcome restored from metadata and the handler is not invoked;
  - otherwise the handler runs, and a central component tags every appended event `idempotency=<key>` and adds the
    fingerprint to its metadata.

  The check stays inside the DCB boundary: research must confirm that AF5 merges the criteria of every source call in
  one unit of work into the append condition, so two concurrent requests with the same key conflict and the retry sees
  the first one's event. **Fallback (K1):** the key as a field of every command and every event with `@EventTag`.
  — **Reversibility:** one-way — the tag key and value format are persisted with the first event.
- **D-11:** `IdempotencyKey` is a value class over `UUID`; the tag value is the canonical UUID string; a new registry
  entry in `Tags`. Research verifies Axon Server tag value length and charset. Scope is global in v1; a future user
  scope adds a second tag instead of changing the value.
- **D-12:** Phase 3 tests generate keys. The BFF behaviour without an `Idempotency-Key` header is decided in Phase 5.

#### Domain rules (COURSE-01/02, STUD-01/02, SUBS-01..07)

- **D-13:** Course name normalisation: Unicode NFKC, trim, collapse inner whitespace to one space,
  `lowercase(Locale.ROOT)`. One function in the kernel, used by the decision and by tagging, pinned by property tests.
  The normalised string is the value of a new tag `course-name` (readable in the explorer). Fallback if research finds
  tag limits a problem: a hash of the normalised string. Rejected: ICU4J full case folding (heavy dependency for rare
  cases). — **Reversibility:** one-way — normalised values are persisted as tags; changing the function silently breaks
  uniqueness for existing courses.
- **D-14:** Input validation is not a business rejection. Contracts use **valid-by-construction value types** for command
  input (`CourseName`, `Capacity`, student name); an invalid value cannot be constructed. The BFF maps construction
  failures to 400 (Phase 5). Decisions check business rules only, and rejection codes are business codes only. Record in
  an ADR.
- **D-15:** Bounds: course name 1–100 characters after trimming, no control characters, display form kept; capacity
  1..1000; student has a display name only (1–100), no email and no uniqueness; the limit of **3 courses per student is
  a domain code constant**, not configuration.
- **D-16:** Fixed, documented and tested check precedence. Subscribe: existence (`student-not-found`,
  `course-not-found`) → `already-subscribed` → `student-course-limit-reached` → `course-full`. Create course:
  `course-already-exists` (same ID) → `course-name-taken`.
- **D-17:** Rejection codes are constants declared next to each command in the contracts (for example a
  `SubscribeRejection` set next to `SubscribeResult`). A test checks global uniqueness and the kebab-case format and
  generates a catalogue page (code → rule → tests). Initial set: `student-not-found`, `course-not-found`,
  `student-already-registered`, `course-already-exists`, `course-name-taken`, `already-subscribed`,
  `student-course-limit-reached`, `course-full`, `not-subscribed`, `idempotency-key-reused`. — **Reversibility:**
  one-way — codes are a public contract of the API.
- **D-18:** Unsubscribe has one rule (`not-subscribed`) and frees a seat.

#### Event catalogue

- **D-19:** Event names: subject plus past-tense verb, one rule for all phases (`CourseCreated`, `StudentRegistered`,
  `StudentSubscribed`, `StudentUnsubscribed`; later `CourseRenamed`, `CourseCapacityChanged`, `StudentTransferred`,
  `StudentWaitlisted`).
- **D-20:** Events carry **permissive types only**: IDs, `String`, `Int`. A fact must stay readable after validation
  rules change. Commands carry the valid-by-construction types (D-14). A Konsist rule forbids validating types other
  than IDs in the events package.
- **D-21:** `CourseCreated` carries `name` (display) and `normalizedName` (the uniqueness key that carries the
  `course-name` tag), so the fact records the key its uniqueness was checked with. `CourseRenamed` (Phase 8) follows
  the same pattern for old and new names.
- **D-22:** Events carry minimal facts (IDs and the changed values). Projections take names from course events.
  Denormalisation is allowed only for a value a decision needs to check a rule (the Phase 8 schedule slot is decided
  there).
- **D-23:** Versioning policy (ADR): adding an optional field with a default is compatible and keeps the version; any
  other change is a new version plus an upcaster. Every event class and version has a **golden JSON** file in tests that
  must always deserialize; a Konsist rule requires a golden file per event class.
- **D-24:** The actor (Phase 7 role switcher) never goes into event payloads; when needed it travels in command metadata
  to event metadata. Nothing to build in Phase 3.
- **D-25:** Phase 3 events, all version `1`:

  | Event | Fields | Tags |
  |---|---|---|
  | `CourseCreated` | `courseId`, `name`, `normalizedName`, `capacity` | `course`, `course-name` |
  | `StudentRegistered` | `studentId`, `name` | `student` |
  | `StudentSubscribed` | `courseId`, `studentId` | `course`, `student` |
  | `StudentUnsubscribed` | `courseId`, `studentId` | `course`, `student` |

  Plus the idempotency tag on every event, set by the central mechanism (D-10). The Phase 2 `CourseCreated` and
  `StudentSubscribed` classes change accordingly; nothing has been persisted outside test containers yet.
  — **Reversibility:** one-way — type names, fields and versions are persisted with the first event (Phase 2 D-03).

#### Slice style

- **D-26:** Idiomatic AF5: one narrow decision model per slice, `@EventSourced` with `@EventCriteriaBuilder` (the
  boundary in one place) and `@EventSourcingHandler`; the `@CommandHandler` receives it through `@InjectEntity` and
  appends through `EventAppender`, checking rules in D-16 order. Package per slice; slices never import each other
  (Konsist); a model shared by several commands is rejected because it recreates the aggregate. Rejected: a functional
  decide/evolve core with our own adapter (hides AF5, own mini-framework, boundary falls out of the main test) and a
  hybrid.
- **D-27:** Qodana `UnusedSymbol` without suppressions. **Primary:** the AxonIQ "Axon Framework" IntelliJ plugin (states
  support for AF 4.x and 5.x) in the IDE and in Qodana, so the gate sees what the IDE sees. Verified by the author on
  2026-11-26 on `.planning/spikes/001-decision-record-capture/src/main/kotlin/spike/Domain.kt`: AF5 handlers are not
  flagged, a control unannotated function is. **Research condition:** Qodana JVM Community loads the plugin at a
  **pinned** version (for example a pinned `.jar` in `.qodana`, downloaded by version with a checksum and tracked by
  Renovate), never "latest from Marketplace on every run"; the plugin configuration becomes a governed path.
  **Fallback:** a committed project inspection profile equal to `Default` plus Axon annotations as entry points, with a
  check that it differs from `Default` only there. In both cases: run Qodana on the first slice and act on real
  findings; no suppressions, no baseline, `failThreshold: 0`; an ADR amends the Qodana key decision.
- **D-28:** The command service becomes a Spring Boot application with the Axon starter; no REST; HTTP only for actuator
  health and readiness.

#### Tests and coverage

- **D-29:** Decision tests run on `AxonTestFixture` given-when-then per slice and cover criteria, folding, rules and
  appended events together. Property tests, where useful, run through the fixture. The fixture is sequential, so the
  absence of conflicts between narrow boundaries is proven in `integrationTest` on Axon Server. Research: asserting the
  tags of appended events in the fixture (or a small helper), and the exact `axon-kotlin-test` API.
- **D-30:** `componentTest` of the command service: Spring context without Axon Server or PostgreSQL, proving the wiring
  (tag resolver, capture decorator, conflict retry and idempotency interceptor registered; the `CommandGateway` path
  returns typed results; `DecisionRecorded` is published).
- **D-31:** Business-rule tags (TEST-15) use **requirement IDs** from `.planning/REQUIREMENTS.md` (for example
  `SUBS-05`). Tagged: decision given-when-then tests and integration race and idempotency tests, at method or `@Nested`
  level; infrastructure tests are not tagged. Checks: a Konsist rule requires at least one ID tag on decision tests; the
  catalogue generator fails on an unknown ID; a completeness check requires at least one tagged test for every domain
  requirement with status Complete. The catalogue is a generated, committed docs page (requirement, text, tests by prose
  name, level, file link) with a drift check in `check`. An oversized requirement (for example STUD-02) is split in
  REQUIREMENTS.md instead of starting a parallel catalogue. **Fallback:** an own domain rule catalogue in docs mapped to
  requirements, if requirement IDs ever cause problems.
- **D-32:** Kover (TEST-08), one aggregated verification in `check` (Phase 2 D-19):
  - high tier: command-service slice packages plus the correctness mechanisms (decision capture, conflict retry,
    idempotency interceptor and fingerprint, name normalisation, valid-by-construction contract types): line 95%,
    branch 90%;
  - whole backend: line 80%, branch 70%;
  - exclusions only by package or class, each with a reason, in one place (Spring Boot `main`, `@Configuration` and Axon
    wiring, test fixtures and support, generated code later); no exclusion annotations;
  - CI job summary table plus the HTML report as an artifact; no external SaaS (TEST-17 gate);
  - retry branches are covered deterministically (`ArrivalBarrier`), never by chance;
  - research checks Kotlin-generated branch artifacts; the numbers may be raised after the first run.

#### Conflict retry (SUBS-07, SC2, STATE.md WR-01)

- **D-33:** The retry bound is configurable through properties with defaults; back-off is capped full jitter; a 40-way
  concurrent subscription test on real Axon Server ends with exactly `capacity` subscriptions and zero infrastructure
  errors. Numbers (base, cap, max attempts) are the planner's.
- **D-34:** Retry exhaustion is a **typed overload error of our own** (not the raw `AppendEventsTransactionRejectedException`),
  not a business rejection: SC1 reads "business rejections are typed results only", overload is a separate typed
  category, and the BFF maps it to 503 with `Retry-After` in Phase 5. The default bound is chosen so the 40-way race
  never reaches it; a test with a tiny bound proves the overload error. Record in an ADR together with the UP-0003
  context (handling-side retry).

#### Event Modeling and diagrams (DOC-05)

- **D-35:** One page per slice from `docs/templates/event-model-slice.md` under `docs/event-model/`, plus one overview
  board of all Phase 3 slices on one timeline. A build check requires a page for every command handler. The
  Given/When/Then examples describe the same cases as the tests; no test generation from pages.
- **D-36:** Diagrams render to SVG. Mermaid `eventmodeling` needs Mermaid 11.15 or newer; GitHub and IntelliJ IDEA bundle
  older Mermaid, and GitHub also overlays a toolbar on Mermaid blocks. Therefore:
  - Mermaid sources live in `.mmd` files next to the page;
  - a cacheable Gradle task renders them with the official `mermaid-cli` Docker image, pinned by tag and digest in the
    version catalog and tracked by Renovate;
  - committed SVGs in light and dark variants are embedded through `<picture>` with `prefers-color-scheme`, with a
    "source" link to the `.mmd`;
  - a drift check in `check` and CI fails when committed SVGs differ from their sources;
  - the pipeline applies to every documentation diagram (Event Modeling, C4, sequence, state), not only slices.

  ADR with a revisit condition (GitHub renders Mermaid 11.15+ without an overlapping toolbar). Fix
  `docs/templates/event-model-slice.md`, and record that the Phase 2 template (Phase 2 D-37) was never checked for
  rendering.

### Claude's Discretion

- Exact package and class names of slices, the decision-record publisher, the idempotency interceptor and the overload
  error type; the diagnostics namespace spelling.
- Retry numbers (base delay, cap, max attempts) within D-33/D-34.
- The actuator web server choice for the command service (lightest option consistent with the BFF).
- Fingerprint hash algorithm and canonical payload form for D-09.
- Layout of the generated rule catalogue and rejection-code catalogue pages.
- Which ADRs to merge or split among D-02, D-08/D-10, D-14, D-23, D-27, D-34 and D-36.

### Deferred Ideas (OUT OF SCOPE)

- **ROADMAP.md, Phase 3 SC3 wording** — update per D-08 when planning starts (author-approved).
- **Phase 5 discuss** — BFF behaviour without an `Idempotency-Key` header (400 or a server-generated key); mapping of
  `idempotency-key-reused` (422) and the overload error (503 with `Retry-After`).
- **Platform workspace housekeeping** — the 2026-11-26 probe and spike 004 left offline Axon Server nodes registered in
  the author's AxonIQ Platform workspace; deregister them in the console.
- **Phase 7** — actor in command and event metadata for the role switcher (D-24).
- **Phase 8** — `CourseRenamed` with old and new name and normalised-name fields and tags (D-21); schedule slot
  denormalisation decided there (D-22).
- **Phase 11** — explorer filtering of the diagnostics namespace and boundary reconstruction from the record core.
</user_constraints>

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| COURSE-01 | Admin can create a course with a name and capacity | `CreateCourse` slice with `@InjectEntity` over a `@ForcedEntityCreator` model so the append carries a condition (Pattern 2, Pitfall 3, UP-0014) |
| COURSE-02 | Creation rejected if another course has the same normalised name | `course-name` tag with the normalised value; probe shows exact, case-sensitive value matching and no length or charset limit (Tag Limits) |
| COURSE-07 | Commands referencing a non-existent course are rejected with a clear reason (split from STUD-02 per D-31 during planning) | Subscribe decision model folds `courseExists`; `course-not-found` second in D-16 order; unsubscribe yields `not-subscribed` (Pattern 3) |
| STUD-01 | Admin can register a student | `RegisterStudent` slice, criteria `student=<id>` restricted to `StudentRegistered` |
| STUD-02 | Commands referencing a non-existent student are rejected with a clear reason | Subscribe decision model folds `studentExists`; `student-not-found` first in D-16 order; unsubscribe yields `not-subscribed` (Pattern 3) |
| SUBS-01 | Student can subscribe to a course with a free seat | Subscribe slice, composite boundary (course axis OR student axis) |
| SUBS-02 | Rejected if already subscribed | `alreadySubscribed` flag folded from events carrying both tags |
| SUBS-03 | Rejected at 3 courses | Domain constant `MAX_COURSES_PER_STUDENT = 3`, counted on the student axis |
| SUBS-05 | Capacity never exceeded under concurrency | Criteria OR-merge into the append condition (verified in `DefaultEventStoreTransaction`), retry with jitter, 40-way integration test |
| SUBS-06 | Student can unsubscribe | Unsubscribe slice, narrow AND-criterion on both tags |
| SUBS-07 | Conflicts retried transparently, bounded; rejections typed | Jittered `RetryPolicy` under `FilteringRetryPolicy` and `MaxAttemptsPolicy`, overload translation in a wrapping `RetryScheduler` (Pattern 5) |
| IDEM-01 | Idempotency key enforced inside the DCB decision | Handler interceptor sources by key tag in the same unit of work; tag via `TagResolver.resolve(event, context)`; verified criteria merge (Pattern 4) |
| IDEM-02 | Client-generated entity IDs | Commands carry `CourseId` / `StudentId`; create is repeatable by key |
| DEMO-01 | Decision record captured at append time | Existing `DecisionCaptureEngine` plus a publisher that appends `DecisionRecorded` with `publish(null, ...)`; probe verified no recursion and isolation (Pattern 1) |
| TEST-01 | Given-when-then tests with tag assertions and narrow-boundary no-conflict cases | `AxonTestFixture`, tags asserted through the capture recorder, no-conflict proven on Axon Server (Validation Architecture) |
| TEST-02 | Reflection test of tags per event class | Event catalogue plus `KotlinTagResolver` expected-tag table (Pattern 8) |
| TEST-06 | Architecture tests for module and slice boundaries | New Konsist rules; existing namespace and tag-registry rules need amending (Pitfall 2) |
| TEST-08 | Aggregated Kover with layered thresholds | Root-level `kover(project(...))` merge with per-rule filters (Kover Notes) |
| TEST-15 | Business-specification tests with rule tags | JUnit `@Tag("SUBS-05")` read by Konsist; catalogue generator (Pattern 9) |
| DOC-05 | Event Modeling description per slice | Template fix plus Mermaid CLI image pipeline; rendering verified on the pinned image (Pattern 10) |
</phase_requirements>

## Project Constraints (from CLAUDE.md)

- Kotlin, idiomatic; Spring Boot 4.1.3, Axon Framework 5.4.2 and Axoniq Framework 5.4.2, Axon Server 2026.1.8 pinned by tag and digest. Where the generated "Technology Stack" text conflicts with PROJECT.md or REQUIREMENTS.md, those win (Decision Precedence section).
- Container images are built with Cloud Native Buildpacks, not Jib or Dockerfiles. Kotlin formatting is ktfmt via Spotless, not ktlint. JDK only from `.java-version`, Node from `.nvmrc`, pnpm from `packageManager`; every other Gradle-consumed version comes from the version catalog through `:platform`.
- Entity IDs use TypeID. No MapStruct or mapping generators. No kapt.
- Tags and releases belong to release-please. One branch per phase (`gsd/phase-<N>-<slug>`), squash merges; never force-push; governed paths ask in the main checkout.
- All code, docs and repository artifacts in English. Every artifact auto-formatted and style-checked; every file carries the SPDX header; KDoc on public contracts and decision logic.
- Test levels are Gradle JVM Test Suites with suffix convention (`*Test`, `*ComponentTest`, `*IntegrationTest`, `*ArchitectureTest`); shared helpers in `testFixtures`.
- Every `@Suppress` carries a comment with its reason, checked by a Konsist rule (ROADMAP cross-cutting conventions).
- Qodana gate: `failThreshold: 0`, no baseline, no suppressions.
- GSD workflow enforcement: file changes go through a GSD command. Project skills in use: spike findings, dynamic-consistency-boundaries, axoniq-app-dev.

## Summary

The Phase 2 spikes already built the two hard mechanisms (capture decorator, handling-side retry). Phase 3 research
confirms that every locked decision is implementable on Axon Framework 5.4.2 with the public API plus the single
`@Internal` seam already accepted in ADR-0006, and it closes the open items of the roadmap research list:

1. **D-02 holds.** A recorder that calls `EventStore.publish(null, listOf(event))` appends `DecisionRecorded` to the
   `default` DCB context without being captured itself (the capture engine passes a null `ProcessingContext` through),
   does not recurse and is not selected by course criteria. Probed against the pinned Axon Server 2026.1.8 image this
   session. D-03 is not needed.
2. **D-10 holds.** `DefaultEventStoreTransaction.source` ORs the criteria of every source call of a unit of work into one
   append condition and uses the lowest consistency marker. An interceptor that sources by the idempotency tag in the same
   unit of work therefore puts that criterion into the append condition. The tag itself is added by overriding
   `TagResolver.resolve(event, context)`, because the default two-argument method caches and ignores the context.
3. **Tag limits are not a problem.** Axon Server 2026.1.8 accepted and exactly matched tag values of 70 019 bytes,
   Unicode, whitespace, control characters, NUL and the empty string; keys with hyphens, dots, underscores and capitals
   work; keys and values are case-sensitive. The hash fallback of D-13 is unnecessary.
4. **Retry** needs three small own pieces: a full-jitter `RetryPolicy` (Axon's `ExponentialBackOffRetryPolicy` has no jitter
   and no cap), a configuration properties class, and a wrapping `RetryScheduler` that translates exhaustion of a DCB
   conflict into the typed overload error. The typed error travels over Axon Server as `CommandExecutionException` details.
5. **D-27 is feasible but needs a validation task.** The plugin `io.axoniq.ide.intellij` 0.10.1 exists on the Marketplace
   (SHA-256 recorded below). Qodana's `plugins:` key accepts only an id, so pinning means mounting the unpacked plugin into
   the container; whether Qodana 2026.3 then loads it is unverified, so the first task must run the gate with it, with the
   committed-inspection-profile fallback of D-27 ready.
6. **D-36 pipeline works.** The `mermaid-cli` image `12.0.1` (digest below) bundles Mermaid 12.2.0, renders `eventmodeling`
   including the `pcr` frame, and produced byte-identical SVG on two runs with a fixed SVG id. Cross-architecture identity
   (arm64 laptop vs amd64 CI) is not yet proven.

Three findings change plans and need an owner: the existing Konsist rule forces the namespace `MessageNamespace.COURSES`
and so rejects `courses-diagnostics` (Pitfall 2); the existing `CommandServiceConfigurationEnhancer` registers a
`GeneralConverter` that will collide with Boot's auto-configured one (Pitfall 1); and a decision that appends nothing has
no consistency marker in its record today (Pattern 6 fixes this by reading the marker from the source stream).

**Primary recommendation:** Build Phase 3 as eight plan groups in this order: (1) contracts and kernel (value types,
events, commands, rejections, tags, namespaces, golden files); (2) central mechanisms (capture extension, publisher, retry,
idempotency, tag resolver, metadata, Spring wiring and componentTest); (3) the four slices with fixture tests; (4) race and
idempotency integration tests; (5) architecture rules; (6) Kover aggregation; (7) Qodana plugin; (8) Event Modeling
pipeline, catalogues and ADRs. Plan the three validation spikes (Qodana plugin mount, Kover under isolated projects,
cross-architecture SVG) as the first tasks of their groups.

## Architectural Responsibility Map

This is a backend-only phase: the browser, SSR and CDN tiers are untouched.

| Capability | Primary Tier | Secondary Tier | Rationale |
|------------|-------------|----------------|-----------|
| Decide and enforce invariants (name, capacity, limit) | Command service (API/backend, Axon handler) | Axon Server (DCB append condition) | The decision model folds events, the store enforces the condition atomically |
| Idempotency check and tagging | Command service (central interceptor and tag resolver) | Axon Server (key tag in the append condition) | Check stays inside the DCB boundary, no dedup table |
| Conflict retry and overload translation | Command service (handling-side `CommandBus` decorator) | — | The typed conflict exists only before the Axon Server hop (UP-0003) |
| Decision record capture | Command service (storage-engine decorator) | — | Only seam that sees condition, tags, marker and verdict (ADR-0006) |
| Decision record storage | Axon Server `default` context (`DecisionRecorded` events) | Phase 4 projection later | D-02; no new infrastructure |
| Name normalisation, value validity | Contracts (kernel, valid-by-construction types) | BFF maps failures to 400 in Phase 5 | Used by decision, tagging and API alike |
| Health and readiness | Command service (actuator, HTTP) | — | Only HTTP surface (D-28) |
| Coverage, architecture and catalogue gates | Build (Gradle, Konsist, Kover, Qodana) | CI | Quality gates run in `check` |
| Diagram rendering | Build (Gradle task over a Docker image) | CI | D-36 |

## Standard Stack

### Core (all versions already pinned in `gradle/libs.versions.toml`, read this session)

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| Axon Framework (`org.axonframework:axon-eventsourcing`, `axon-messaging`) | 5.4.2 | Entities, criteria, event store, buses | Already in use; version `axon = "5.4.2"` in the catalog |
| Axoniq Framework (`io.axoniq.framework:axon-server-connector`, `axoniq-spring-boot-starter`) | 5.4.2 | Axon Server connection, Boot auto-configuration | The starter depends on `axoniq-spring-boot-autoconfigure` and `axon-server-connector` (read from the 5.4.1 starter POM; same artifact family) |
| Spring Boot | 4.1.3 | Application, actuator, tests | Catalog `spring-boot = "4.1.3"` |
| Kotlin | 2.4.21 | Language | Catalog |
| Jackson 3 (`tools.jackson`) | 3.3.0 | Event, command and result serialization | Catalog `jackson = "3.3.0"` |
| Konsist | 1.0.0-beta.1 | Architecture rules | Already used by `:tooling:architecture` |
| Kover | 0.9.11 | Aggregated coverage | Already applied per module through `courses.test-suites` |

### To add to the catalog (BOM-managed, so no version entries)

| Library | Managed by | Purpose | When to Use |
|---------|-----------|---------|-------------|
| `org.axonframework:axon-test` | Axon Framework BOM (verified in `axon-framework-bom-5.4.2.pom`) | `AxonTestFixture` | `test` suite of `:command-service` |
| `org.axonframework.extensions.kotlin:axon-kotlin` | same BOM | Nullable `@InjectEntity`, reified gateway helpers | `:command-service` main (spike finding: required) |
| `org.axonframework.extensions.kotlin:axon-kotlin-test` | same BOM | `whenever`, `exception(KClass, message)` | `test` suite |
| `io.axoniq.framework:axoniq-spring-boot-starter` | Axoniq Framework BOM | Spring Boot wiring | `:command-service` main |
| `org.springframework.boot:spring-boot-starter-actuator` | Boot BOM (4.1.3 present in the Gradle cache) | Health and readiness | main |
| `org.springframework.boot:spring-boot-starter-webflux` | Boot BOM (4.1.3 present in the Gradle cache) | HTTP server for actuator; consistent with the BFF | main |
| `org.springframework.boot:spring-boot-starter-test` | Boot BOM | `@SpringBootTest` for `componentTest` | `componentTest` suite |
| `org.axonframework.extensions.spring:axon-spring-boot-starter-test` | Axon Framework BOM | Optional `@AxonSpringBootTest` | only if the componentTest wants the injected fixture |

Plugins: `org.jetbrains.kotlin.plugin.spring` (needed because `@SpringBootApplication`, `@Configuration` and `@EventSourced`
beans must be open; spike finding "@Configuration class may not be final"). It resolves from the Kotlin Gradle plugin that
build-logic already has on its classpath [ASSUMED: applying it without a version works the way the spike did].
The Spring Boot Gradle plugin and `bootBuildImage` stay in Phase 6 (CICD-02).

Actuator server choice (Claude's discretion): use `spring-boot-starter-webflux` (Reactor Netty). Reactor is mandatory for
Axon subscription queries anyway, the BFF is WebFlux, and the module stays free of a servlet container. Expose only
`health` (`management.endpoints.web.exposure.include=health`); the separate management port and readiness groups are
Phase 6 (RES-07).

### Alternatives Considered

| Instead of | Could Use | Tradeoff |
|------------|-----------|----------|
| Publisher built on `EventStore.publish(null, ...)` | `RecordDecision` command to the query service (D-03) | Not needed because D-02 works (probed); D-03 would lose records while the query service is down |
| Own jittered `RetryPolicy` | `ExponentialBackOffRetryPolicy` | No jitter, no cap, shifts `initialWaitTime << n` forever; fails D-33 |
| `EntityIdResolver` for the composite subscription ID | `@TargetEntityId` on a computed command property | Keeps the contract free of a composite ID class; both are untested here (Open Question 1) |
| Spring `@Bean` enhancer | `META-INF/services` registration | Existing KDoc forbids scanning across services |

**Installation:** add the aliases above to `gradle/libs.versions.toml` as BOM-managed libraries (no `version`), then to the
module with `implementation(libs.…)`. No npm package is introduced in this phase.

**Version verification (this session):** `axon-test`, `axon-kotlin`, `axon-kotlin-test` and `axon-spring-boot-starter-test`
5.4.2 sources JARs downloaded from Maven Central and read; the BOM POM lists the same artifact ids; `axoniq-spring-boot-starter`
5.4.2 directory exists in the local Gradle cache.

## Package Legitimacy Audit

The `package-legitimacy` seam supports only npm, PyPI and crates; Maven is not covered (`Usage: gsd-tools package-legitimacy
check --ecosystem <npm|pypi|crates>`). Every new JVM artifact is a member of an already imported, pinned vendor BOM, so the
audit rests on BOM membership plus Maven Central presence.

| Package | Registry | Age | Downloads | Source Repo | Verdict | Disposition |
|---------|----------|-----|-----------|-------------|---------|-------------|
| `org.axonframework:axon-test` 5.4.2 | Maven Central | 5.4.2 released 2026-11-16 | n/a | github.com/AxonFramework/AxonFramework | OK (BOM member, HTTP 200 on Central) | Approved |
| `org.axonframework.extensions.kotlin:axon-kotlin`, `axon-kotlin-test` 5.4.2 | Maven Central | same | n/a | same repository | OK (BOM member, HTTP 200 for `axon-kotlin-test`) | Approved |
| `io.axoniq.framework:axoniq-spring-boot-starter` 5.4.2 | Maven Central | same | n/a | AxonIQ/axoniq-framework | OK (Axoniq BOM member, HTTP 200) | Approved; commercial terms already covered by ADR-0005 and CICD-09 |
| Spring Boot starters (`actuator`, `webflux`, `test`) 4.1.3 | Maven Central | — | — | spring-projects/spring-boot | OK (Boot BOM member, present in Gradle cache) | Approved |
| Docker image `ghcr.io/mermaid-js/mermaid-cli/mermaid-cli` | GHCR | tag 12.0.1 published 2026-11-02 | n/a | github.com/mermaid-js/mermaid-cli | OK (official organisation; digest pinned) | Approved |
| IntelliJ plugin `io.axoniq.ide.intellij` 0.10.1 | JetBrains Marketplace | uploaded 2026-07-29 | 76 407 total | github.com/AxonFramework/IdeaPlugin (Apache-2.0) | OK (publisher AxonIQ B.V., verified vendor); bundles `sentry-8.50.1.jar` | Approved; planner adds a `checkpoint:human-verify` before the CI mount because it is new CI code that executes third-party plugin code |

**Packages removed due to [SLOP] verdict:** none
**Packages flagged as suspicious [SUS]:** none. The Qodana plugin is the only item whose code runs inside a required CI gate;
treat it with a human checkpoint.

## Verified Findings

### Tag Limits (D-11, D-13) [VERIFIED: probe against the pinned image, 2026-11-26]

A throwaway integration test (deleted afterwards, not committed) appended `TagProbe(@EventTag(key = "probe") val value:
String)` events to Axon Server 2026.1.8 (`docker.axoniq.io/axoniq/axonserver:2026.1.8-nonroot@sha256:90a477bc…`, from the
catalog) and sourced them back by exact tag. Output verbatim:

```text
PROBE ascii-1 utf8Bytes=18 append=ok sourced=1
PROBE len-255 utf8Bytes=272 append=ok sourced=1
PROBE len-1000 utf8Bytes=1018 append=ok sourced=1
PROBE len-10000 utf8Bytes=10019 append=ok sourced=1
PROBE len-70000 utf8Bytes=70019 append=ok sourced=1
PROBE unicode-cyrillic utf8Bytes=54 append=ok sourced=1
PROBE unicode-emoji utf8Bytes=36 append=ok sourced=1
PROBE spaces-lead-trail utf8Bytes=37 append=ok sourced=1
PROBE newline utf8Bytes=20 append=ok sourced=1
PROBE nul utf8Bytes=16 append=ok sourced=1
PROBE empty utf8Bytes=15 append=ok sourced=1
PROBE comma-colon-equals utf8Bytes=35 append=ok sourced=1
PROBE keys course-name exact=1 lower=0 upper=0
PROBE keys decision=1 idempotency=1 mixed=1 wrongKey=0
```

Consequences: no length or charset limit is observable in the realistic range, so the NFKC-normalised name goes into the
`course-name` tag as is. Matching is exact and case-sensitive for keys and values, which is why the kernel normalisation
function must be the only producer of the value. The Axon proto declares `Tag { bytes key; bytes value; }` and Axon
documents no limit (`axon-server-api.md` line 55); the probe covers the pinned server only. Tag keys the phase adds:
`course-name`, `idempotency`, `decision`.

### Marker and position facts (D-06 items 4 and 5)

- Sourced events carry their global position: `SourcingEventMessageStream.convertToEventEntry` puts
  `new GlobalSequenceTrackingToken(event.getSequence() + 1)` under `TrackingToken.RESOURCE_KEY`, and the terminal entry
  carries `new GlobalIndexConsistencyMarker(marker)` under `ConsistencyMarker.RESOURCE_KEY`
  [VERIFIED: `SourcingEventMessageStream.java`, read this session].
- `SourcingCondition` has only a start position (`conditionFor(Position position, EventCriteria criteria)`), no end
  [VERIFIED: `SourcingCondition.java`]. "Source by criteria up to a given position" is therefore a client-side bound: source
  from `Position.START` with the recorded criteria and keep entries whose token is at most the recorded marker. The
  existing conflict diagnosis uses the same convention in the other direction (`conditionFor(marker.position(), criteria)`
  returns the first event beyond the marker). The off-by-one (token = sequence + 1 versus marker) must be pinned by an
  integration test before the Phase 11 explorer builds on it.
- A decision that appends nothing records `consistencyMarker = null` today. Probe output: `PROBE readOnlyRecord marker=null
  appendCriteria=null sourcing=[TagFilteredEventCriteria[tags=[Tag[key=course, value=course_01m8aze…]]]]`. The marker of
  what it knew is observable on the source stream (`entry.getResource(ConsistencyMarker.RESOURCE_KEY)`), which
  `DecisionCaptureEngine.source` currently skips as "not an event". Pattern 6 records it.

### Kover notes (TEST-08, D-32)

- Merging: a root (or any) project applies `org.jetbrains.kotlinx.kover` and declares `dependencies { kover(project(":x")) }`
  per module; running the report in the merging project runs the tests of the dependent modules
  [CITED: Kover 0.9.11 docs `index.md`, "Merging reports from different modules"].
- Isolated projects: Kover declared project-isolation support in 0.7.0 and configuration-cache compatibility in 0.9.8
  [CITED: Kover `CHANGELOG.md`]. The repository sets `org.gradle.isolated-projects=true`, so the first Kover task is a build
  that proves the merging project passes `./gradlew check` under it [ASSUMED until run].
- The settings-level plugin `org.jetbrains.kotlinx.kover.aggregation` exists but its documentation calls the DSL
  preliminary; do not use it.
- Rule DSL, read from the Kover 0.9.11 sources: `rule(name: String, action)`, `bound { minValue; coverageUnits;
  aggregationForGroup }`, `groupBy`, filters `includedClasses`, `excludedClasses`, `includedProjects`
  [VERIFIED: `KoverSettingsExtension.kt` lines 183-190 and 327-354 of the settings aggregation variant; the project-level
  `reports { verify { rule { … } } }` block is documented the same way in `index.md`]. Use `CoverageUnit.BRANCH` for the
  branch rule. Filters take class-name patterns with `*` and `?`, so tier filters are class-name globs such as
  `io.github.aanbrn.courses.command.slice.*`.
- Kotlin branch artefacts: Kover fixed K2 enum coverage in 0.8.2, stopped counting optional parameters as branches in 0.7.4
  and skips constant-only objects since 0.7.5/0.8.0 [CITED: `CHANGELOG.md`]. Exhaustive `when` over sealed types, elvis
  operators and `!!` still generate branches that no test can reach; calibrate the 90% branch threshold on the first
  aggregated report, as D-32 allows, and prefer decision code without `!!`.

## Architecture Patterns

### System Architecture Diagram

```text
 client (test now, BFF in Phase 5)
   | CommandGateway.send(cmd, Metadata{idempotencyKey})
   v
 Axon Server (command routing)  ------------------------------+
   |                                                          |
   v   handling side of the command service                   |
 DistributedCommandBus (MIN+50)                               |
   v                                                          |
 OverloadTranslator + RetryingCommandBus (MIN+10, MIN+11)     | conflict re-dispatches the same
   |   FullJitterRetryPolicy under Filtering + MaxAttempts    | CommandMessage (same id)
   v                                                          |
 InterceptingCommandBus -> handler interceptors               |
   | CorrelationDataInterceptor (commandId, attempt, fingerprint, key -> event metadata)
   | IdempotencyInterceptor: source events by tag idempotency=<key> (same UoW, ORed into append condition)
   |        found + fingerprint equal  -> short-circuit with original success (no handler, no append)
   |        found + fingerprint differs -> typed Rejected(idempotency-key-reused)
   v        not found
 @CommandHandler slice (EventAppender)  <-- @InjectEntity decision model (@EventSourced, @EventCriteriaBuilder)
   |        sources by criteria (course axis OR student axis), folds, checks rules in D-16 order
   |        rule broken -> returns Rejected(code), appends nothing
   |        else append(event)  -> TagResolver(event, ctx) adds idempotency=<key> besides payload tags
   v
 DefaultEventStoreTransaction: append condition = OR(all criteria sourced), marker = lowest marker seen
   v  APPEND_EVENTS phase (29000)
 DecisionCaptureEngine (EventStorageEngine decorator)  --records condition, tags, marker, verdict-->
   v                                                                   | whenComplete / onError
 AxonServerEventStorageEngine --conditional append--> Axon Server DCB context "default"
                                                                       v
                                  DecisionRecorder (publisher, bounded queue, 1 worker, batches)
                                       EventStore.publish(null, [DecisionRecorded...])  (no context: not captured)
                                       tag decision=<commandId> only, namespace courses-diagnostics
```

### Recommended Project Structure

```text
backend/contracts/kernel/        IdempotencyKey, CourseName normalisation fn, Tags (+COURSE_NAME, IDEMPOTENCY, DECISION),
                                 MessageNamespace (+DIAGNOSTICS), MetadataKeys, valid-by-construction types
backend/contracts/commands/      commands, per-command sealed results, per-command rejection code sets
backend/contracts/events/        CourseCreated, StudentRegistered, StudentSubscribed, StudentUnsubscribed,
                                 diagnostics/DecisionRecorded
backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/
  CommandServiceApplication.kt   @SpringBootApplication (excluded from the high tier)
  CommandServiceConfiguration.kt  @Configuration: enhancer bean, properties, publisher bean
  capture/                       existing + marker-on-read, DecisionRecordPublisher
  retry/                         ConflictRetry (existing), FullJitterRetryPolicy, ConflictRetryProperties, overload error
  idempotency/                   IdempotencyInterceptor, CommandFingerprint, CommandOutcomes, tag support
  slice/registerstudent|createcourse|subscribe|unsubscribe/   one package per slice, no cross-imports
backend/command-service/src/{test,componentTest,integrationTest,testFixtures}
tooling/architecture/            new rules + catalogue generator (generator in main, drift test in architectureTest)
docs/event-model/                one page per slice, overview board, *.mmd sources, committed light/dark SVG
docs/adr/0017… docs/catalogues/  ADRs and generated pages
```

### Pattern 1: Decision-record publication (D-02, D-06 items 1-3)

**What:** A `DecisionRecorder` implementation turns each `DecisionRecord` into a `DecisionRecorded` event and appends it
without any `ProcessingContext`.

**Why it is safe:**
- `StorageEngineBackedEventStore.publish(null, events)` tags with `tagResolver.resolve(event)` (no context), appends with
  `AppendCondition.none()` and then publishes on the event bus [VERIFIED: `StorageEngineBackedEventStore.java`, `publish`].
- `DecisionCaptureEngine.appendEvents` computes `val draft = context?.let(::draftOf)` and returns the delegate's result
  untouched when `draft == null`, so the record's own append is never captured: no recursion [VERIFIED: file read; probe:
  two units of work produced exactly `recorderCalls=2`, `publishFailures=[]`].
- Domain criteria are `havingTags(...)` (all listed tags must be present, `axon-server-api.md` "Matching semantics"), and
  `DecisionRecorded` has only the tag `decision`, so none of the `course`, `student`, `course-name` or `idempotency`
  criteria can select it. Probe: `courseCriteriaCount=1` after a decision and a published diagnostic event.
- Type restriction: restrict every decision criterion with `andBeingOneOfTypes(...)`. It is not needed for isolation, but it
  is what keeps `CourseRenamed` (Phase 8, same `course` tag) outside the subscribe boundary (COURSE-04). Event type
  restriction uses `QualifiedName` in AF 5.4.2 and the connector sends `QualifiedName.name()`, the same string it stores
  as the event name [VERIFIED: `ConditionConverter.java` lines 141-142, `TaggedEventConverter.java` line 83].
- A Konsist rule guarantees isolation structurally: every `@EventTag` key of the `diagnostics` package equals
  `Tags.DECISION` and no class outside it uses that key; the reflection test (Pattern 8) asserts the full expected tag set.

**Non-blocking publication:** the recorder is invoked from `context.whenComplete` / `onError` on a command thread. Do not
publish inline. Use a bounded `ArrayBlockingQueue`, drop and count when full (D-01: best-effort), and one daemon worker that
drains up to N records and calls `store.publish(null, batch)` once (one gRPC append per batch, not per record). Flush with
a bounded wait on shutdown (RES-04 lands in Phase 6, but a lost tail should still be minimal). A failed publish is logged
and counted, never rethrown.

**Cycle to avoid:** the capture decorator resolves the `DecisionRecorder` when the storage engine is built; a publisher that
takes `EventStore` in its constructor needs the engine, which needs the decorator, which needs the recorder. Resolve the
store lazily (`Lazy` over `Configuration.getComponent(EventStore::class.java)` or `ObjectProvider<EventStore>`).

**Phase 4 path (D-06 item 3):** a plain streaming processor filters on the namespace `courses-diagnostics`; Phase 3 tests
read records with `EventCriteria.havingTags(Tag.of(Tags.DECISION, commandId))` through a unit of work (the probe's `count`
helper shows the pattern).

**Record content:** keep `DecisionRecord` as is, drop nothing from the in-memory class (tests and the capture use
`sourcedEvents`), and map to a smaller payload at publication: command type and id, attempt, sourcing criteria as text,
knowledge marker (new), append criteria, append marker, outcome with code or marker or conflict flag, appended events as
`type` plus tags (no payload, to keep records small and free of user text). Event fields are permissive types (D-20).

### Pattern 2: One decision model per slice, with a sourced creation (D-26)

```kotlin
// Source: spike 001 Domain.kt (companion + @JvmStatic @EventCriteriaBuilder), AF5
// ForcedEntityCreator Javadoc and AnnotationBasedEventSourcedEntityFactory (5.4.2)
@EventSourced(idType = SubscriptionId::class)
class SubscriptionDecision @ForcedEntityCreator constructor() {   // forced: initialised without events, never null (UP-0014)
    var courseExists = false; var capacity = 0; var seatsTaken = 0
    var studentExists = false; var studentCourses = 0; var alreadySubscribed = false

    companion object {
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(id: SubscriptionId): EventCriteria =
            EventCriteria.either(
                EventCriteria.havingTags(Tag.of(Tags.COURSE, id.courseId.toString()))
                    .andBeingOneOfTypes(eventName<CourseCreated>(), eventName<StudentSubscribed>(),
                                        eventName<StudentUnsubscribed>()),
                EventCriteria.havingTags(Tag.of(Tags.STUDENT, id.studentId.toString()))
                    .andBeingOneOfTypes(eventName<StudentRegistered>(), eventName<StudentSubscribed>(),
                                        eventName<StudentUnsubscribed>()),
            )
    }
    // @EventSourcingHandler fun on(e: StudentSubscribed): count on the matching axis, set alreadySubscribed when both match
}
```

`eventName<T>()` is a small reified helper that reads `namespace` and `name` from the class's `@Event` annotation and
returns `QualifiedName(namespace, name)`; never a string literal, so a rename cannot desynchronise criteria and events.

Key points verified in sources:
- In 5.4.2 a plain `@EntityCreator` without a payload (no argument, or `@InjectEntityId` only) yields no entity when no
  event exists. `AnnotationBasedEventSourcedEntityFactory` returns `null` unless the creator is forced [VERIFIED:
  line 392 of `AnnotationBasedEventSourcedEntityFactory.java`; plan 03-01 `RegisterStudentIntegrationTest`]. The
  `EntityCreator` Javadoc still says such a creator "will always initialize the entity, even if no events are found in
  the stream". This is UP-0014; AxonIQ/AxonFramework#5124 dates the change to 5.3.0 and would restore it.
  `@ForcedEntityCreator` (since 5.3.1) always creates the entity [VERIFIED: `ForcedEntityCreator.java` Javadoc]. Use it
  for **every** slice, including `CreateCourse` and `RegisterStudent`, as the only creator on the class. Among creators
  that take no event the one with the most parameters is selected, so a plain identifier-based creator would win over a
  forced no-argument one. Sourcing then happens, so the append has a condition with a non-null consistency marker (Pitfall 3, proven by plan 03-01). A
  plain creator yields `null` without events, with or without a payload. That explains the spike's
  `EntityNotFoundException` with a non-null `@InjectEntity`. (Corrected 2026-11-26 after plan 03-01, deviation 1.)
- `@EventSourced` is a Spring `@Component` with `@Scope("prototype")`, attributes `type`, `idType`, `tagKey`,
  `criteriaResolverDefinition` and others [VERIFIED: `EventSourced.java`]; the default `idType` is `String`, so set it.
- Composite ID: `AnnotationBasedEntityIdResolver` needs exactly one `@TargetEntityId` member [VERIFIED source], so for the
  composite `SubscriptionId(courseId, studentId)` register `@InjectEntity(idResolver = SubscriptionIdResolver::class)` where
  `EntityIdResolver<SubscriptionId>.resolve(message, context)` reads the command payload [VERIFIED: `EntityIdResolver.java`,
  `InjectEntity.java` attributes `idProperty`, `idResolver`]. Make `SubscriptionId` an ordinary data class, not a value
  class, so no JVM name mangling reaches `@EventCriteriaBuilder`. Whether Spring instantiates the resolver class is
  unverified (Open Question 1).
- Single-ID slices (`RegisterStudent`, `CreateCourse`) follow the spike: `@TargetEntityId` on a property resolves the
  unboxed `UUID` for a value-class ID, so register their entity with `idType = UUID::class` and a criteria function taking
  `UUID` (spike finding), or use a resolver returning a plain data-class key. `CreateCourse` needs two criteria (same ID,
  same normalised name), so its ID is a data class `NewCourseKey(courseId, normalizedName)` built by a resolver.

### Pattern 3: Rule order and the typed result (D-16, D-17)

Handlers return the sealed result; rejection is a value. Check order is a straight `when` in the handler, one branch per
rule in D-16 order, each constant taken from the command's rejection set:

```kotlin
@CommandHandler
fun handle(
    command: SubscribeStudent,
    @InjectEntity(idResolver = SubscriptionIdResolver::class) decision: SubscriptionDecision,
    appender: EventAppender,
): SubscribeResult = when {
    !decision.studentExists -> SubscribeResult.Rejected(SubscribeRejection.STUDENT_NOT_FOUND)
    !decision.courseExists -> SubscribeResult.Rejected(SubscribeRejection.COURSE_NOT_FOUND)
    decision.alreadySubscribed -> SubscribeResult.Rejected(SubscribeRejection.ALREADY_SUBSCRIBED)
    decision.studentCourses >= MAX_COURSES_PER_STUDENT -> SubscribeResult.Rejected(SubscribeRejection.STUDENT_COURSE_LIMIT_REACHED)
    decision.seatsTaken >= decision.capacity -> SubscribeResult.Rejected(SubscribeRejection.COURSE_FULL)
    else -> SubscribeResult.Subscribed.also { appender.append(StudentSubscribed(command.courseId, command.studentId)) }
}
```

`SubscribeResult.Rejected(override val code: RejectionCode)` and `@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME,
property = "@type")` already exist in `SubscribeStudent.kt` [VERIFIED: file read]. Unsubscribe uses the narrow criterion
`havingTags(course=c, student=s)` (AND) restricted to `StudentSubscribed` and `StudentUnsubscribed`, so it does not conflict
with subscriptions of other students or to other courses; a concurrent subscribe of the same pair does conflict (correct).

### Pattern 4: Central idempotency (D-07 to D-12)

Four collaborating pieces, none in a slice:

1. **Key in command metadata.** `commandGateway.send(command, Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, key.toString()),
   null)`; `sendAndWait(command, resultType, metadata, context)` exists [VERIFIED: `CommandGateway.java` lines 67, 347].
2. **Tag via the tag resolver.** Override `resolve(event, context)` in `KotlinTagResolver` (or wrap it): payload tags plus
   `Tag.of(Tags.IDEMPOTENCY, key)` when the context carries a command with the key. The default
   `TagResolver.resolve(event, context)` caches by event id and calls the one-argument method
   [VERIFIED: `TagResolver.java`], so the context is ignored unless the two-argument method is overridden. Events published
   with a null context (the diagnostics) get no idempotency tag by construction.
3. **Metadata via correlation data.** Register a `CorrelationDataProvider` (through `CorrelationDataProviderRegistry
   .registerProvider`); `CorrelationDataInterceptor` computes it from the command in `interceptOnHandle` and merges it into
   every message dispatched in the unit of work, events included [VERIFIED: `CorrelationDataInterceptor.java`;
   `MessagingConfigurationDefaults` registers the interceptor on both registries when providers exist]. Provide
   `commandId`, `attempt` (D-04), `idempotencyKey` and `idempotencyFingerprint` (D-09).
4. **The check.** A `MessageHandlerInterceptor<CommandMessage>` registered by decorating `HandlerInterceptorRegistry` with
   `registerCommandInterceptor { … }` (the same shape Axon's own `InterceptorAutoConfiguration` uses
   [VERIFIED: `InterceptorAutoConfiguration.java`]). It runs inside the unit of work before parameter resolution:

   ```kotlin
   override fun interceptOnHandle(message: CommandMessage, context: ProcessingContext,
                                  chain: MessageHandlerInterceptorChain<CommandMessage>): MessageStream<*> {
       val key = IdempotencyKey.parse(message.metadata()[MetadataKeys.IDEMPOTENCY_KEY] ?: error("missing key"))
       val found = eventStore.transaction(context)
           .source(SourcingCondition.conditionFor(EventCriteria.havingTags(Tag.of(Tags.IDEMPOTENCY, key.toString()))))
           .reduce<StoredKey?>(null) { acc, entry -> acc ?: entry.message().toStoredKey() }   // fingerprint + command type
       return DelayedMessageStream.create(found.thenApply { stored ->
           when {
               stored == null -> chain.proceed(message, context)
               stored.fingerprint == fingerprintOf(message) -> MessageStream.just(resultOf(outcomes.success(message)))
               else -> MessageStream.just(resultOf(outcomes.rejected(message, IDEMPOTENCY_KEY_REUSED)))
           }
       })
   }
   ```

   `DelayedMessageStream.create(CompletableFuture<MessageStream<M>>)` is the helper Axon's own `AsyncRetryScheduler` uses
   [VERIFIED]; the `reduce` pattern is the one `CapacityHarness` uses.

**Confirmed: criteria merge.** `DefaultEventStoreTransaction.source` does `ac == null ? AppendCondition.withCriteria(
condition.criteria()) : ac.orCriteria(condition.criteria())` and the append marker is `current.lowerBound(marker)` across
source calls; the transaction object is shared per context (`computeResourceIfAbsent(eventStoreTransactionKey, …)`)
[VERIFIED: `DefaultEventStoreTransaction.java` lines 90-125, `StorageEngineBackedEventStore.transaction`]. So two concurrent
requests with the same key both source the key criterion, both append events tagged with the key, the second append
conflicts on the first's event, and the retry's interceptor finds it.

**Outcome restoration.** Events do not hold the result, because they are queued before the handler returns. The original
outcome is the success value of the command's result type (D-08: only successes are replayed). Restore it from the command
type stored in the metadata through a `CommandOutcomes` lookup: per command, `success` and `rejected(code)`. Recommendation:
derive both by Kotlin reflection from the sealed result (`sealedSubclasses`: the single `objectInstance` is the success, the
subclass whose constructor takes a `RejectionCode` builds the rejection), with the result class found through an annotation
on the command, and enforce the shape with a Konsist rule plus a unit test. An explicit registry list is the simpler
alternative (Open Question 2). `kotlin-reflect` is already a dependency of `:command-service`.

**Fingerprint (Claude's discretion):** `"<command qualified name>:<hex SHA-256 of canonical JSON>"`, canonical JSON from a
dedicated mapper copy with sorted properties (`MapperFeature.SORT_PROPERTIES_ALPHABETICALLY`, [ASSUMED: Jackson 3 name,
confirm at implementation]) over the command payload; `java.security.MessageDigest`, no dependency.

**Key semantics:** a missing or malformed key is a technical error (`IllegalArgumentException`) because the BFF guarantees
a key (D-12). The interceptor adds one sourcing round trip per command.

### Pattern 5: Retry with jitter and the typed overload (D-33, D-34)

Existing: `RetryingCommandBus` at `CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10`, `DEFAULT_MAX_ATTEMPTS = 10`,
`INITIAL_BACK_OFF_MILLIS: Long = 5` [VERIFIED: `ConflictRetry.kt`]. Replace the policy and add translation:

```kotlin
class FullJitterRetryPolicy(private val base: Duration, private val cap: Duration,
                            private val random: RandomGenerator = ThreadLocalRandom.current()) : RetryPolicy {
    override fun defineFor(message: Message, failure: Throwable,
                           previousFailures: List<Array<Class<out Throwable>>>): RetryPolicy.Outcome {
        val shift = previousFailures.size.coerceAtMost(MAX_SHIFT)
        val ceiling = minOf(cap.toMillis(), base.toMillis() shl shift)
        return RetryPolicy.Outcome.rescheduleIn(random.nextLong(ceiling + 1), TimeUnit.MILLISECONDS)
    }
    override fun describeTo(descriptor: ComponentDescriptor) { /* base, cap */ }
}
```

- `RetryPolicy.defineFor(Message, Throwable, List<Class<? extends Throwable>[]>)` and the `Outcome.rescheduleIn` /
  `doNotReschedule` factories are public [VERIFIED: `RetryPolicy.java`]. Compose as `MaxAttemptsPolicy(FilteringRetryPolicy(
  FullJitterRetryPolicy(...)) { conflict }, maxRetries)`; `MaxAttemptsPolicy` retries while `previousFailures.size() <
  maxAttempts` [VERIFIED], so `maxRetries` retries mean `maxRetries + 1` dispatches (the existing KDoc says the same).
- The jitter source is injectable, so a unit test pins delay in `[0, min(cap, base·2^n)]` as a property test and a seeded
  random makes retry timing deterministic.
- **Exhaustion to overload.** `AsyncRetryScheduler` returns `MessageStream.failed(cause)` when the policy says stop, and
  its internal `RetryTask` consumes intermediate failures, so the stream the bus sees fails only on exhaustion or a
  non-retryable failure [VERIFIED: `AsyncRetryScheduler.java`]. Wrap the scheduler: a `RetryScheduler` whose
  `scheduleRetry` delegates and maps a failure whose cause chain holds `AppendEventsTransactionRejectedException` to
  `CommandOverloadedException` via `MessageStream.onErrorContinue` (public, used by Axon's own scheduler).
- **Typed error across the hop.** `CommandOverloadedException` extends `CommandExecutionException(message, cause, details)`
  with a small details DTO (`code = "command-overloaded"`, `attempts`). Axon Server maps a handler exception to a
  `CommandResponse` and rebuilds a `CommandExecutionException` on the dispatcher with the details serialised through the
  converter [VERIFIED: `CommandConverter.convertErrorResponse` and `ExceptionFactory` `COMMAND_EXECUTION_ERROR`]; the
  caller reads `getDetails(CommandOverloaded::class.java)` [VERIFIED: `HandlerExecutionException.getDetails(Class)`]. Do not
  subclass `AxonNonTransientException`; that selects the non-transient error code (`ExceptionUtils.isExplicitlyNonTransient`)
  and the BFF should see overload as transient.
- **Numbers (planner may adjust; derivation, not measurement).** A command's conflicts are bounded by the commits that land
  on its criteria while it retries, at most `min(contenders - 1, capacity)` for the last-seat race, because a rejection
  appends nothing and cannot conflict. Defaults `base = 5 ms`, `cap = 250 ms`, `maxRetries = 25` leave margin over a
  40-way race on capacity 10 and keep the worst-case wait near 6 s. Properties:
  `courses.command.retry.{base,cap,max-retries}` bound to a `@ConfigurationProperties` class with these defaults. Spike 001
  observed 12 contenders on 3 seats: 42 attempts, 30 conflicts, maximum attempt 4.
- The exhaustion test uses `maxRetries = 1` and 40 contenders and asserts the overload error and zero committed events over
  capacity; the 40-way default-bound test asserts exactly `capacity` subscriptions and no exception that is not a typed result.

### Pattern 6: Capture extensions (D-04, D-06 item 5)

1. In `DecisionCaptureEngine.source`, when an entry carries `ConsistencyMarker.RESOURCE_KEY`, fold it into a
   `knowledgeMarker` of the draft with `lowerBound` (as `DefaultEventStoreTransaction.updateAppendPosition` does) and add a
   `knowledgeMarker` property to `DecisionRecord`. A read-only or rejecting decision then has a position of knowledge.
2. Add `attempt` peeking to `AttemptCounter` (`peek(commandId) = (attempts[commandId] ?: 0) + 1`) for the correlation provider
   so event metadata (`commandId`, `attempt`) names the attempt that committed. `AttemptCounter` becomes a shared component.
3. Rejections: the record's outcome is `NothingAppended` for a returned `Rejected`. D-02 wants the rejection code in the
   record. The capture cannot see the handler's result, so add a result hook: a handler interceptor (or the same
   idempotency interceptor, which sees the result stream) reads the `CommandResultMessage` payload and, when it implements
   `Rejection`, stores the code on the draft through a `ResourceKey` the capture draft reads at finish. Keep this next to
   the capture, not in slices.
4. Fixture tests of the capture keep using `CollectingDecisionRecorder`.

### Pattern 7: Fixture tests, tag and boundary assertions (D-29)

`axon-kotlin-test` provides exactly: `Setup.whenever()`, `Setup.whenever(command)`, `Given.whenever()`,
`Given.whenever(command)`, `MessageAssertions.exception(KClass)` and `exception(KClass, message)` [VERIFIED:
`FixtureExtensions.kt`]. The Java API provides `given().event(payload, Metadata)`, `events(...)`, `when().command(payload,
Metadata)`, and on `Then`: `success()`, `events(...)`, `eventsSatisfy`, `noEvents()`, `resultMessagePayload(...)`,
`resultMessagePayloadSatisfies(Class, Consumer)`, `exception…`, `expect(Consumer<Configuration>)`, `expectAsync(...)`
[VERIFIED: `AxonTestPhase.java`]. `AxonTestFixture.with(configurer)` disables the Axon Server enhancer and the PostgreSQL
enhancer by default, so the fixture runs on the in-memory engine, and the `CommandServiceConfigurationEnhancer` registered on
that configurer (as `CommandServiceTestApplication.start` does) brings the tag resolver, capture and retry along
[VERIFIED: `AxonTestFixture.with`].

The fixture's recorded messages hold no tags. Assert tags and boundaries through the capture instead: register a
`CollectingDecisionRecorder` on the same configurer and add a test helper

```kotlin
fun AxonTestPhase.Then.Command.appendedWithTags(recorder: CollectingDecisionRecorder, vararg expected: Pair<String, String>) =
    expect { _ -> recorder.committed().last().appendedEvents.single().tags shouldBe expected.map { RecordedTag(it.first, it.second) }.toSet() }
```

The same record carries `appendCriteria`, `sourcingCriteria` and the append marker, so a test can assert the boundary (for
example that the unsubscribe criteria contain both tags) without touching Axon internals. Given events written with `given()`
are tagged by the registered resolver, which is why the resolver must be on the fixture configuration.
The fixture is sequential, so conflict-freedom of narrow boundaries is proven on Axon Server (Pattern 5 test class
`NarrowBoundariesIntegrationTest`: subscriptions to different courses by different students run concurrently with a barrier
and all commit).

### Pattern 8: Event catalogue, tags and golden files (D-20, D-23, TEST-02)

- A catalogue (`EventCatalogue.all` in `contracts-events`) lists every event class, mirroring the `Tags` registry
  pattern; a Konsist rule asserts every `@Event` class is in it. A reflection test iterates the catalogue and compares the
  tags that `KotlinTagResolver` produces for a sample instance with an expected table (D-25), and asserts that
  `DecisionRecorded` resolves exactly `{decision}` and no domain event resolves it.
- Golden JSON per event class and version lives under test resources of `:serialization-jackson` (which owns the mapper);
  the test deserialises every file and checks a golden file exists per catalogue entry. A Konsist rule asserts the
  same on the file system.
- The events package rule (D-20): Konsist rejects a property type in `events` other than IDs, `String`, `Int`, `Long`,
  `Boolean`, collections of these.

### Pattern 9: Business-rule tags and catalogues (D-31, TEST-15)

JUnit `@Tag("SUBS-05")` at method or `@Nested` level. Tag syntax: a tag must be non-blank, contain no whitespace or ISO
control characters and none of `, ( ) & | !` [ASSUMED from the JUnit user guide; hyphenated IDs are valid]. Konsist reads
the annotation arguments from source (existing rules already read annotation arguments). A generator in
`tooling/architecture` (main) renders the rule catalogue and the rejection-code catalogue from sources plus
`REQUIREMENTS.md`; an architecture test regenerates and compares with the committed pages (drift) and fails on an unknown ID.
Follow the repository pattern of a generator task paired with a check (`generateComposeVersions` / `checkComposeVersions`).
"Domain requirement with status Complete" is read from the `[x]` checkbox lines of `REQUIREMENTS.md` for the COURSE,
STUD, SUBS and IDEM sections.

### Pattern 10: Event Modeling pages and the diagram pipeline (D-35, D-36)

Verified on this machine (arm64, colima): image
`ghcr.io/mermaid-js/mermaid-cli/mermaid-cli@sha256:18938e53497376d524e04b1fc0bf7b6d61a491ce9ff7032bb2855d57155acb10`
(tag `12.0.1`, published 2026-11-02) renders the template's frame types (`ui`, `cmd`, `evt`, `rmo`, `pcr`) to SVG; the
bundled Mermaid is 12.2.0 (read from `node_modules/mermaid/package.json` in the image); two runs with
`-I fixed-id -t default -b transparent` produced byte-identical SVG; `-t dark` produces a different file. Command shape:

```bash
docker run --rm -u "$(id -u):$(id -g)" -v "$PWD/docs/event-model:/data" <image@digest> -i slice.mmd -o slice-light.svg -I slice-light -t default -b transparent
```

Notes for the task: the mounted directory must be under `$HOME` on colima (the repository is); `--platform linux/amd64` is a
candidate pin to remove architecture variance, to be decided by the cross-architecture run (Open Question 4); the task
registers the image from a catalog entry `image-mermaid-cli`, which `ContainerImageArguments`-style inputs and Renovate
already handle for the other images; light and dark outputs are separate files embedded with `<picture><source
media="(prefers-color-scheme: dark)" …>`. The page-per-handler check is a Konsist rule: the kebab-case of each
`@CommandHandler` command class must have a page under `docs/event-model/`.

### Anti-Patterns to Avoid

- **A creation slice without `@InjectEntity`:** appends with `AppendCondition.none()`; two concurrent creates both succeed.
- **Publishing the diagnostic event inside the command's unit of work or with a domain tag:** it would widen boundaries and
  recurse through the capture.
- **A decision model shared by several commands:** recreates the aggregate (D-26).
- **Retrying on the dispatch side:** Axon's default `RetryingCommandBus` (`MIN+1000`) sees only text over Axon Server.
- **Plain `ExponentialBackOffRetryPolicy`:** synchronises contenders and never caps.
- **Business meaning in metadata or rejection codes outside the contracts catalogue.**

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Optimistic concurrency, uniqueness, capacity | Locks, unique indexes, a registry aggregate | DCB append condition from the sourced criteria | Axon merges criteria and enforces atomically |
| Idempotency table | Dedup store | Key tag in the append condition (D-10) | Same atomicity as the decision |
| Retry loop | Own re-dispatch loop | `RetryingCommandBus` + `AsyncRetryScheduler` + custom `RetryPolicy` only | Axon owns scheduling, history and unwrap |
| Conflicting-event diagnosis | New diagnosis | Existing `DecisionCaptureEngine.diagnose` | Already handles both engines (UP-0002) |
| Tag extraction | Reflection per call site | `KotlinTagResolver` (UP-0004) | One place, tested |
| Unicode normalisation | Custom folding | `java.text.Normalizer.NFKC` + `lowercase(Locale.ROOT)` (D-13) | JDK, no dependency |
| SHA-256 | Hash library | `java.security.MessageDigest` | JDK |
| Property tests | Hand-written random loops | `kotest-property` (already in suites) | Shrinking, seeds |
| Architecture checks | Regex over files | Konsist (already) | Typed model of sources |
| Diagram rendering | Own Chromium setup | `mermaid-cli` image | Pinned, verified |

**Key insight:** every cross-cutting concern of this phase attaches to an Axon extension point (storage engine decorator,
command bus decorator, handler interceptor, correlation provider, tag resolver). If a task proposes code in a slice for
capture, retry, idempotency or tagging, it is wrong (D-10, D-26).

## Runtime State Inventory

Not a rename or migration phase: omitted. For the record, the changed Phase 2 event classes (`CourseCreated`,
`StudentSubscribed`) were persisted only in test containers (D-25), and the one non-code artefact that could hold state is a
reused local Axon Server container (`withReuse(true)` in `AxonServerEnvironment`) whose store contains Phase 2 test events
of the old shape. Tests use fresh IDs (D-16 of Phase 2), so stale events cannot be selected, but a developer who reuses a
container across the schema change should recreate it; a golden-file test that reads old-shape events from such a store
would fail, which is why golden files, not the live store, define compatibility.

## Common Pitfalls

### Pitfall 1: The Boot-managed converter collides with the enhancer's converter
**What goes wrong:** `CommandServiceConfigurationEnhancer` registers `GeneralConverter` over `coursesJsonMapper()`. In Spring
Boot, `JacksonConverterAutoConfiguration` already defines a `@Primary GeneralConverter` from the Boot `ObjectMapper`
(conditional on `axon.converter.general` being `jackson` or `default`) [VERIFIED: source]. Axon's default override policy is
`WARN` [VERIFIED: `DefaultComponentRegistry`: `private OverridePolicy overridePolicy = OverridePolicy.WARN`], so one
registration silently wins, and the mapper (and thus the TypeID serialization of IDs) may not be the project one.
**How to avoid:** in the Spring application do not register the converter from the enhancer. Split the enhancer into the
converter part (plain-Java and fixture use) and the rest (tag resolver, capture, retry, idempotency, correlation), and expose
`CoursesJsonModule` as a Boot Jackson module bean so Boot's `ObjectMapper` and Axon's converter share it (spike 002's
`SpringWiringTest` proved the module-bean route). The componentTest must assert that an event round-trips with the TypeID
string in the payload.
**Warning signs:** `Cannot construct instance of …` or raw UUIDs in stored payloads.

### Pitfall 2: Existing Konsist rules reject the new message shapes
**What goes wrong:** `MessageArchitectureTest` computes `namespaceIsRegistered = arguments["namespace"]?.value ==
"MessageNamespace.COURSES"` for every `@Event`, `@Command` and `@Query`, so `@Event(namespace =
MessageNamespace.DIAGNOSTICS, …)` fails the build. `every event tag key is a reference into the Tags registry` requires
`Tags.*` (satisfied by `Tags.DECISION`).
**How to avoid:** add `MessageNamespace.DIAGNOSTICS = "courses-diagnostics"` and amend the rule to accept the registered
namespaces (domain messages stay `COURSES`; only `diagnostics` events may use `DIAGNOSTICS`). Also extend
`ScopeSanityArchitectureTest` expectations for the new package and keep the placement rule (events live in
`contracts/events/src/main`).

### Pitfall 3: A creation or registration slice that sources nothing has no consistency check
**What goes wrong:** the entity pattern with a plain `@EntityCreator`, with or without a payload, yields `null` when no
event exists (5.4.2, UP-0014), and a handler
without `@InjectEntity` appends with `AppendCondition.none()`; two concurrent `CreateCourse` with one name both
commit. `DefaultEventStoreTransaction.appendEvent` only builds an ORIGIN condition from the event tags when
`EntityMetamodel.CREATE_WITHOUT_LOAD` is set, which this design never relies on [VERIFIED: source].
**How to avoid:** every slice, creation included, injects a decision model whose only creator is a `@ForcedEntityCreator` constructor without a payload
(an `@InjectEntityId` parameter is allowed);
the condition then exists because sourcing happened. Test it: two concurrent `CreateCourse` with the same normalised name
and different IDs end with one `CourseCreated` and one `course-name-taken` (after the retry), on Axon Server.

### Pitfall 4: Recorder and event store depend on each other
**What goes wrong:** constructor injection of `EventStore` into the publisher bean creates a cycle through the capture
decorator (Pattern 1). **How to avoid:** lazy lookup; `RecorderGuard` already resolves the recorder at start, which still works.

### Pitfall 5: The default `TagResolver.resolve(event, context)` ignores the context
**What goes wrong:** overriding only the one-argument method leaves the idempotency tag unset, silently: the key criterion
then matches nothing and duplicates pass. **How to avoid:** override the two-argument method; add a unit test that an event
appended in a command unit of work carries the key tag and an event published with a null context does not.

### Pitfall 6: A harness handler and a real slice handler both subscribe `courses.SubscribeStudent`
**What goes wrong:** `CapacityHarness` is registered under the same command name as the real slice; a Spring context with
both fails with a duplicate subscription. **How to avoid:** the harness leaves with the first real slice (CONTEXT.md says so);
migrate `DecisionCaptureTest`, `DecisionCaptureIntegrationTest` and the retry tests to dispatch the real
`SubscribeStudent`, and keep `CommandServiceTestApplication` for plain-Java wiring only.

### Pitfall 7: Records for units of work that are not commands
**What goes wrong:** the capture creates a record for any unit of work that sources or appends, including seeding and test
reads (`commandId == null`). Publishing those to the journal pollutes it and the tag `decision=<commandId>` has no value.
**How to avoid:** the publisher skips records without a `commandId`.

### Pitfall 8: Generated Markdown is reformatted by Prettier
**What goes wrong:** Spotless runs Prettier over `**/*.md`; a generated table that is not Prettier-aligned fails
`spotlessCheck` or is rewritten, which then fails the drift check. **How to avoid:** make the generator emit Prettier-stable
Markdown (compute column widths), or compare after formatting in the drift test. REUSE needs nothing: the aggregate
annotation covers `**`.

### Pitfall 9: Diagram drift between machines
**What goes wrong:** SVG layout depends on the browser build; a drift check that passes on arm64 may fail on amd64 CI.
**How to avoid:** run the cross-architecture comparison first (Open Question 4); pin `--platform` or compare normalised
output.

### Pitfall 10: `@Suppress` comment form
The new Konsist rule must accept the form already used in `DecisionCaptureEngine` (annotation followed by a trailing
`// reason` comment after the closing parenthesis) or that code changes. Decide the accepted forms in the rule's KDoc.

### Pitfall 11: Qodana gate fails closed on new module build directories
`qodana.yaml` excludes `…/build` per module explicitly; any module added in this phase (for example a catalogue module)
needs its `build` path listed, in a governed file.

### Pitfall 12: Concurrency tests without a barrier or pool
Single-threaded dispatch shows zero conflicts; unbarriered dispatch makes conflicts timing-dependent. Use the existing
`ArrivalBarrier` and a fixed pool; assert on records (conflict records carry the conflicting event), never on timing.

## Code Examples

### Tag resolver with the context (Pattern 4)

```kotlin
// Source: Axon 5.4.2 TagResolver.java (two-argument method is a default that caches and ignores the context)
class KotlinTagResolver : TagResolver {
    override fun resolve(event: EventMessage): Set<Tag> = payloadTags(event)          // existing logic

    override fun resolve(event: EventMessage, context: ProcessingContext?): Set<Tag> {
        val key = context?.let { Message.fromContext(it) }?.metadata()?.get(MetadataKeys.IDEMPOTENCY_KEY)
        return if (key == null) payloadTags(event) else payloadTags(event) + Tag.of(Tags.IDEMPOTENCY, key)
    }
}
```

`Message.fromContext(context)` is what `DecisionDraft` already uses to read the command from a unit of work.

### Enhancer registrations (Patterns 4 to 6)

```kotlin
// Source: ConditionalAppendIntegrationTest / CommandServiceConfigurationEnhancer (existing shape), InterceptorAutoConfiguration
registry.registerDecorator(HandlerInterceptorRegistry::class.java, IDEMPOTENCY_ORDER) { config, _, delegate ->
    delegate.registerCommandInterceptor { c -> IdempotencyInterceptor(c.getComponent(EventStore::class.java), …) }
}
registry.registerDecorator(CommandBus::class.java, CONFLICT_RETRY_DECORATION_ORDER) { config, _, bus ->
    RetryingCommandBus(bus, OverloadTranslatingScheduler(conflictRetryScheduler(executor, properties), properties))
}
```

`CorrelationDataProviderRegistry.registerProvider` takes a component builder and is applied only to infrastructure
components created after registration [CITED: its Javadoc], so register it in the enhancer, not lazily.

### Component test shape (D-30)

`@SpringBootTest(properties = ["axon.axonserver.enabled=false", …])` with the componentTest dependencies. The property is
read by `AxonServerAutoConfiguration` (`@ConditionalOnProperty(name = "axon.axonserver.enabled", havingValue = "false")`
registers a `ConfigurationEnhancer` that disables `AxonServerConfigurationEnhancer`) [VERIFIED: source]. The test dispatches
through the injected `CommandGateway` with a key, asserts a typed `Rejected` result for a business rule, asserts
the retry decorator, interceptor and capture engine are present in the configuration, and reads a `DecisionRecorded`
from the in-memory store. That in-memory default after disabling the connector is [ASSUMED]; if the context fails to
start, register `InMemoryEventStorageEngine` the way `CommandServiceTestApplication.inMemory` does.

### Narrow-boundary no-conflict integration test (TEST-01)

Run N pairs `(course_i, student_i)` through the real `SubscribeStudent` behind one `ArrivalBarrier`; assert every result is
`Subscribed`, `recorder.conflicts()` is empty and every record's `attempt` is 1. The converse test: N students on one
`capacity = k` course yields exactly `k` `Subscribed`, `N - k` `course-full`, no technical failure.

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| Aggregate with identity-scoped loading | DCB decision model sourced by tag criteria | AF 5.0 | One narrow model per slice |
| Dispatch-side retry on `RetryingCommandBus` | Handling-side retry at `MIN+10` | Spike 001, ADR-0006 | Needed because the remote conflict loses its type (UP-0003) |
| Default tag resolver | `KotlinTagResolver` | Phase 2 (UP-0004) | Value-class IDs tagged by TypeID |
| `ExponentialBackOffRetryPolicy` only | Full-jitter policy composed under Axon's filtering and attempts policies | This phase | Contenders de-synchronise |
| Marketplace "latest" plugins in CI | Pinned plugin artefact mounted into Qodana | This phase (D-27) | Reproducible gate |

**Deprecated/outdated:** `HandlerExecutionException.getDetails()` without a type is deprecated since 5.3.0 (use
`getDetails(Class)`); `SourcingCondition.start()` is deprecated since 5.1.0 (use `strategy()`); `@Event` types in criteria
use `QualifiedName`, not class-name strings as the vendored skill's Java example suggests.

## Assumptions Log

| # | Claim | Section | Risk if Wrong |
|---|-------|---------|---------------|
| A1 | `org.jetbrains.kotlin.plugin.spring` applies without an explicit version in this build | Standard Stack | One-line fix: add a catalog plugin alias |
| A2 | Kover merging at the root passes `./gradlew check` under `org.gradle.isolated-projects=true` | Kover notes | Fall back to a per-module verify plus a report-only merge; needs a decision before D-32 is final |
| A3 | `MapperFeature.SORT_PROPERTIES_ALPHABETICALLY` is the Jackson 3 name for canonical property order | Pattern 4 | Wrong fingerprint implementation; compile error, cheap to fix |
| A4 | JUnit `@Tag` accepts `SUBS-05` (hyphen allowed; forbidden: whitespace, control chars, `, ( ) & | !`) | Pattern 9 | Rule IDs would need a different tag format |
| A5 | Disabling the Axon Server connector leaves a working in-memory storage engine in a Spring context | Code Examples | Component test registers the engine explicitly |
| A6 | Spring (or Axon) can instantiate an `EntityIdResolver` class named in `@InjectEntity(idResolver = …)` | Pattern 2 | Use `@TargetEntityId` on a computed property or a registered resolver bean |
| A7 | Qodana 2026.3 loads the unpacked Marketplace plugin when mounted under `/opt/idea/plugins/` | Standard Stack, Open Questions | D-27 fallback profile applies |
| A8 | Retry defaults (5 ms, 250 ms, 25 retries) suffice for the 40-way race at capacity 10 | Pattern 5 | Raise `maxRetries`; derivation in Pattern 5, the integration test is the proof |
| A9 | The `eventmodeling` renderer output is identical on amd64 and arm64 | Pattern 10 | Pin platform or normalise in the drift check |
| A10 | Off-by-one between the event position token (`sequence + 1`) and the consistency marker is as inferred | Verified Findings | Phase 11 boundary reconstruction off by one event; test before relying on it |
| A11 | `DecisionRecorded` publication through `publish(null, batch)` keeps working when Axon Server restarts mid-run (best-effort losses accepted by D-01) | Pattern 1 | Records lost; acceptable by D-01 |

## Open Questions (RESOLVED)

Every question below carries its resolution and the plan that gates it.

1. **Composite entity ID resolution**
   - What we know: `AnnotationBasedEntityIdResolver` needs exactly one `@TargetEntityId`; `EntityIdResolver` is a functional
     interface; `@InjectEntity(idResolver = …)` exists.
   - What's unclear: how the resolver class is instantiated in Spring, and whether `@EventSourced(idType =
     SubscriptionId::class)` accepts a data class from Kotlin without extra registration.
   - Recommendation: the first slice task is a 30-minute spike test (subscribe slice, fixture) before the other slices copy
     the pattern; fallback is a computed `@get:TargetEntityId` property marked `@get:JsonIgnore`.
   - **RESOLVED** (decision with fallback, gated in plan 03-08): the first composite-ID slice is create-course
     (`NewCourseKey`), earlier than subscribe; its slice task starts with the check. If `@InjectEntity(idResolver = …)`
     cannot instantiate the resolver, the resolver is registered through `@EventSourced(entityIdResolverDefinition = …)`
     or the ID becomes a computed `@get:TargetEntityId` property marked `@get:JsonIgnore`. The form that works is recorded
     in the 03-08 SUMMARY and copied by plan 03-12 for the subscribe and unsubscribe keys.

2. **Result restoration for the idempotency short-circuit and for `idempotency-key-reused`**
   - What we know: the interceptor needs a success value and a rejection factory per command; events cannot carry the result.
   - What's unclear: reflection over sealed results versus an explicit registry.
   - Recommendation: reflection with a command-level annotation plus a Konsist rule and a unit test over every command.
   - **RESOLVED** (plan 03-13): reflection over the type argument `R` of the kernel marker `StateChangingCommand<R>` and
     the sealed subclasses of `R` (one `data object` success, one `Rejected(code)`); the marker interface replaces the
     command-level annotation. `CommandContractArchitectureTest` (plan 03-15) enforces the result shape on every command
     and `CommandOutcomesTest` (plan 03-13) restores the outcome of every Phase 3 command.

3. **Retry numbers**
   - Recommendation: 5 ms / 250 ms / 25 retries, confirmed by the 40-way test and a tiny-bound test; raise if the first CI
     run shows exhaustion.
   - **RESOLVED** (plans 03-05, 03-10, 03-17): defaults base 5 ms, cap 250 ms, 25 retries in `ConflictRetryProperties`,
     bound through `courses.command.retry.*`; the 40-way race and the tiny-bound overload test on Axon Server prove them
     and record the maximum attempt observed. `maxRetries` is raised only on that evidence, never to hide an exhausted race
     (prohibition of plan 03-17).

4. **Cross-architecture SVG determinism**
   - What we know: two runs on arm64 are byte-identical. An attempt to run the image as `linux/amd64` failed locally with
     `docker: cannot overwrite digest sha256:…` (classic image store holds the arm64 variant under the digest).
   - What's unclear: whether amd64 CI renders the same bytes.
   - Recommendation: first task of the diagram group renders on a GitHub-hosted runner and on the laptop and compares; pin
     `--platform linux/amd64` if they differ.
   - **RESOLVED** (by design, plans 03-06 and 03-09): the drift check compares stamps written at render time (source
     SHA-256, image reference, SHA-256 of the SVG content), not re-rendered bytes, so `checkDiagrams` runs in `check`
     without Docker and never needs byte identity across arm64 and amd64. Rendering stays an on-demand developer step; no
     cross-architecture render comparison is needed. ADR-0017 records the consequence.

5. **Qodana plugin mount**
   - What we know: plugin id `io.axoniq.ide.intellij`, 0.10.1, SHA-256 `20836a04198db59ddb5e958076cb364d15ce85f6ca30055c839a47cd7ecb695f`
     for `IdeaPlugin-0.10.1-signed.zip` (downloaded from `downloads.marketplace.jetbrains.com/files/18628/1119101/`), contents
     `IdeaPlugin/lib/IdeaPlugin-0.10.1.jar` and `sentry-8.50.1.jar`, since-build 242, no upper bound; Qodana's `plugins:` key
     takes only an id; custom plugins mount under `/opt/idea/plugins/` in 2026.3 [CITED: Qodana plugin docs].
   - What's unclear: whether Qodana loads a mounted unpacked plugin directory and whether Sentry makes network calls in the
     gate. How Renovate tracks it (a custom regex manager on a catalog or `.qodana` pin file).
   - Recommendation: task 1 of the Qodana group runs `scripts/qodana.sh` with the plugin mounted on one annotated handler and
     one control function; on failure ship the fallback profile and record both in the ADR. Verify the download checksum in
     `scripts/qodana.sh` before the mount; the plugin directory and script changes are governed paths.
   - **RESOLVED** as a decision with a gated fallback (plan 03-25): Task 1 downloads 0.10.1 by version, verifies the
     SHA-256 above and inspects the zip contents and the Sentry configuration without executing the plugin; a
     `checkpoint:human-verify` with `gate="blocking-human"` (Task 2) approves running third-party code inside the required
     gate or selects the fallback; Task 3 mounts the plugin read-only under `/opt/idea/plugins/`, probes one annotated
     and one unannotated member, and ships the D-27 fallback inspection profile if Qodana does not load the mounted
     plugin. Renovate tracks `.qodana/axon-plugin.properties` through a custom regex manager, `.qodana/**` becomes a
     governed path, and ADR-0023 records the route taken.
   - **Amended 2026-11-26 (quick task 261126-pf1, ADR-0018):** the plugin was mounted by `scripts/qodana.sh` in that
     quick task, not in plan 03-25. The mount under `/opt/idea/plugins/` loads (`idea.log` names
     `Axon Framework (io.axoniq.ide.intellij, 0.10.1)`), the SHA-256 values above were verified, and the Sentry client is
     reachable only from the IDE's error-report button and a Tools-menu action, so the gate sends nothing. The decision is
     recorded in ADR-0018, and plan 03-25 only confirms it at the end of the phase.

6. **Rule-tag completeness check semantics**
   - What's unclear: which requirement IDs count as "domain requirements with status Complete" while the phase is in flight.
   - Recommendation: the check reads `REQUIREMENTS.md` checkboxes and runs in the final plan, after the statuses are updated.
   - **RESOLVED** (plan 03-24): the check reads the `REQUIREMENTS.md` checkboxes and covers the domain prefixes COURSE,
     STUD, SUBS, XFER, WAIT and IDEM. It joins `check` in plan 03-24, after every tagged test of the phase exists. The
     phase's own requirements are unchecked while it runs, so they bind when the phase transition marks them complete;
     IDEM-04 is the only domain requirement complete today, and plan 03-24 tags the TypeID tests that prove it, so the
     check passes from its first run.

## Environment Availability

| Dependency | Required By | Available | Version | Fallback |
|------------|------------|-----------|---------|----------|
| JDK | build | yes | 25.0.5.1 LTS (`.java-version` = 25) | — |
| Gradle wrapper | build | yes | 9.9.2 (daemon from probe runs) | — |
| Docker engine (colima) | Axon Server Testcontainers, Qodana, mermaid-cli | yes | 29.10.1, context colima; Compose v2.32.1 | CI only (laptops without Docker skip integration tests) |
| Axon Server image | integration tests | yes | `2026.1.8-nonroot` (pulled; probes ran) | — |
| Node | Prettier via Spotless | yes | v24.20.0 | — |
| mermaid-cli image | diagrams | yes | 12.0.1, digest `sha256:18938e53…`, Mermaid 12.2.0 (arm64 pulled locally) | none needed |
| Qodana image | gate | not exercised this session | `jetbrains/qodana-jvm-community:2026.3@sha256:5420d961…` (from `qodana.yaml`) | run in CI |
| IntelliJ plugin `io.axoniq.ide.intellij` | D-27 | downloadable | 0.10.1 | committed inspection profile (D-27 fallback) |
| GitHub-hosted amd64 runner | SVG determinism check | CI only | — | `--platform linux/amd64` emulation |

**Missing dependencies with no fallback:** none.

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit 6.1.3 (catalog `junit`), Kotest assertions and property 6.2.7, `AxonTestFixture` 5.4.2, Konsist 1.0.0-beta.1, Testcontainers 2.0.5 |
| Config file | `build-logic/src/main/kotlin/courses.test-suites.gradle.kts` (suites `test`, `componentTest`, `integrationTest`, `architectureTest`), module `build.gradle.kts` |
| Quick run command | `./gradlew :command-service:test` |
| Full suite command | `./gradlew check` (every suite, Kover verification, drift checks, Qodana is a separate CI job: `scripts/qodana.sh`) |

### Phase Requirements → Test Map

| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| COURSE-01 | Course created with name and capacity | unit (fixture) | `./gradlew :command-service:test --tests '*CreateCourse*'` | ❌ Wave 0 |
| COURSE-02 | Same normalised name rejected, also under concurrency | unit + integration | `…:test --tests '*CreateCourse*'`, `…:integrationTest --tests '*CourseNameRace*'` | ❌ Wave 0 |
| COURSE-07 | Unknown course rejected after student existence (D-16 order) | unit | `…:test --tests '*SubscribeStudent*'` | ❌ Wave 0 |
| STUD-01 | Student registered; duplicate rejected | unit | `…:test --tests '*RegisterStudent*'` | ❌ Wave 0 |
| STUD-02 | Unknown student rejected first (D-16 order) | unit | `…:test --tests '*SubscribeStudent*'` | ❌ Wave 0 |
| SUBS-01..03 | Free seat, duplicate, 3-course limit | unit | `…:test --tests '*SubscribeStudent*'` | ❌ Wave 0 |
| SUBS-05 | Capacity under 40-way race; no false conflicts | integration | `…:integrationTest --tests '*CapacityRace*' --tests '*NarrowBoundaries*'` | partly (harness-based test exists) |
| SUBS-06 | Unsubscribe frees a seat | unit | `…:test --tests '*UnsubscribeStudent*'` | ❌ Wave 0 |
| SUBS-07 | Retry bounded, typed overload, typed rejections | unit + integration | `…:test --tests '*Retry*'`, `…:integrationTest --tests '*Overload*'` | partly (`ConflictRetry` exists) |
| IDEM-01 | Resend appends nothing; reuse rejected; concurrent same key single event | unit + integration | `…:test --tests '*Idempotency*'`, `…:integrationTest --tests '*IdempotencyRace*'` | ❌ Wave 0 |
| IDEM-02 | Create by client ID repeatable by key | unit | `…:test --tests '*CreateCourse*'` | ❌ Wave 0 |
| DEMO-01 | Record per attempt published, isolated, marker on read-only decisions | unit + component + integration | `…:componentTest`, `…:integrationTest --tests '*DecisionRecord*'` | partly |
| TEST-01 | Tag and boundary assertions | unit | the slice tests | ❌ Wave 0 |
| TEST-02 | Expected tags per event class | unit | `:contracts-events:test` or `:serialization-jackson:test` | ❌ Wave 0 |
| TEST-06 | Slice and module boundaries | architecture | `./gradlew :tooling:architecture:architectureTest` | exists; rules to add |
| TEST-08 | Layered coverage | verification | `./gradlew koverVerify` (root) wired into `check` | ❌ Wave 0 |
| TEST-15 | Prose names, rule tags, catalogue drift | architecture | `…:architectureTest` | ❌ Wave 0 |
| DOC-05 | Page per command handler, SVG drift | architecture + Gradle | `…:architectureTest`, `./gradlew checkDiagrams` (name chosen by planner) | ❌ Wave 0 |

### Sampling Rate
- **Per task commit:** `./gradlew :command-service:test :tooling:architecture:architectureTest` (under 2 minutes without containers)
- **Per wave merge:** `./gradlew check` including `integrationTest` (Docker required)
- **Phase gate:** full `./gradlew check`, `scripts/qodana.sh`, Kover verify green before `/gsd-verify-work`

### Wave 0 Gaps
- [ ] Catalog aliases and dependencies: `axon-test`, `axon-kotlin`, `axon-kotlin-test`, `axoniq-spring-boot-starter`, Boot starters, Kotlin Spring plugin
- [ ] Contracts: value types, events, commands, rejection sets, `Tags`, `MessageNamespace.DIAGNOSTICS`, `MetadataKeys`
- [ ] `EventCatalogue`, golden files, tag reflection test
- [ ] Fixture helpers: recorder-based tag assertion, key-bearing `when().command(payload, Metadata)`, shared `testFixtures`
- [ ] Konsist rules (slice isolation, events package, golden file per event, `@Suppress` reason, rule tags, prose names in tests only, handler page, tag isolation)
- [ ] Kover root aggregation and the first calibration run
- [ ] Checks named in the resolutions of Open Questions 1 and 5 (plans 03-08 and 03-25); Open Question 4 needs none

## Security Domain

`security_enforcement` is enabled with ASVS level 1 and `block_on: high`. The phase has no authentication or user-facing
HTTP; the surface is the Axon command channel and actuator.

### Applicable ASVS Categories

| ASVS Category | Applies | Standard Control |
|---------------|---------|-----------------|
| V2 Authentication | no (v1 has no auth, AUTH-01 is v2) | — |
| V3 Session Management | no | — |
| V4 Access Control | no (role switcher is Phase 7, not enforced) | — |
| V5 Input Validation | yes | Valid-by-construction value types (`CourseName`, `Capacity`, student name, IDs, `IdempotencyKey`); no control characters in names; typed rejections for business rules |
| V6 Cryptography | minimal | SHA-256 for the fingerprint via the JDK; no custom primitives; fingerprint is integrity of intent, not a secret |
| V7 Errors and Logging | yes | Failures of the recorder are logged without payload; overload and rejection results carry codes only; the overload details DTO holds a code and an attempt count, never exception text from the store |
| V14 Configuration | yes | Actuator exposes `health` only; no secrets in properties; the Axon Server token stays in an untracked env file (ADR-0005) |

### Known Threat Patterns

| Pattern | STRIDE | Standard Mitigation |
|---------|--------|---------------------|
| Replay of a command with the same key but altered payload | Tampering | Fingerprint compared on resend; `idempotency-key-reused` |
| Key guessing or collision across users | Spoofing | UUID keys; scope global in v1 (documented); a user-scoped second tag later (D-11) |
| Retry amplification under contention (self-DoS) | Denial of service | Bounded retries, capped jitter, typed overload error mapped to 503 in Phase 5 |
| Unbounded diagnostic queue | Denial of service | Bounded queue, drop and count (D-01) |
| User text in diagnostics (log or journal injection) | Tampering, information disclosure | Records hold codes, tags and types, no payload text; names have no control characters |
| Normalisation bypass of name uniqueness | Tampering | One kernel function for decision and tag; property tests; tags match exactly, so no second producer exists |
| Third-party plugin code in the required CI gate | Tampering | Pinned version, SHA-256 verified before mounting, human checkpoint, governed path |
| Actuator information exposure | Information disclosure | `management.endpoints.web.exposure.include=health` |

## Sources

### Primary (HIGH confidence)
- Axon Framework 5.4.2 sources JARs read this session: `DefaultEventStoreTransaction`, `StorageEngineBackedEventStore`,
  `TagResolver`, `MetadataBasedTagResolver`, `SourcingCondition`, `SourcingStrategy`, `GlobalIndexConsistencyMarker`,
  `EntityCreator`, `ForcedEntityCreator`, `AnnotationBasedEventSourcedEntityFactory`, `EventSourced`, `InjectEntity`,
  `AnnotationBasedEntityIdResolver`, `RetryPolicy`, `AsyncRetryScheduler`,
  `MaxAttemptsPolicy`, `ExponentialBackOffRetryPolicy`, `RetryingCommandBus`, `InterceptingCommandBus`,
  `CorrelationDataInterceptor`, `HandlerExecutionException`, `CommandExecutionException`, `CommandGateway`,
  `AxonTestFixture`, `AxonTestPhase`, `axon-kotlin-test` `FixtureExtensions.kt`, Spring autoconfigure classes
  (`InterceptorAutoConfiguration`, `AxonAutoConfiguration`, `JacksonConverterAutoConfiguration`,
  `AxonServerAutoConfiguration`), Axon Server connector (`SourcingEventMessageStream`, `ConditionConverter`,
  `TaggedEventConverter`, `ExceptionFactory`, `CommandConverter`, `AxonServerEventStorageEngine`).
- Live probes against `docker.axoniq.io/axoniq/axonserver:2026.1.8-nonroot@sha256:90a477bc…` (tag limits; recorder
  publication, isolation, no recursion, read-only marker) on 2026-11-26.
- Repository files read: CONTEXT.md, REQUIREMENTS.md, STATE.md, ROADMAP.md (Phase 3 and cross-cutting), `libs.versions.toml`,
  `qodana.yaml`, `scripts/qodana.sh`, command-service main and fixtures, contracts, `MessageArchitectureTest`,
  `TestNamingArchitectureTest`, `ArchitectureScopes`, `courses.test-suites`, `courses.root`, `courses.architecture-tests`,
  `REUSE.toml`, ADR-0006, template `event-model-slice.md`, spike findings and vendored DCB skill.
- `mermaid-cli` image run on 2026-11-26 (rendering, determinism, bundled Mermaid version).
- JetBrains Marketplace API for plugin 18628 (`xmlId`, versions, since/until build).

### Secondary (MEDIUM confidence)
- Kover 0.9.11 docs and changelog via WebFetch (merging, isolation support history); Kover plugin sources (rule DSL names
  from the settings variant).
- Qodana "Extending Qodana with plugins" page (id-only key, custom jar mount paths).

### Tertiary (LOW confidence)
- JUnit `@Tag` syntax rules from memory (A4); Jackson 3 `MapperFeature` name (A3).

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH, every artifact is an existing BOM member and version.
- Architecture: HIGH for capture, publication, idempotency, retry (source-read plus probes); MEDIUM for composite entity ID resolution and Spring wiring details (Open Questions 1, Pitfall 1).
- Pitfalls: HIGH, each is tied to a read source or an existing repository rule.
- Quality gates (Kover under isolated projects, Qodana plugin, SVG cross-arch): MEDIUM, each has a named validation task.

**Research date:** 2026-11-26
**Valid until:** 2026-12-26 (Axon 5.4.x patch releases and Renovate bumps may move versions; re-check if the Axon BOM changes before planning completes)

