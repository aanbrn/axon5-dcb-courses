---
phase: 03-command-walking-skeleton
verified: 2026-11-30T09:20:00Z
status: human_needed
score: 14/15 must-haves verified
covered_files: [".planning/phases/03-command-walking-skeleton/03-01-PLAN.md",".planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-02-PLAN.md",".planning/phases/03-command-walking-skeleton/03-02-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-03-PLAN.md",".planning/phases/03-command-walking-skeleton/03-03-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-04-PLAN.md",".planning/phases/03-command-walking-skeleton/03-04-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-05-PLAN.md",".planning/phases/03-command-walking-skeleton/03-05-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-06-PLAN.md",".planning/phases/03-command-walking-skeleton/03-06-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-07-PLAN.md",".planning/phases/03-command-walking-skeleton/03-07-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-08-PLAN.md",".planning/phases/03-command-walking-skeleton/03-08-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-09-PLAN.md",".planning/phases/03-command-walking-skeleton/03-09-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-10-PLAN.md",".planning/phases/03-command-walking-skeleton/03-10-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-11-PLAN.md",".planning/phases/03-command-walking-skeleton/03-11-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-12-PLAN.md",".planning/phases/03-command-walking-skeleton/03-12-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-13-PLAN.md",".planning/phases/03-command-walking-skeleton/03-13-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-14-PLAN.md",".planning/phases/03-command-walking-skeleton/03-14-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-15-PLAN.md",".planning/phases/03-command-walking-skeleton/03-15-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-16-PLAN.md",".planning/phases/03-command-walking-skeleton/03-16-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-17-PLAN.md",".planning/phases/03-command-walking-skeleton/03-17-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-18-PLAN.md",".planning/phases/03-command-walking-skeleton/03-18-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-19-PLAN.md",".planning/phases/03-command-walking-skeleton/03-19-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-20-PLAN.md",".planning/phases/03-command-walking-skeleton/03-20-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-21-PLAN.md",".planning/phases/03-command-walking-skeleton/03-21-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-22-PLAN.md",".planning/phases/03-command-walking-skeleton/03-22-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-23-PLAN.md",".planning/phases/03-command-walking-skeleton/03-23-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-24-PLAN.md",".planning/phases/03-command-walking-skeleton/03-24-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-25-PLAN.md",".planning/phases/03-command-walking-skeleton/03-25-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-26-PLAN.md",".planning/phases/03-command-walking-skeleton/03-26-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-27-PLAN.md",".planning/phases/03-command-walking-skeleton/03-27-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-28-PLAN.md",".planning/phases/03-command-walking-skeleton/03-28-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-29-PLAN.md",".planning/phases/03-command-walking-skeleton/03-29-SUMMARY.md","backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt","backend/command-service/src/main/resources/META-INF/services/org.axonframework.common.IdentifierFactory","backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt","backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt","backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt","backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt","docs/adr/0020-decision-records-as-diagnostic-events.md","docs/adr/0021-idempotency-keys-inside-the-decision.md","docs/adr/0022-valid-by-construction-command-values.md","docs/adr/0023-event-catalogue-and-versioning.md","docs/adr/0024-bounded-conflict-retry-and-typed-overload.md","docs/adr/0025-uuidv7-identifiers-from-one-generator.md","docs/templates/adr.md","tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"]
covered_digest: "v4:sha256:a97d12a664f3f9da41aa71c78039c9dc6ed8ae1097bd253cc389f56ddb517aee"
behavior_unverified: 1
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 5/5
  gaps_closed:
    - "G-03-20: ADR-0020..ADR-0024 carry a `Coming from aggregates` bridge, with the template guidance and the DOC-03 ROADMAP clause as recurrence guard (plan 03-26)"
    - "G-03-114: one UUIDv7 source (`UuidGenerator`) for entity IDs, idempotency keys and Axon message identifiers, with the ADR-0025 record (plans 03-27, 03-28, 03-29)"
  gaps_remaining: []
  regressions: []
advisory:
  - finding: "WR-02 (03-REVIEW.md, open): `IdentifierArchitectureTest` patterns miss `UUID::randomUUID` (method reference), `kotlin.uuid.Uuid.random()` / `generateV4()` and a fully qualified JUG use. The three rules named in the 03-28 truth hold as written, and a grep over every backend, tooling and build-logic production source finds no bypass today."
    category: other
    reason: "The guard is weaker than ADR-0025 and the rule KDoc read. Widen the regexes and add probe cases; no current violation exists, so it blocks nothing."
    evidence_status: "grep over production sources: no violation"
  - finding: "IN-05 of the previous report (normalised course name unbounded as a tag value, U+FDFA expands to 18 code points under NFKC) is still unresolved. The id IN-05 was reused by a different finding in 03-REVIEW.md, so the disposition file no longer tracks it. No test creates a course with a maximal expanding name on Axon Server."
    category: other
    reason: "Not confirmed as a defect and outside every success criterion, but it touches SC1 ('never as technical errors'). Resolve with a test on Axon Server or a bound on the normalised length, and give it an id that is tracked."
    evidence_status: "none provided"
  - finding: "IN-01 to IN-04 and IN-05 (generality of the ServiceLoader selection) of 03-REVIEW.md: documentation drift (ADR-0025 calls `unguessable()` lock-free), a KDoc that states the opposite call order from the code, a UUIDv7 assertion helper copied four times, and small reliability gaps in `CommandServiceComponentTest`."
    category: other
    reason: "Info level, recorded as open by the author; none touches a must-have."
    evidence_status: "03-REVIEW.md"
behavior_unverified_items:
  - truth: "`Version7UuidGenerator.timeOrdered()` increases strictly within the process (03-27 must-have, `UuidGenerator.timeOrdered` KDoc: 'sorts after every UUID this operation returned before')"
    test: "Make the wall clock step backwards between two `timeOrdered()` draws (the generator can be built over a `UUIDClock`), or draw from eight threads and assert the global order of all results."
    expected: "Every UUID sorts after every UUID drawn before it, in the process, including across a backwards clock step."
    why_human: "The lock fixes the thread race, and the per-thread order test is green, but no test asserts global order across threads or injects a regressing clock. I read JUG 5.2.0 `TimeBasedEpochGenerator.construct`: it counts only when the timestamp equals the last one, and for an older timestamp it overwrites the last timestamp, draws fresh entropy and returns a UUID that sorts before earlier ones. So the stated invariant fails on a backwards clock step (review finding WR-01, open). Uniqueness and every DCB invariant are unaffected; only the ordering promise of the KDoc, the ADR and 03-27 is."
human_verification:
  - test: "Decide on WR-01 (clock regression in `Version7UuidGenerator.timeOrdered()`): fix it (keep the last issued millisecond under the existing lock and feed `max(now, last)` to `construct`, plus a regressing-clock test and a global-order test) or narrow the contract wording in `UuidGenerator`, `Version7UuidGenerator`, ADR-0025 and 03-27"
    expected: "The ordering promise and the code agree."
    why_human: "Behavior-unverified truth; the choice between a small fix and a weaker promise is the author's. Recommended before phase completion because the violation is confirmed from the JUG source."
  - test: "UAT test 20 re-check: read the five `### Coming from aggregates` subsections (ADR-0020 to ADR-0024) as a reader who knows aggregates"
    expected: "Each explains what the aggregate habit is, why it fails here, and what DCB does. Verifier reading: all five do (four sentences each; set validation through lookup table, registry aggregate or reservation saga in ADR-0022; processed-keys set or dedup table in ADR-0021; stream-version versus criteria conflict in ADR-0024; one stream per aggregate versus one fact with several tags in ADR-0023; knowledge marker versus sequence number in ADR-0020)."
    why_human: "The plan 03-26 `<human-check>` and the original UAT gap are an editorial judgment that Vale, typos, Prettier and `checkAdrs` cannot make."
  - test: "Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names"
    expected: "Accept that `DecisionRecorded` holds types, tags, criteria, markers and codes only. Verifier verdict (non-authoritative, LLM judgment): PASS. The event has no payload field, the publisher logs batch size and failure type only, and student names never appear. One tension for the author: for `CreateCourse` the criteria strings and the appended-event tags carry `course-name=<normalised course name>`, a transformed user-entered name. The prohibition's second clause allows tags and criteria. (The author ruled PASS on this in UAT test 2.)"
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened"
    expected: "Verifier verdict (non-authoritative): PASS. The barrier-driven tests assert zero exceptions and exact counts, use the default retry bound, and never purge the store. I re-ran all ten integration classes on this run (29 tests, 0 failures)."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains"
    expected: "Verifier verdict (non-authoritative): PASS. `EventModelPageArchitectureTest` is green and fails when a page names a test that does not exist. It proves test names exist, not that every prose sentence matches the test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue"
    expected: "Verifier verdict (non-authoritative): PASS on a spot check. The new IDEM-04 tags sit on `Version7UuidGeneratorTest`, `UuidGeneratorTest`, `UuidGeneratorIdentifierFactoryTest` and `IdempotencyKeyTest`, which do prove the generator and factory clauses of IDEM-04. Not every tag was read against its test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing"
    expected: "Verifier verdict (non-authoritative): PASS. `checkCoverageTiers` and `koverVerify` are green on this run; thresholds are unchanged (95/90 high tier, 80/70 whole backend) and the gap-closure plans added no exclusion."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended. Whether the tests assert behaviour and do not only execute lines is a judgment."
---

# Phase 3: Command Walking Skeleton Verification Report

**Phase Goal:** The command service enforces the core multi-entity invariants (unique course name, course capacity, per-student course limit) through DCB decisions, proven under real concurrency. Decision records and idempotency are built in from the very first event.
**Verified:** 2026-11-30
**Status:** human_needed
**Re-verification:** Yes, after UAT gap closure (G-03-20, G-03-114; plans 03-26 to 03-29). The whole phase was re-checked, not only the gap-closure must-haves.

The phase goal is achieved and the gap closure is real. The five roadmap success criteria still hold on HEAD: I re-ran the full Axon Server integration suite on this run (10 classes, 29 tests, 0 failures, 0 errors), plus the kernel, command-service unit, component and architecture suites. The gap-closure code exists, is wired and is covered by tests I ran. There are no blockers. The status is `human_needed` for two reasons: one gap-closure truth, the strict ordering of `timeOrdered()`, is behaviour-unverified and I confirmed from the JUG source that it breaks on a backwards clock step (WR-01), and the judgment-tier prohibitions and the UAT-20 editorial check remain human items.

## Goal Achievement

### Observable Truths

Roadmap success criteria (the contract) first, then the must-haves of the four gap-closure plans.

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | SC1: commands register students, create courses (client-generated TypeIDs), subscribe and unsubscribe; duplicate normalised names, full courses, duplicate subscriptions, the 3-course limit and unknown students or courses are rejected as typed results with stable codes, never technical errors | ✓ VERIFIED | Unchanged since the previous verification except the identifier source. Slices and handlers read again; unit suite 181 tests (176 before plus 5 for the factory), 0 failed, rerun on this run. `CommandServiceIntegrationTest` (4 tests) and `RegisterStudentIntegrationTest` (3) green on Axon Server. |
| 2 | SC2: a real-Axon-Server race for the last seats ends with exactly `capacity` subscriptions, zero infrastructure errors; conflicts retried within a bounded policy | ✓ VERIFIED | `SubscribeRaceIntegrationTest` (1 test) and `OverloadIntegrationTest` (1) green on my `--rerun` of the whole integration suite on Docker Axon Server. The retry code changed only by an UPSTREAM comment line since the previous verification. |
| 3 | SC3: a re-sent keyed command returns the original outcome and appends nothing; a rejected command is decided afresh | ✓ VERIFIED | `IdempotencyIntegrationTest` (5 tests) green on this run. `IdempotencyKey.random()` now takes `UuidGenerator.instance.unguessable()`; `parse` is version-agnostic, so existing keys of any UUID version still match. |
| 4 | SC4: every appended event carries its tags and its decision record; tag reflection test; narrow-boundary tests | ✓ VERIFIED | `DecisionRecordIntegrationTest` (5), `DecisionCaptureIntegrationTest` (2), `NarrowBoundariesIntegrationTest` (2), `ConditionalAppendIntegrationTest` (2), `AxonServerSerializationIntegrationTest` (4) green. `EventTagsTest` inside the 118 architecture/43 tooling tests green. |
| 5 | SC5: prose tests with rule tags, architecture tests, Kover high threshold, Event Modeling per slice | ✓ VERIFIED | Architecture suite 118 tests (111 before plus 7 `IdentifierArchitectureTest`), 0 failed. `checkAdrs checkDiagrams spotlessCheck checkCoverageTiers koverVerify` all succeed on this run. `docs/catalogues/business-rules.md` equals the generated page (drift test in the architecture suite is green). |
| 6 | G-03-20 (03-26): ADR-0020 to ADR-0024 each end Context with `### Coming from aggregates` (3 to 5 sentences: aggregate practice, why worse, what DCB does) carrying the five per-ADR contrasts, with no decision changed (status `accepted` and date `2026-11-27` kept, no Considered Option names aggregates, dated no-decision-changed note in More Information) | ✓ VERIFIED | Read each subsection: all five exist, four sentences each, and carry exactly the contrasts the plan names (ADR-0020 knowledge marker vs sequence number, tag vs stream; ADR-0021 processed-keys set / dedup table; ADR-0022 lookup table, registry aggregate, reservation saga; ADR-0023 one stream per aggregate vs multi-tag fact; ADR-0024 stream-version vs criteria conflict). `status`/`date` unchanged; 0 mentions of aggregates inside any `## Considered Options`; each More Information ends with the dated note pointing to DOC-07 and DOC-08 (ADR-0020 and ADR-0021 carry the ADR-0025 note after it). Whether they explain it well is the human item below. |
| 7 | G-03-20 recurrence guard (03-26): `docs/templates/adr.md` tells later ADR authors to add the subsection when a decision departs from aggregate practice; the DOC-03 ROADMAP row carries the content clause | ✓ VERIFIED | `docs/templates/adr.md:29-33,46-48` holds the guidance and the heading; `.planning/ROADMAP.md` DOC-03 cross-cutting row (line 384) carries the clause. |
| 8 | G-03-114 one source (03-27): `TypedIdCompanion.random()` takes `UuidGenerator.instance.timeOrdered()`, `IdempotencyKey.random()` takes `UuidGenerator.instance.unguessable()`, and no other production source of the kernel, command service, tooling or build-logic generates a UUID | ✓ VERIFIED | `TypedId.kt:46`, `IdempotencyKey.kt:36`. Grep for `randomUUID`, `Uuid.random`, `randomBasedGenerator`, `nameUUIDFromBytes`, `com.fasterxml.uuid`, `UUID::` over all production sources: only the JUG import in `Version7UuidGenerator.kt`; `RegisterStudentSlice` uses `UUID::class` as a type only. The old private JUG generator in `TypedId.kt` is gone. |
| 9 | 03-27: `Version7UuidGenerator` returns RFC 9562 version 7 UUIDs with the IETF variant from both operations; `unguessable()` draws its 74 random bits fresh from a SecureRandom on every call | ✓ VERIFIED | `Version7UuidGenerator.kt` uses `Generators.timeBasedEpochGenerator()` and `Generators.timeBasedEpochRandomGenerator()`. `Version7UuidGeneratorTest` (6 tests) asserts version, variant, timestamp window, counter steps for `timeOrdered` and none for `unguessable`, 100 000 distinct draws across 8 threads. Kernel suite 97 tests, 0 failed, rerun. |
| 10 | 03-27: `timeOrdered()` increases strictly within the process | ⚠️ PRESENT_BEHAVIOR_UNVERIFIED | Present and wired (a lock of its own around clock read and count). The test asserts order per thread only, and no test asserts global order or a regressing clock. JUG 5.2.0 `construct()` returns an older-timestamp UUID after a backwards clock step (source read, WR-01 open). Holds on a monotonic clock; the unconditional wording of the contract does not. Human item 1. |
| 11 | 03-27: `UuidGenerator.instance` is selected once through `ServiceLoader`: none registered selects the default, one replaces it, more than one fails and names them; the kernel registers none and imports no Axon package | ✓ VERIFIED | `UuidGenerator.kt` (`by lazy`, `select`, `check(variants.size <= 1)` naming the classes). `UuidGeneratorTest` (4 tests) covers default, one variant, two variants with both names, kernel registers none. No `org.axonframework` import in the kernel main source set. The real registration path of `instance` is untested (IN-05 of the review, info). |
| 12 | G-03-114 Axon half (03-28): every identifier Axon takes from `IdentifierFactory` in a command-service JVM is a UUIDv7 from the kernel generator (command id as `decision=<commandId>` tag and `commandId` metadata, domain event ids, `DecisionRecorded` ids); exactly one `IdentifierFactory` and no `UuidGenerator` variant on the classpath, proven by tagged unit tests | ✓ VERIFIED | `UuidGeneratorIdentifierFactory` returns `UuidGenerator.instance.timeOrdered().toString()`; `META-INF/services/org.axonframework.common.IdentifierFactory` names it (only registration in the repo). `UuidGeneratorIdentifierFactoryTest` (5) asserts exactly one `ServiceLoader` registration and that `IdentifierFactory.getInstance()` resolves to it, no `UuidGenerator` variant, canonical v7 text, ordered, distinct across 8 threads. `CommandServiceComponentTest` (13 tests incl. the new one, Spring context) asserts the stored event id, the command id and the journal event id are UUIDv7. `CommandServiceIntegrationTest` (4 tests incl. the new one) asserts it on Axon Server for all four committed events, five command ids and five decision-record events. All green on this run. |
| 13 | 03-28: an architecture rule fails the build on a call of the JDK's random UUID factory in a backend production source, on a JUG import outside `Version7UuidGenerator.kt`, and on a second `IdentifierFactory` subclass | ✓ VERIFIED | `IdentifierArchitectureTest` (7 tests: scope guard, three rules, three probe tests) green. The rules fire on exactly what the truth lists; bypass forms (method reference, `kotlin.uuid`, fully qualified JUG use) are outside the truth's wording and are advisory WR-02. |
| 14 | IDEM-04 and the catalogue (03-27, 03-28): IDEM-04 states the one-source rule and the Axon clause, and the regenerated `docs/catalogues/business-rules.md` equals the committed page | ✓ VERIFIED | `.planning/REQUIREMENTS.md:84` carries both clauses; the catalogue diff shows the new text and the four tagged test classes; the drift test in the architecture suite is green and `./gradlew build`-level checks pass. |
| 15 | G-03-114 record (03-29): ADR-0025 records the author's decisions (scope, one source, names, `lazy` instance and the lock, ULID covered and KSUID rejected, factory placement and move obligation, Confirmation naming the tests and rule); ADR-0007, ADR-0020 and ADR-0021 point to it with a no-decision-changed note; the security register rests T-03-16 and AR-03-03 on UUIDv7 keys; the ROADMAP IDEM-04 row carries the standing obligation | ✓ VERIFIED | `docs/adr/0025-uuidv7-identifiers-from-one-generator.md` (287 lines; ULID and KSUID sections at lines 60-93 and 258-273); pointers at ADR-0007:163, ADR-0020:188, ADR-0021:179; `03-SECURITY.md` T-03-16, T-03-44, T-03-48, AR-03-03 and AR-03-05 on `UuidGenerator.unguessable()`; `ROADMAP.md:387` row names the one-generator rule, the one factory registration per JVM and the Phase 4 move. `checkAdrs` and `spotlessCheck` green on this run. |

**Score:** 14/15 truths verified (1 present, behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `contracts/kernel/.../UuidGenerator.kt` | Extension point with `ServiceLoader` selection | ✓ VERIFIED | Interface plus `instance`/`select`; wired by `TypedId.kt`, `IdempotencyKey.kt`, the factory. |
| `contracts/kernel/.../Version7UuidGenerator.kt` | UUIDv7 default, only JUG user | ✓ VERIFIED | Both operations; ordering claim carries WR-01. |
| `command-service/.../UuidGeneratorIdentifierFactory.kt` and the `META-INF/services` file | Axon factory over the one generator | ✓ VERIFIED | Public, no-arg, stateless; registered; resolved in unit, component and integration JVMs. |
| `tooling/architecture/.../IdentifierArchitectureTest.kt` | Build guard | ✓ VERIFIED | 7 tests, scope guard names the three files. Weak against bypass forms (WR-02). |
| `Version7UuidGeneratorTest`, `UuidGeneratorTest`, `UuidV7Bits`, `UuidGeneratorIdentifierFactoryTest` | Specifications | ✓ VERIFIED | Substantive; `@Tag("IDEM-04")`; block bodies. |
| `docs/adr/0020`..`0024` (bridges), `0025`, `docs/templates/adr.md` | Gap G-03-20 and G-03-114 records | ✓ VERIFIED | See truths 6, 7, 15. |
| Phase 3 artifacts of the earlier verification (slices, interceptor, retry, capture, tag resolver, event-model pages, coverage gate) | Phase goal | ✓ VERIFIED | Spot regression: unchanged source plus green suites. |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| `TypedIdCompanion.random()` | `UuidGenerator.instance.timeOrdered()` | direct call | WIRED | `TypedId.kt:46` |
| `IdempotencyKey.random()` | `UuidGenerator.instance.unguessable()` | direct call | WIRED | `IdempotencyKey.kt:36` |
| `UuidGenerator.select` | `Version7UuidGenerator` | default when `ServiceLoader` finds none | WIRED | `UuidGeneratorTest` |
| Axon `IdentifierFactory` | `UuidGeneratorIdentifierFactory` | `META-INF/services` | WIRED | Unit test, Spring context test and Axon Server test all see UUIDv7 ids |
| `UuidGeneratorIdentifierFactory` | `UuidGenerator` | `generateIdentifier()` | WIRED | `UuidGeneratorIdentifierFactory.kt:41` |
| ROADMAP DOC-03 row | `docs/templates/adr.md` | shared heading and clause | WIRED | grep |
| ADR-0007, ADR-0020, ADR-0021 | ADR-0025 | dated More Information note | WIRED | grep |
| Phase 3 core links (retry decorator, idempotency interceptor, capture engine, journal) | | | WIRED | Unchanged; exercised by the green integration suite |

### Data-Flow Trace (Level 4)

No rendered UI. Identifier flow traced end to end: `UuidGenerator` to the factory to the command message id to the `decision` tag and `commandId` metadata to the stored event, read back from Axon Server by `CommandServiceIntegrationTest` and shown to be UUIDv7. Flowing, not hard-coded.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Kernel, command-service unit, component, architecture suites | `./gradlew :contracts-kernel:test :command-service:test :command-service:componentTest :tooling:architecture:architectureTest --rerun` | kernel 97, unit 181, component 13, architecture 118 (and 43 tooling), 0 failed, 0 skipped | ✓ PASS |
| Full Axon Server integration suite | `./gradlew :command-service:integrationTest --rerun` on Docker | 10 classes, 29 tests, 0 failures, 0 errors, 0 skipped | ✓ PASS |
| ADR, diagram, format and coverage gates | `./gradlew checkAdrs checkDiagrams spotlessCheck checkCoverageTiers koverVerify` | BUILD SUCCESSFUL | ✓ PASS |
| No version 4 generation or second factory in production sources | grep over backend, tooling and build-logic production sources | only `Version7UuidGenerator.kt` imports JUG; one factory registration | ✓ PASS |
| JUG behaviour on a backwards clock step | read `TimeBasedEpochGenerator.construct` of 5.2.0 | older timestamp emitted without the max guard | ✗ confirms WR-01 (see behavior-unverified item) |

### Probe Execution

Step 7c: SKIPPED. No `probe-*.sh` is declared by any phase plan and none exists under `scripts/*/tests/`.

### Requirements Coverage

All 20 phase requirement IDs appear in a PLAN `requirements:` field and in REQUIREMENTS.md mapped to Phase 3. The gap-closure plans also declare DOC-03 (03-26, 03-29) and IDEM-04 (03-27, 03-28, 03-29). Both are mapped to Phase 2 and Complete in REQUIREMENTS.md, and the scope note at the end of the file records that the Phase 3 gap closure extended IDEM-04. No orphaned requirement.

| Requirement | Source Plan(s) | Status | Evidence |
| ----------- | -------------- | ------ | -------- |
| COURSE-01, COURSE-02, COURSE-07 | 03-03, 03-08, 03-10, 03-11, 03-12 | ✓ SATISFIED | Slice tests and Axon Server tests, rerun green |
| STUD-01, STUD-02 | 03-01, 03-02, 03-10, 03-12, 03-18 | ✓ SATISFIED | `RegisterStudent*` tests |
| SUBS-01, SUBS-02, SUBS-03, SUBS-06 | 03-12 | ✓ SATISFIED | `SubscribeStudentTest`, unsubscribe tests |
| SUBS-05, SUBS-07 | 03-05, 03-10, 03-12, 03-17, 03-20 | ✓ SATISFIED | `SubscribeRaceIntegrationTest`, `OverloadIntegrationTest` |
| IDEM-01 | 03-02, 03-13, 03-18, 03-20 | ✓ SATISFIED | Interceptor and `IdempotencyIntegrationTest`; the HTTP header belongs to the BFF phase |
| IDEM-02 | 03-01, 03-08, 03-13, 03-18 | ✓ SATISFIED | Client-generated TypeIDs, one event per concurrent same-ID creation |
| DEMO-01 | 03-04, 03-07, 03-10, 03-16, 03-18, 03-20 | ✓ SATISFIED | `DecisionRecorded` journal tests |
| TEST-01, TEST-02, TEST-06, TEST-08, TEST-15 | 03-01 to 03-25 | ✓ SATISFIED | Given-when-then and narrow-boundary tests, `EventTagsTest`, 118 Konsist tests, coverage gate, rule tags |
| DOC-05 | 03-06, 03-09, 03-19, 03-23 | ✓ SATISFIED | Four slice pages and overview |
| DOC-03 (gap closure) | 03-26, 03-29 | ✓ SATISFIED | ADR-0025 plus the five bridges, template and ROADMAP clause; editorial quality is a human item |
| IDEM-04 (gap closure) | 03-27, 03-28, 03-29 | ✓ SATISFIED for the one-source and Axon clauses | Truths 8, 9, 11 to 15; the strict-ordering clause carries item 10 |

**Bookkeeping drift (WARNING, not a gap):** `.planning/REQUIREMENTS.md` still shows 14 of the 20 phase IDs unchecked and `Pending` (COURSE-01, COURSE-02, STUD-01, SUBS-05, SUBS-07, IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05), as in the previous report. The code satisfies all 20; the phase-completion step should tick them. The ROADMAP header line `[ ] Phase 3` also stays open until completion.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `Version7UuidGenerator.kt` | 25-29 | No guard against a backwards clock step (WR-01) | ⚠️ Warning | Ordering promise overstated; see behavior-unverified item |
| `IdentifierArchitectureTest.kt` | 157-160 | Bypassable patterns (WR-02) | ⚠️ Warning | Guard weaker than documented; no violation exists now |
| `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` grep over the gap-closure source, test and ADR files | - | none found | ℹ️ Info | No unreferenced debt markers |
| `CommandServiceIntegrationTest` KDoc, `ADR-0025` lock-free wording, duplicated v7 helper | - | IN-01 to IN-04 | ℹ️ Info | Documentation and test-hygiene only |

### Human Verification Required

#### 1. WR-01: decide between fixing `timeOrdered()` and narrowing its contract

**Test:** Choose one. Either keep the last issued millisecond under the existing lock and feed `max(now, last)` to JUG's `construct`, and add a regressing-clock test and a global-order test; or reword the contract in `UuidGenerator`, `Version7UuidGenerator`, ADR-0025 and plan 03-27 to hold on a monotonic clock.
**Expected:** Code and promise agree.
**Why human:** Behaviour-unverified truth; confirmed from the JUG source that a backwards clock step emits an older timestamp. It does not touch uniqueness or any DCB invariant, so it is not a phase blocker. Recommended before phase completion.

#### 2. UAT test 20 re-check: do the five aggregate bridges read well?

**Test:** Read the `### Coming from aggregates` subsection of ADR-0020 to ADR-0024.
**Expected:** Each tells a reader who knows aggregates what the aggregate habit is, why it fails here, and what DCB does. My reading: they do.
**Why human:** The plan 03-26 human check and the original gap are editorial judgments.

#### 3. Judgment-tier prohibitions (03-07, 03-17/03-18, 03-19, 03-24, 03-21)

**Test:** Review the five non-authoritative verifier verdicts in the frontmatter (all PASS).
**Expected:** Accept or overrule. These are `unverified-prohibition` flags, not silent passes.
**Why human:** Judgment-tier prohibitions need explicit human resolution (ADR-550 D4).

### Gaps Summary

No gaps and no blockers. Both UAT gaps (G-03-20 and G-03-114) are closed in the code and the documentation, and I confirmed that on my own run: 14 of 15 truths verified, the whole phase re-checked against HEAD with every suite green. The single behaviour-unverified item is the strict-ordering promise of `timeOrdered()` (WR-01), which I confirmed breaks on a backwards clock step; it is an author decision between a small fix and a narrower promise. WR-02 and the previous report's NFKC name-length edge remain advisory. Qodana (orchestrator evidence: 0 problems) was not re-run by the verifier.

---

_Verified: 2026-11-30_
_Verifier: Claude (gsd-verifier)_
