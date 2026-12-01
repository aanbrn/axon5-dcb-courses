---
phase: "3"
slug: "command-walking-skeleton"
status: verified
# threats_open = count of OPEN threats at or above workflow.security_block_on severity (the blocking gate)
threats_open: 0
asvs_level: 1
created: "2026-11-29"
---

# Phase 3 — Security

> Per-phase security contract: threat register, accepted risks, and audit trail.

---

## Trust Boundaries

| Boundary | Description | Data Crossing |
|----------|-------------|---------------|
| Caller → Axon Server → command service | Commands arrive over the Axon Server channel; results and errors return over it | Command payloads, idempotency keys, typed results and error descriptions |
| Command service → Axon Server event store (DCB context) | Decisions source and append events with criteria and append conditions | Domain events with tags, diagnostics `DecisionRecorded` events |
| Command service → actuator HTTP | Health probe for the container runtime | Health status only |
| Build and CI → third-party artefacts | Diagram renderer image and the Qodana Axon plugin run inside the build gates | Pinned by digest or checksum, governed paths |

---

## Threat Register

T-03-SC (package installs) is declared by every plan with the same mitigation and is listed once.

| Threat ID | Category | Component | Severity | Disposition | Mitigation | Status |
|-----------|----------|-----------|----------|-------------|------------|--------|
| T-03-01 | Tampering | `StudentName` input | medium | mitigate | Valid-by-construction value type: trimmed, 1..100 code points, no control characters; deserialisation goes through the validating constructor (Task 1 steps 4 and 7; property test in plan 03-02, JSON test in plan 03-03) | closed |
| T-03-02 | Spoofing | Client-generated student IDs | low | accept | IDs are TypeIDs validated by prefix and format (Phase 2 codec); a duplicate ID is a typed business rejection, never an overwrite | closed |
| T-03-03 | Tampering | Silent DCB mismatch through raw UUID tags | high | mitigate | `KotlinTagResolver` stays the resolver; the tracer test asserts the exact `student=<TypeID>` tag set on Axon Server | closed |
| T-03-32 | Tampering | Idempotency key text in a non-canonical form (upper case, braces) yielding two tags for one key | medium | mitigate | `IdempotencyKey.parse` accepts only the canonical lower-case UUID text; round-trip property test; plan 03-13 parses every key through it | closed |
| T-03-33 | Tampering | A test fixture wired differently from production, so decision tests prove another system | medium | mitigate | `CommandServiceFixture.create` builds on `CommandServiceConfigurationEnhancer` and `registerCommandSlices`; the component test of plan 03-10 proves Spring discovers the same classes | closed |
| T-03-07 | Tampering | Name uniqueness bypass through Unicode or case variants | high | mitigate | One kernel normalisation function (NFKC, whitespace collapse, `Locale.ROOT` lower case) used by the decision and the tag of plan 03-08; property tests; exact tag matching on the server (RESEARCH Tag Limits) | closed |
| T-03-08 | Tampering | Control characters or oversized names in events and logs | medium | mitigate | `CourseName` rejects control characters and more than 100 code points; capacity bounded 1..1000; JSON goes through the validating constructors | closed |
| T-03-34 | Repudiation | A record that misstates what a decision knew (wrong or missing knowledge marker) | medium | mitigate | Lowest-marker fold with the semantics of `DefaultEventStoreTransaction.updateAppendPosition`; tests for one and two source calls and for a decision that appended nothing; reconstruction from the | closed |
| T-03-09 | Denial of Service | Retry amplification under contention (self-DoS) | high | mitigate | Bounded retries, capped full-jitter back-off, typed overload on exhaustion; property test of the delay bound; 40-way and tiny-bound proofs in plan 03-17 | closed |
| T-03-10 | Information Disclosure | Store exception text in errors returned to callers | medium | mitigate | `CommandOverloadedException` message and details carry the attempt count and a code only; the store exception stays the local cause | closed |
| T-03-20 | Tampering | Floating or substituted renderer image | medium | mitigate | Tag plus digest in the catalog, checked by `checkImageReferences`, tracked by Renovate; the stamp records the image reference and `checkDiagrams` compares it with the catalog | closed |
| T-03-21 | Tampering | Hand-edited SVG diverging from its reviewed source | low | mitigate | SVG content hash in the stamp; `checkDiagrams` fails on any edit | closed |
| T-03-04 | Information Disclosure | `DecisionRecorded` payload and publisher logs | medium | mitigate | Record core only: no payloads, no sourced events, no names; failure reduced to its type; acceptance gate greps the event for payload fields | closed |
| T-03-05 | Denial of Service | Unbounded diagnostics queue or a slow store blocking commands | medium | mitigate | Bounded `ArrayBlockingQueue`, `offer` never blocks, drops counted, one worker, batch publish, bounded shutdown drain | closed |
| T-03-06 | Tampering | A diagnostics event widening a domain boundary | high | mitigate | Only tag `decision`, distinct namespace, `publish(null, …)` so no idempotency tag and no capture; isolation test sources by a student criterion; Konsist namespace rule | closed |
| T-03-35 | Tampering | A duplicate course through a decision whose boundary misses the ID or the name criterion | high | mitigate | Criteria on both tags restricted to `CourseCreated`, asserted by containment; precedence and variant-name tests; concurrency proof on Axon Server in plan 03-11 | closed |
| T-03-36 | Repudiation | A page example that claims behaviour no test proves | low | mitigate | Each example names its proving test on a `Test:` line; plan 03-23 resolves the names against the test sources | closed |
| T-03-11 | Information Disclosure | Actuator endpoints | medium | mitigate | `management.endpoints.web.exposure.include: health` only; component test asserts `/actuator/env` is 404 | closed |
| T-03-12 | Tampering | Converter collision silently storing raw UUIDs | high | mitigate | One converter in Spring, `CoursesJsonModule` as a module bean, component test asserts the TypeID text in a stored payload and a single `GeneralConverter` | closed |
| T-03-37 | Tampering | A test-only append barrier reaching production wiring and stalling appends | medium | mitigate | `AppendBarrier` lives in the `testFixtures` source set, which production sources cannot see, and only `CommandServiceTestApplication` registers it when a test passes a barrier | closed |
| T-03-13 | Tampering | Capacity or limit bypass by a decision whose boundary misses an event type | high | mitigate | Criteria restricted to exactly the folded types, tested by criteria containment and by the freed-seat and limit cases; concurrency proof on Axon Server for the capacity in plan 03-17 and for the per-student limit in quick task 261130-w50 (`SubscribeRaceIntegrationTest`: one student races for four courses, three `Subscribed`, one `student-course-limit-reached`, every conflict on the student axis) | closed |
| T-03-14 | Elevation of Privilege | Unsubscribing another student | low | accept | v1 has no authentication (AUTH-01 is v2); the role switcher of Phase 7 is not an access control | closed |
| T-03-15 | Tampering | Replay of a key with an altered payload | high | mitigate | Fingerprint stored in event metadata and compared on resend; mismatch is `idempotency-key-reused`; property test on fingerprints | closed |
| T-03-16 | Spoofing | Key guessing or collision across callers | low | accept | UUIDv7 keys from `UuidGenerator.unguessable()`, whose 74 random bits are drawn fresh from a SecureRandom for every key (ADR-0025); global scope in v1 documented in `IdempotencyKey` KDoc; a user-scoped second tag later (D-11) | closed |
| T-03-17 | Tampering | Duplicate state change through a race of the same key | high | mitigate | Key criterion sourced in the same unit of work joins the append condition, so the second append conflicts and its retry finds the first; Axon Server proof in plan 03-18 | closed |
| T-03-19 | Tampering | Stale cached architecture results after editing a file a rule reads | medium | mitigate | Every read path declared as an input of `architectureTest` | closed |
| T-03-38 | Tampering | An event schema change that makes stored facts unreadable | medium | mitigate | Golden JSON per class and version deserialised by `GoldenEventJsonTest`; `GoldenFileArchitectureTest` requires a file per version; a new version adds a file and never regenerates an old one | closed |
| T-03-18 | Tampering | A domain event gaining the `decision` tag, or a diagnostics event gaining a domain tag | high | mitigate | `DiagnosticsIsolationArchitectureTest` and `EventTagsTest` fail the build | closed |
| T-03-39 | Repudiation | A fact whose deciding command and attempt cannot be traced | medium | mitigate | `DecisionReferenceProvider` stamps `commandId` and `attempt` on every event appended in a command; `DecisionReferenceTest` covers first and retried attempts; plan 03-18 reads them back from Axon Server | closed |
| T-03-22 | Denial of Service | Retry storms under a 40-way race | high | mitigate | Race asserts zero exceptions at the default bound; overload test asserts typed failures only at a tiny bound; maximum attempt recorded | closed |
| T-03-23 | Tampering | Duplicate facts from racing duplicates of a key or client ID | high | mitigate | Idempotency races assert exactly one event; the key criterion is part of the append condition (plan 03-13) | closed |
| T-03-40 | Repudiation | A boundary or rejection table that differs from the decision model it describes | low | mitigate | Boundary rows copied from the `@EventCriteriaBuilder` of each slice and codes from its `*Rejection` object; examples name their proving tests, resolved by the rule of plan 03-23 | closed |
| T-03-25 | Information Disclosure | ADR-0020 probe evidence (Platform token, workspace data) | low | mitigate | Quote only the public probe outputs recorded in CONTEXT.md (`maxContexts`, error code); never a token, workspace ID or node name; gitleaks runs in CI | closed |
| T-03-26 | Tampering | Silent weakening of coverage thresholds or exclusions | medium | mitigate | Convention and tier code are governed paths (author confirmation at merge, governance workflow label); exclusions only by package or class in one place | closed |
| T-03-27 | Information Disclosure | Coverage data sent to a third party | low | mitigate | No coverage SaaS (TEST-17 approval gate); report stays a GitHub artifact and job summary; actions stay SHA-pinned | closed |
| T-03-41 | Repudiation | A rejection code documented as a rule without a proving test | low | mitigate | The page lists the tests that reference each constant; a code that no test references fails `CatalogueArchitectureTest` | closed |
| T-03-24 | Repudiation | Documentation that claims behaviour no test proves | low | mitigate | Every example names a test; the page rule resolves the names against test sources | closed |
| T-03-28 | Repudiation | A catalogue that claims coverage no test provides | low | mitigate | Pages are generated from tags and references only; drift check in `check`; unknown IDs fail | closed |
| T-03-29 | Tampering | Plugin artefact and gate configuration | high | mitigate | ADR-0018 and the governed pin: the checksum is verified before the mount, a mismatch fails closed, a bump needs the governance label, and `checkQodanaProfile` rejects an Axon entry point | closed |
| T-03-42 | Tampering | ADR-0020 to ADR-0024 (recorded decisions), plan 03-26 | low | mitigate | One Context subsection and one More Information note per ADR; front matter `status` and `date` unchanged (verified: no `status:`/`date:` line in the diff since `776d5bc`) | closed |
| T-03-43 | Information Disclosure | ADR and template prose, plan 03-26 | low | mitigate | No person names or private data; Vale and typos run on every edited file in the pre-commit hook and the CI Lint job | closed |
| T-03-44 | Spoofing | `IdempotencyKey.random()` on UUIDv7 (key timestamp visible) | low | mitigate | `unguessable()` draws 74 fresh SecureRandom bits per key through `Generators.timeBasedEpochRandomGenerator()` in `Version7UuidGenerator`; T-03-16 and AR-03-03 rest on it | closed |
| T-03-51 | Tampering | `UuidGenerator` selection through `ServiceLoader` | low | mitigate | More than one registration fails with `IllegalStateException` on every access (`check(variants.size <= 1)` in `UuidGenerator.select`); `UuidGeneratorTest` covers it | closed |
| T-03-47 | Denial of Service | Shared, locked JUG generators for IDs, keys and every Axon message | low | accept | Generation takes microseconds under the lock; see AR-03-04 | closed |
| T-03-45 | Tampering | `ServiceLoader` registration of `IdentifierFactory` | low | mitigate | `UuidGeneratorIdentifierFactoryTest` asserts exactly one registration and that `getInstance()` is the project factory; `CommandServiceComponentTest` checks the same in the Spring context | closed |
| T-03-46 | Information Disclosure | Time-ordered message identifiers are predictable within one JVM | low | accept | Message identifiers are no secret; see AR-03-05 | closed |
| T-03-50 | Tampering | Backend production sources: a reintroduced JDK v4 call, a second generator, a second `IdentifierFactory` | low | mitigate | `IdentifierArchitectureTest` (7 tests) fails the build on each | closed |
| T-03-48 | Repudiation | T-03-16 and AR-03-03 (accepted key-guessing risk) | low | mitigate | Rationale rewritten on the UUIDv7 basis (`UuidGenerator.unguessable()`, ADR-0025) with a dated rationale update, plan 03-29 | closed |
| T-03-49 | Elevation of Privilege | A later service JVM without the factory falls back to Axon's v4 default unnoticed | low | mitigate | The IDEM-04 row of the ROADMAP Cross-Cutting Conventions obliges the phase that adds a service JVM to move the factory into a shared module and check the `ServiceLoader` lookups; ADR-0025 records it | closed |
| T-03-52 | Tampering | ADR-0022 (recorded decision), plan 03-30 | low | mitigate | `scripts/adr/shape-check.sh` against base `2fa353d`: front matter, title, the rest of the Context under `### In this project` and every section from Decision Drivers on unchanged; passed for ADR-0022 | closed |
| T-03-53 | Elevation of privilege | reader and judge agents (`claude -p`) | low | mitigate | `scripts/adr/reader-test.sh` runs every agent with `--tools ""`, `--safe-mode` and `--no-session-persistence` from its output directory; `test-reader-test.sh` asserts these flags and that the judge never sees the subsection | closed |
| T-03-54 | Information disclosure | reader-test prompts | low | accept | See AR-03-06 | closed |
| T-03-55 | Repudiation | reader-test verdicts, plan 03-30 | low | mitigate | 03-30-SUMMARY.md records every round's compact verdict, the one-reader reports and a passing retelling | closed |
| T-03-56 | Tampering | ADR-0020, ADR-0023, ADR-0026 (recorded decisions), plan 03-32 | low | mitigate | Shape check against `2fa353d` passed for all three and, in the set-wide check, for all six ADRs | closed |
| T-03-57 | Elevation of privilege | reader and judge agents, plan 03-32 | low | mitigate | Same unchanged script as T-03-53 (`cmp` against the plan 03-30 blocks passed) | closed |
| T-03-58 | Repudiation | reader-test verdicts, plan 03-32 | low | mitigate | 03-32-SUMMARY.md records the verdicts of every round, including the two halted ADR-0023 attempts | closed |
| T-03-59 | Tampering | `scripts/adr/` (the standing DOC-03 gate) | low | mitigate | Byte-for-byte `cmp` against the plan 03-30 blocks in plans 03-30 to 03-32; the shell tests run in the required lint job | closed |
| T-03-60 | Tampering | ADR-0021, ADR-0024 (recorded decisions), plan 03-31 | low | mitigate | Shape check against `2fa353d` passed for both | closed |
| T-03-61 | Tampering | `docs/templates/adr.md` and the ROADMAP DOC-03 row (the standing rule) | low | mitigate | Plan 03-31 Task 1 acceptance criteria require the reader, room, placement, boundary and both script paths, and forbid the old sentence cap and any plan id; all passed | closed |
| T-03-62 | Elevation of privilege | reader and judge agents, plan 03-31 | low | mitigate | Same unchanged script as T-03-53 | closed |
| T-03-63 | Repudiation | reader-test verdicts, plan 03-31 | low | mitigate | 03-31-SUMMARY.md records the verdicts of every round per ADR | closed |
| T-03-64 | Tampering | `scripts/adr/test-reader-test.sh`, `scripts/adr/test-shape-check.sh` | low | mitigate | Byte-for-byte comparison with their plan blocks; 51 and 58 cases pass, and weakened copies of the scripts fail at least one case | closed |
| T-03-SC | Tampering | npm/pip/cargo installs (all 32 plans) | high | mitigate | No package-manager install in the phase; new catalog entries are BOM-managed without versions; third-party binaries are digest- or checksum-pinned | closed |

*Status: open · closed · open — below high threshold (non-blocking)*
*Severity: critical > high > medium > low — only open threats at or above workflow.security_block_on count toward threats_open*
*Disposition: mitigate (implementation required) · accept (documented risk) · transfer (third-party)*

### Resolved Findings (quick task 261129-ezd)

- **T-03-10.** The overload's message and details are clean, but `ConflictRetry` keeps the store failure as the cause, and the Axon Server connector 5.4.2 sends each cause's message across the hop (`ExceptionConverter.convertToErrorMessage` → `ErrorMessage.details`, rebuilt by `ExceptionFactory` as `AxonServerRemoteCommandHandlingException`). Axon Server's conflict text therefore reaches the caller. `OverloadIntegrationTest` checks only the exception class. Closed by quick task 261129-ezd (commit 66a6479): `CommandOverloadedException` now extends `HandlerExecutionException` with no cause (UP-0018: `CommandExecutionException` requires a non-null cause), the store failure is logged locally, and `OverloadIntegrationTest` asserts on a real Axon Server that the remote message and every exception description end with the overload message, carry no store text, and that the failure is transient (it was sent as non-transient AXONIQ-4005 before). `ConflictRetryTest` asserts the null cause.
- **T-03-33.** The fixture builds on the production enhancer and slice registrations, but `CommandServiceComponentTest` sends only `RegisterStudent` and `CreateCourse` through the Spring wiring; subscribe and unsubscribe never run through it. Closed by quick task 261129-ezd (commit cd83045): `CommandServiceComponentTest` sends `SubscribeStudent` and `UnsubscribeStudent` through the Spring `CommandGateway`, and the typed rejection on the second send shows the Spring path sources earlier events by the same criteria and tags.

### Rationale update (plan 03-29, UAT gap G-03-114)

T-03-16 and AR-03-03 rested on random UUID v4 keys. Plan 03-27 moved the keys onto the kernel's `UuidGenerator`, so a key is now a UUIDv7 whose 74 random bits come fresh from a SecureRandom through `unguessable()`, and the risk stays accepted on that basis (ADR-0025). Plans 03-26 to 03-29 registered T-03-42 to T-03-51 in their own threat models for the next security audit; this register lists none of them yet.

### Evidence added (quick task 261130-w50, UAT test 122)

- **T-03-13.** The phase verifier (`03-VERIFICATION.md`, truth 8, `behavior_unverified`) found that plan 03-17 proved only the capacity half of the concurrency promise. Every concurrent subscription in the integration suite used a distinct student, so no test contended the student axis. Closed by quick task 261130-w50 (commit 3aa5fa0): `SubscribeRaceIntegrationTest` races one registered student over four courses with free seats on a real Axon Server and holds all four first appends at an `ArrivalBarrier`. It asserts three `Subscribed`, one `student-course-limit-reached`, no exception, three stored `StudentSubscribed` events for the student, one commit and three conflicts in the first round, and behind every conflict a `StudentSubscribed` of the same student for another course. With the student-axis criterion temporarily restricted to `StudentRegistered`, a change that was never committed, the test failed with four subscriptions.

### Threat Flags

- **03-07, information disclosure in `DecisionRecordPublisher`.** Maps to T-03-04. Resolved by ADR-0020 (accepted 2026-11-27): the normalised course name in criteria and tags is catalogue data, not personal data, and is not redacted; a later phase that puts personal data into a tag value must redact it before it reaches a record. Today only TypeIDs, the idempotency UUID, the normalised course name and the command ID are tag values.

---

## Accepted Risks Log

| Risk ID | Threat Ref | Rationale | Accepted By | Date |
|---------|------------|-----------|-------------|------|
| AR-03-01 | T-03-02 | Client-generated student IDs are TypeIDs validated by prefix and format (Phase 2 codec, `TypedId`), deserialised through `parse`; a duplicate ID is a typed business rejection that appends nothing (`RegisterStudentIntegrationTest`) | Plan 03-01 threat model | 2026-11-29 |
| AR-03-02 | T-03-14 | v1 has no authentication (AUTH-01 is a v2 requirement); the Phase 7 role switcher is not an access control | Plan 03-12 threat model | 2026-11-29 |
| AR-03-03 | T-03-16 | Idempotency keys are UUIDv7 from `UuidGenerator.unguessable()` with global scope in v1 (ADR-0025), documented in the `IdempotencyKey` KDoc. The millisecond timestamp in a key is not secret, so guessing another caller's key still means guessing 74 random bits, which are drawn fresh from a SecureRandom for every key. A user-scoped second tag comes later (D-11) | Plan 03-13 threat model; rationale updated by plan 03-29 (G-03-114) | 2026-11-30 |
| AR-03-04 | T-03-47 | `Version7UuidGenerator.timeOrdered()` runs under one lock and `unguessable()` draws from one shared SecureRandom for the whole JVM; a generation takes microseconds, far below the cost of an Axon Server round trip, so contention cannot throttle commands in v1 | Plan 03-27 threat model | 2026-11-30 |
| AR-03-05 | T-03-46 | Axon message identifiers are time-ordered UUIDv7 and so predictable within one JVM; no API authorises by a message identifier, and decision records are diagnostics (ADR-0020) | Plan 03-28 threat model | 2026-11-30 |
| AR-03-06 | T-03-54 | The reader-test prompts carry only an ADR subsection, which is public repository text, and fixed instructions that name no person and no private data; they go to the Claude service the author already uses for this repository | Plans 03-30 to 03-32 threat models | 2026-12-01 |

*Accepted risks do not resurface in future audit runs.*

---

## Security Audit Trail

| Audit Date | Threats Total | Closed | Open | Run By |
|------------|---------------|--------|------|--------|
| 2026-11-29 | 64 | 62 | 2 (medium, non-blocking) | gsd-security-auditor (ASVS 1, block_on high) |
| 2026-11-29 | 64 | 64 | 0 | orchestrator re-check after quick task 261129-ezd (ASVS 1, L1 evidence) |
| 2026-11-30 | 74 | 74 | 0 | orchestrator L1 check of the gap-closure plans 03-26 to 03-29 (ASVS 1, block_on high; T-03-42 to T-03-51 added) |
| 2026-12-01 | 87 | 87 | 0 | orchestrator L1 check of the gap-closure plans 03-30 to 03-32 (ASVS 1, block_on high; T-03-52 to T-03-64 added) |

---

## Sign-Off

- [x] All threats have a disposition (mitigate / accept / transfer)
- [x] Accepted risks documented in Accepted Risks Log
- [x] `threats_open: 0` confirmed
- [x] `status: verified` set in frontmatter

**Approval:** verified 2026-11-30

## Security Audit 2026-11-29

| Metric | Count |
|---|---|
| Threats found | 64 |
| Closed | 64 |
| Open | 0 |

## Security Audit 2026-11-30

| Metric | Count |
|---|---|
| Threats found | 74 |
| Closed | 74 |
| Open | 0 |

## Security Audit 2026-12-01

| Metric | Count |
|---|---|
| Threats found | 87 |
| Closed | 87 |
| Open | 0 |
