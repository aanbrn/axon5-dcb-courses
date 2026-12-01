# Phase 3: Command Walking Skeleton - Context

**Gathered:** 2026-11-26
**Status:** Ready for planning

<domain>
## Phase Boundary

The command service becomes a Spring Boot application that enforces the core multi-entity invariants through DCB
decisions: unique (normalised) course name, course capacity and the per-student limit of 3 courses, plus student
registration, subscribe and unsubscribe. Proven under real concurrency against Axon Server. Idempotency keys and decision
records are built in from the first event. Tests read as a business specification, architecture rules guard module and
slice boundaries, Kover enforces layered coverage, and every slice has an Event Modeling description.

Requirements: COURSE-01, COURSE-02, COURSE-07, STUD-01, STUD-02, SUBS-01, SUBS-02, SUBS-03, SUBS-05, SUBS-06, SUBS-07,
IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05. (STUD-02 was split per D-31 during
planning: STUD-02 keeps student existence, COURSE-07 is course existence.)

Not in this phase: read models and queries (Phase 4), REST/BFF (Phase 5), rename and capacity change (Phase 8), and any
UI.

</domain>

<decisions>
## Implementation Decisions

Numbering restarts at D-01 for Phase 3. "Phase 2 D-nn" refers to `02-CONTEXT.md`.

### Decision records (DEMO-01, SC4)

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

### Idempotency (IDEM-01, IDEM-02, SC3)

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

### Domain rules (COURSE-01/02, STUD-01/02, SUBS-01..07)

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

### Event catalogue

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

### Slice style

- **D-26:** Idiomatic AF5: one narrow decision model per slice, `@EventSourced` with `@EventCriteriaBuilder` (the
  boundary in one place) and `@EventSourcingHandler`; the `@CommandHandler` receives it through `@InjectEntity` and
  appends through `EventAppender`, checking rules in D-16 order. Package per slice; slices never import each other
  (Konsist); a model shared by several commands is rejected because it recreates the aggregate. Rejected: a functional
  decide/evolve core with our own adapter (hides AF5, own mini-framework, boundary falls out of the main test) and a
  hybrid. **Creator (amended 2026-11-26 after plan 03-01):** the decision model's only creator is a
  `@ForcedEntityCreator` constructor without a payload; an `@InjectEntityId` parameter is allowed. No second creator
  exists, because a plain identifier-based creator would take precedence over the forced one. The line above
  `@EventSourced` carries a `// UPSTREAM: UP-0014` marker comment. Why: in Axon Framework 5.4.2 a plain `@EntityCreator`
  without a payload yields no entity when no event exists, so the handler fails with `EntityNotFoundException`,
  although its Javadoc says otherwise (03-01-SUMMARY deviation 1,
  `docs/upstream/0014-entity-creator-without-events.md`). Forced creation keeps the sourcing, so the append still
  carries a condition with a non-null consistency marker (RESEARCH Pitfall 3).
- **D-27:** Qodana `UnusedSymbol` without suppressions. **Primary:** the AxonIQ "Axon Framework" IntelliJ plugin (states
  support for AF 4.x and 5.x) in the IDE and in Qodana, so the gate sees what the IDE sees. Verified by the author on
  2026-11-26 on `.planning/spikes/001-decision-record-capture/src/main/kotlin/spike/Domain.kt`: AF5 handlers are not
  flagged, a control unannotated function is. **Research condition:** Qodana JVM Community loads the plugin at a
  **pinned** version (for example a pinned `.jar` in `.qodana`, downloaded by version with a checksum and tracked by
  Renovate), never "latest from Marketplace on every run"; the plugin configuration becomes a governed path.
  **Fallback:** a committed project inspection profile equal to `Default` plus Axon annotations as entry points, with a
  check that it differs from `Default` only there. In both cases: run Qodana on the first slice and act on real
  findings; no suppressions, no baseline, `failThreshold: 0`; an ADR amends the Qodana key decision.
  **Amended 2026-11-26 (quick task 261126-pf1, ADR-0018):** the primary route is taken now. The pinned plugin, mounted by
  `scripts/qodana.sh` after a checksum check, is the only Axon mechanism and no Axon annotation is an entry point, so a
  plugin that fails to load fails the gate. Spring `@Bean` is an entry point that the launcher installs as
  `.idea/misc.xml` (the `qodana.yaml` bootstrap route left Qodana without modules; the launcher route works). The
  committed profile `.qodana/profiles/courses.xml` keeps the `SameParameterValue` scope (`PRIVATE`) and the `Annotator`
  options; `checkQodanaProfile` guards the profile and the entry-point list. `RejectionCode` is no longer a value
  class, because a constructor that takes a value class is private in Qodana's view. Plan 03-25 shrinks to a phase-end
  confirmation.
- **D-28:** The command service becomes a Spring Boot application with the Axon starter; no REST; HTTP only for actuator
  health and readiness.

### Tests and coverage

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

### Conflict retry (SUBS-07, SC2, STATE.md WR-01)

- **D-33:** The retry bound is configurable through properties with defaults; back-off is capped full jitter; a 40-way
  concurrent subscription test on real Axon Server ends with exactly `capacity` subscriptions and zero infrastructure
  errors. Numbers (base, cap, max attempts) are the planner's.
- **D-34:** Retry exhaustion is a **typed overload error of our own** (not the raw `AppendEventsTransactionRejectedException`),
  not a business rejection: SC1 reads "business rejections are typed results only", overload is a separate typed
  category, and the BFF maps it to 503 with `Retry-After` in Phase 5. The default bound is chosen so the 40-way race
  never reaches it; a test with a tiny bound proves the overload error. Record in an ADR together with the UP-0003
  context (handling-side retry).

### Event Modeling and diagrams (DOC-05)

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

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Scope and requirements
- `.planning/ROADMAP.md` § Phase 3 — goal, success criteria SC1–SC5, research topics; § Cross-Cutting Conventions
  (IDEM-01/02, DEMO-01, TEST-01/02/06/08/15, DOC-05 become standing obligations from this phase)
- `.planning/REQUIREMENTS.md` — COURSE, STUD, SUBS, IDEM, DEMO, TEST and DOC requirement texts; source of rule IDs (D-31)
- `.planning/PROJECT.md` § Key Decisions — Qodana gate, test suffix convention, TypeID, line width
- `.planning/STATE.md` § Blockers/Concerns — WR-01 retry obligations, Qodana `UnusedSymbol`, `@Internal` capture SPI

### Prior phase decisions
- `.planning/phases/02-runtime-infrastructure-dcb-spikes/02-CONTEXT.md` — D-01..D-48 (layout, contracts, message naming
  D-03, sealed results D-05/D-44, TypeID D-06..D-11, test levels D-15..D-22, licence D-25/D-47)

### DCB and Axon
- `.claude/skills/dynamic-consistency-boundaries/` — vendored AxonIQ DCB skill; `references/examples.md` §1 is the
  canonical subscription decision model with `@EventCriteriaBuilder` and `andBeingOneOfTypes`
- `.claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md` — capture decorator,
  handling-side retry, "creation without sourcing has no consistency check", concurrency tests need a thread pool
- `.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md` — `KotlinTagResolver`,
  `UUID` entity id type with axon-kotlin, sealed results over Jackson
- `.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md` — Axon Server compose and licence
  behaviour (`maxContexts: 1`)
- `.planning/research/FEATURES.md` §1 — command table, unique-name pattern; `.planning/research/PITFALLS.md` Pitfall 10
  (unique name) and Pitfall 11 (schedule denormalisation, Phase 8)

### ADRs and records
- `docs/adr/0005-axon-server-licence-and-platform-token.md` — token optional (D-05 keeps it so)
- `docs/adr/0006-decision-record-capture.md` — capture decorator; storage left to Phase 3 (D-01..D-04)
- `docs/adr/0007-kotlin-ids-tags-and-serialization.md` — IDs, tags, Jackson
- `docs/adr/0010-test-levels-as-jvm-test-suites.md` — suites and their boundaries
- `docs/adr/0013-upstream-records-and-workaround-markers.md` — upstream record and marker rules
- `docs/upstream/0001-decision-capture-extension-point.md`, `docs/upstream/0003-remote-conflict-classification.md`,
  `docs/upstream/0004-tag-resolver-value-classes.md`, `docs/upstream/0005-target-entity-id-value-classes.md`

### Templates and quality gates
- `docs/templates/event-model-slice.md` — slice page template (to be fixed per D-36)
- `docs/templates/adr.md` — MADR 4 template for the new ADRs
- `qodana.yaml` — Qodana gate configuration (D-27)

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`, `DecisionRecord.kt`, `DecisionRecorder.kt`: capture
  is done; Phase 3 adds the recorder implementation (D-02) and the metadata reference (D-04).
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`: handling-side retry at `Int.MIN_VALUE + 10`, fixed 10 attempts
  and uncapped back-off today; D-33/D-34 make it configurable and jittered.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt`, `CommandServiceConfigurationEnhancer.kt`: tag resolution and the
  enhancer that registers decorators; the idempotency mechanism (D-10) registers here too.
- `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CapacityHarness.kt` (with `ArrivalBarrier`) and
  `CollectingDecisionRecorder.kt`: deterministic-conflict harness and recorder for tests; the harness is replaced by real
  slices.
- `backend/contracts/kernel`: `TypeId`, `TypedId`, `CourseId`, `StudentId`, `Tags`, `Rejection`, `RejectionCode`,
  `MessageNamespace`; test fixtures `TestIds`, `IdArbs`, `ClockedUuidV7Generator`.
- `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt`, `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt`: Phase 2 shapes to adapt
  (D-25, D-10, D-17).
- `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`: shared Jackson module for value classes.
- `tooling/architecture`: Konsist rules and `KotlinCodeView`; new rules from D-20, D-23, D-26, D-31 and D-06 go here.
- `tooling/test-support`: `AxonServerEnvironment`, `PostgresEnvironment`, `ContainerImages` (pinned images; the
  `mermaid-cli` image follows the same catalog pattern).

### Established Patterns
- Central decorators registered through one `ConfigurationEnhancer` bean; slices carry no cross-cutting code.
- Images pinned by tag and digest in the catalog, passed as task inputs; Renovate tracks them.
- Generated, committed artifacts with drift checks in `check` (same approach planned for `openapi.json`).
- Prose test names, suite suffixes (`*Test`, `*ComponentTest`, `*IntegrationTest`, `*ArchitectureTest`).

### Integration Points
- Axon Server DCB context `default` (compose and `AxonServerContainer`).
- `courses.test-suites` convention (Kover already per module); aggregation and thresholds are added at the root.
- CI `ci.yml` jobs `build` and `integration-test`; the Kover summary joins the job summary.
- `qodana.yaml` and `scripts/qodana.sh` for the plugin (D-27); `governance/governed-paths.txt` for new governed files.

</code_context>

<specifics>
## Specific Ideas

- The last-seat race must also make the absence of false conflicts visible: subscriptions to different courses and by
  different students must not conflict (narrow-boundary integration test).
- A rejected student's "why" (for example "the decision saw these 30 subscriptions up to position N") must stay
  answerable later from the record core plus the journal (D-02, D-06 item 5).
- Prose test names and Given/When/Then pages should be readable side by side as one business specification.

</specifics>

<deferred>
## Deferred Ideas

- **ROADMAP.md, Phase 3 SC3 wording** — update per D-08 when planning starts (author-approved).
- **Phase 5 discuss** — BFF behaviour without an `Idempotency-Key` header (400 or a server-generated key); mapping of
  `idempotency-key-reused` (422) and the overload error (503 with `Retry-After`).
- **Platform workspace housekeeping** — the 2026-11-26 probe and spike 004 left offline Axon Server nodes registered in
  the author's AxonIQ Platform workspace; deregister them in the console.
- **Phase 7** — actor in command and event metadata for the role switcher (D-24).
- **Phase 8** — `CourseRenamed` with old and new name and normalised-name fields and tags (D-21); schedule slot
  denormalisation decided there (D-22).
- **Phase 11** — explorer filtering of the diagnostics namespace and boundary reconstruction from the record core.

</deferred>

---

*Phase: 03-command-walking-skeleton*
*Context gathered: 2026-11-26*
