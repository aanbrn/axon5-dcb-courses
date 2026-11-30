---
phase: 03-command-walking-skeleton
verified: 2026-12-01T05:30:00Z
status: human_needed
score: 16/16 must-haves verified
covered_files: [".planning/phases/03-command-walking-skeleton/03-01-PLAN.md",".planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-02-PLAN.md",".planning/phases/03-command-walking-skeleton/03-02-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-03-PLAN.md",".planning/phases/03-command-walking-skeleton/03-03-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-04-PLAN.md",".planning/phases/03-command-walking-skeleton/03-04-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-05-PLAN.md",".planning/phases/03-command-walking-skeleton/03-05-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-06-PLAN.md",".planning/phases/03-command-walking-skeleton/03-06-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-07-PLAN.md",".planning/phases/03-command-walking-skeleton/03-07-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-08-PLAN.md",".planning/phases/03-command-walking-skeleton/03-08-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-09-PLAN.md",".planning/phases/03-command-walking-skeleton/03-09-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-10-PLAN.md",".planning/phases/03-command-walking-skeleton/03-10-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-11-PLAN.md",".planning/phases/03-command-walking-skeleton/03-11-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-12-PLAN.md",".planning/phases/03-command-walking-skeleton/03-12-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-13-PLAN.md",".planning/phases/03-command-walking-skeleton/03-13-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-14-PLAN.md",".planning/phases/03-command-walking-skeleton/03-14-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-15-PLAN.md",".planning/phases/03-command-walking-skeleton/03-15-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-16-PLAN.md",".planning/phases/03-command-walking-skeleton/03-16-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-17-PLAN.md",".planning/phases/03-command-walking-skeleton/03-17-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-18-PLAN.md",".planning/phases/03-command-walking-skeleton/03-18-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-19-PLAN.md",".planning/phases/03-command-walking-skeleton/03-19-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-20-PLAN.md",".planning/phases/03-command-walking-skeleton/03-20-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-21-PLAN.md",".planning/phases/03-command-walking-skeleton/03-21-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-22-PLAN.md",".planning/phases/03-command-walking-skeleton/03-22-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-23-PLAN.md",".planning/phases/03-command-walking-skeleton/03-23-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-24-PLAN.md",".planning/phases/03-command-walking-skeleton/03-24-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-25-PLAN.md",".planning/phases/03-command-walking-skeleton/03-25-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-26-PLAN.md",".planning/phases/03-command-walking-skeleton/03-26-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-27-PLAN.md",".planning/phases/03-command-walking-skeleton/03-27-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-28-PLAN.md",".planning/phases/03-command-walking-skeleton/03-28-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-29-PLAN.md",".planning/phases/03-command-walking-skeleton/03-29-SUMMARY.md","backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt","backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt","backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt","docs/adr/0025-uuidv7-identifiers-from-one-generator.md","tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"]
covered_digest: "v4:sha256:84cea3c6a8ec0555c8edd779edf255566ce9ed24eb5b6f5c397fa8fe35c7c41e"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 15/16
  gaps_closed:
    - "Truth 8 (goal clause: the per-student course limit is proven under real concurrency): closed by quick task 261130-w50 (commits 3aa5fa0, d357443). `SubscribeRaceIntegrationTest` now holds a second race, `one student races for four courses and exactly three are subscribed without an error`. It ran green on Axon Server in this verification."
  gaps_remaining: []
  regressions: []
advisory:
  - finding: "WR-12, WR-13 and IN-20 of the fifth review round (deferred): the regular-expression identifier rule in `IdentifierArchitectureTest` still has bypasses (an anonymous `IdentifierFactory` object inside an argument list, an import of `Uuid.Companion` without a member). No source violates the rule."
    category: other
    reason: "Limit of the regex approach; a pending todo replaces the regexes with type-resolved checks. No violation exists, so it blocks nothing."
    evidence_status: "todo 2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks; grep over production sources finds only the JUG import in `Version7UuidGenerator.kt`"
  - finding: "Deferred and open info findings of 03-REVIEW-DISPOSITION.md (WR-10, WR-14, IN-16 to IN-21, IN-28 to IN-33, IN-05): test-helper refinements of `inParallel`, wording of ADRs and of the `verify-touched-modules` skill, and the untested `ServiceLoader` substitution path of `UuidGenerator`."
    category: other
    reason: "Test-fixture or documentation accuracy; no production code under `backend/*/src/main` changed since the first verification of 2026-11-30, and none touches a must-have."
    evidence_status: "03-REVIEW-DISPOSITION.md, 03-REVIEW.md"
  - finding: "The NFKC name-length edge (the normalised course name is unbounded as a tag value; U+FDFA expands to 18 code points, so a 100-code-point name can normalise to 1800) is still untested on Axon Server."
    category: other
    reason: "Not confirmed as a defect. It touches SC1 ('never as technical errors'). Resolve with a test on Axon Server or a bound on the normalised length, under a tracked id."
    evidence_status: "none provided"
human_verification:
  - test: "UAT test 21: run the phase branch through GitHub Actions and read the `Integration tests and coverage` job"
    expected: "The job summary shows the coverage table, the `coverage-report` artifact exists, the build job excludes the root `koverVerify`, and the 30 minute job timeout holds"
    why_human: "Still blocked: `git ls-remote --heads origin` lists no `gsd/phase-03-*` branch, so `.github/workflows/ci.yml` cannot be exercised before the pull request exists."
  - test: "UAT test 20 re-check (UAT test 116, still pending): read the five `### Coming from aggregates` subsections of ADR-0020 to ADR-0024 as a reader who knows aggregates"
    expected: "Each explains what the aggregate habit is, why it fails here, and what DCB does. All five headings exist and `docs/templates/adr.md` carries the guidance."
    why_human: "The plan 03-26 `<human-check>` is an editorial judgment that Vale, typos, Prettier and `checkAdrs` cannot make."
  - test: "Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names"
    expected: "Verifier verdict (non-authoritative, LLM judgment): PASS. `DecisionRecorded` holds types, tags, criteria, markers and codes only. Tension for the author: for `CreateCourse` the criteria strings and appended-event tags carry `course-name=<normalised course name>`, a transformed user-entered name; the prohibition allows tags and criteria. The author ruled PASS in UAT test 2."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened"
    expected: "Verifier verdict (non-authoritative): PASS. `SubscribeRaceIntegrationTest` (now two races) asserts zero exceptions, uses the default retry bound, asserts nothing on timing, never purges the store and asserts the exact outcome counts (10 of 40; 3 of 4). The Axon Server integration suite ran green in this run (30 tests, 10 classes)."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains"
    expected: "Verifier verdict (non-authoritative): PASS. `EventModelPageArchitectureTest` is green (118 architecture tests) and fails when a page names a test that does not exist. It proves test names exist, not that every prose sentence matches the test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue"
    expected: "Verifier verdict (non-authoritative): PASS on a spot check; the catalogue drift test is green. Not every tag was read against its test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing"
    expected: "Verifier verdict (non-authoritative): PASS. Fresh `coverageSummary`: whole backend 97.2 % line and 90.3 % branch against bounds of 80 and 70, high tier 98.1 % line and 91.0 % branch against bounds of 95 and 90. Whether the tests assert behaviour and do not only execute lines is a judgment."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
---

# Phase 3: Command Walking Skeleton Verification Report

**Phase Goal:** The command service enforces the core multi-entity invariants (unique course name, course capacity, per-student course limit) through DCB decisions, proven under real concurrency. Decision records and idempotency are built in from the very first event.
**Verified:** 2026-12-01
**Status:** human_needed
**Re-verification:** Yes. The report of 2026-11-30 (`human_needed`, 15/16) had one behaviour-unverified truth (the per-student limit under real concurrency). I re-verified every truth against HEAD (`a3de907`), re-ran the suites myself, and read the new race test.

## Result

The phase goal is achieved. No truth failed, no blocker exists, and the one behaviour-unverified truth of the earlier report is now closed. All three named invariants are proven on a real Axon Server under real concurrency:

- unique course name: 12 threads, one name, exactly one course (`DecisionCaptureIntegrationTest`);
- course capacity: 40 students race for 10 seats (`SubscribeRaceIntegrationTest`, first test);
- per-student limit: one student races for 4 courses with free seats, ends with exactly 3 subscriptions and one `student-course-limit-reached` (`SubscribeRaceIntegrationTest`, second test, new).

The status stays `human_needed` only because of items no program can settle: a GitHub Actions run that cannot exist before the branch is pushed, an editorial reading of five ADR sections, and seven judgment-tier prohibition verdicts that need the author's resolution.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | SC1: commands register students, create courses (client-generated TypeIDs), subscribe and unsubscribe; duplicate normalised names, full courses, duplicate subscriptions, the 3-course limit and unknown students or courses are rejected as typed results with stable codes, never technical errors | ✓ VERIFIED | `SubscribeStudentSlice.kt`: `MAX_COURSES_PER_STUDENT = 3` (line 37), handler returns `SubscribeResult.Rejected(code)` in the D-16 order. `CreateCourseSlice.kt` rejects `COURSE_ALREADY_EXISTS` and `COURSE_NAME_TAKEN`. My run: unit 181, component 13, integration 30, all with 0 failures. |
| 2 | SC2: a real-Axon-Server race for the last seats ends with exactly `capacity` subscriptions and zero infrastructure errors; conflicts retried within a bounded policy | ✓ VERIFIED | `SubscribeRaceIntegrationTest` first test: 40 threads, 10 seats, `AppendBarrier`; asserts no exception, exactly 10 `Subscribed`, 30 `course-full`, 10 stored events, no `Failed` record, conflicts recorded. Green on `--rerun-tasks` (report entries `maxAttempt=8`, `conflicts=199`). `ConflictRetry.kt` bounds retries and `OverloadIntegrationTest` is green. |
| 3 | SC3: a re-sent keyed command returns the original outcome and appends nothing; a rejected command is decided afresh | ✓ VERIFIED | `IdempotencyInterceptor.kt` sources the key tag through the transaction of the command; `IdempotencyIntegrationTest` (5, including a 10-way same-key race) green on Axon Server. |
| 4 | SC4: every appended event carries its tags and its decision record (criteria, marker, outcome, retries); tag reflection test; narrow-boundary no-conflict tests | ✓ VERIFIED | `DecisionRecordIntegrationTest` (5), `DecisionCaptureIntegrationTest` (2), `NarrowBoundariesIntegrationTest` (2), `ConditionalAppendIntegrationTest` (2), `AxonServerSerializationIntegrationTest` (4) green; `EventTagsTest` in the unit suite green. |
| 5 | SC5: prose tests with rule tags, architecture tests, Kover high threshold, Event Modeling per slice | ✓ VERIFIED | Architecture suite 118 tests, 0 failed (fresh, `--no-build-cache`). `koverVerify`, `checkCoverageTiers`, `checkAdrs`, `checkDiagrams` BUILD SUCCESSFUL. Fresh `coverageSummary`: high tier 98.1 % / 91.0 % (bounds 95 / 90), backend 97.2 % / 90.3 % (80 / 70). `docs/event-model/` holds `.mmd`, light and dark SVG and a page per slice plus the overview. |
| 6 | Goal clause: unique name under real concurrency | ✓ VERIFIED | `DecisionCaptureIntegrationTest` concurrent creations of one name: exactly one course; green. Boundary is `course=<id>` or `course-name=<normalised>`. |
| 7 | Goal clause: capacity under real concurrency | ✓ VERIFIED | Truth 2. |
| 8 | Goal clause: per-student limit proven under real concurrency | ✓ VERIFIED (was PRESENT_BEHAVIOR_UNVERIFIED) | `SubscribeRaceIntegrationTest.one student races for four courses and exactly three are subscribed without an error` (`@Tag("SUBS-03")`): one registered student, four new courses with free seats, four threads held at an `ArrivalBarrier`. Asserts zero exceptions, exactly 3 `Subscribed`, 1 `STUDENT_COURSE_LIMIT_REACHED`, 3 stored `StudentSubscribed` under the student tag, the committed courses equal the courses of the `Subscribed` outcomes, no `Failed` record, exactly one commit and three conflicts in the first round, and every conflict caused by a `StudentSubscribed` of the same student for another course (so it came from the student axis). The limit is a literal `3` in the test, not the production constant. The criteria in `SubscriptionDecision` carry the student axis (`student=<id>` over `StudentRegistered`, `StudentSubscribed`, `StudentUnsubscribed`). If the student axis were missing, four first-round commits would fail the assertions. Green in my run (report entries `maxAttempt=3`, `conflicts=5`). |
| 9 | G-03-20 (03-26): ADR-0020 to ADR-0024 each carry `### Coming from aggregates` | ✓ VERIFIED | Headings exist in all five ADRs. Editorial quality is a human item. |
| 10 | G-03-20 recurrence guard (03-26): template guidance and DOC-03 ROADMAP clause | ✓ VERIFIED | `docs/templates/adr.md` carries the guidance; checked in the earlier report and `checkAdrs` is green. |
| 11 | G-03-114 one source (03-27): entity IDs on `timeOrdered()`, idempotency keys on `unguessable()`, no other production UUID source | ✓ VERIFIED | Production sources: the JUG import only in `Version7UuidGenerator.kt`; `IdentifierArchitectureTest` (7) green in the 118. |
| 12 | 03-27: `Version7UuidGenerator` returns RFC 9562 v7 UUIDs; `timeOrdered()` increases strictly even when the clock steps back | ✓ VERIFIED | `Version7UuidGeneratorTest` in the kernel suite (99 tests, 0 failed, fresh) covers version, variant, a regressing clock and multi-thread global order: behavioural evidence for the ordering invariant. |
| 13 | 03-27: `UuidGenerator.instance` selected once through `ServiceLoader`; kernel registers none | ✓ VERIFIED | `UuidGeneratorTest` green. The real substitution path is untested (IN-05, info). |
| 14 | G-03-114 Axon half (03-28): every `IdentifierFactory` identifier in the command service is a UUIDv7; one factory; an architecture rule guards it | ✓ VERIFIED | `CommandServiceComponentTest` (13, Spring context) and `CommandServiceIntegrationTest` green. |
| 15 | IDEM-04 and the catalogue (03-27, 03-28) | ✓ VERIFIED | `REQUIREMENTS.md` IDEM-04 carries the one-source clause; catalogue drift test green. |
| 16 | G-03-114 record (03-29): ADR-0025 and pointers | ✓ VERIFIED | ADR-0025 exists; `checkAdrs` green. |

**Score:** 16/16 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `backend/command-service/.../slice/subscribe/SubscribeStudentSlice.kt` | Two-axis DCB decision, 3-course limit and capacity | ✓ VERIFIED | `@EventCriteriaBuilder` with `EventCriteria.either(course axis, student axis)`, `@InjectEntity(idResolver = ...)`; unit tests and both races exercise it |
| `.../slice/createcourse/CreateCourseSlice.kt` | Course id and normalised-name boundary | ✓ VERIFIED | Present, tested, raced |
| `.../slice/registerstudent`, `.../slice/unsubscribe` | Slices | ✓ VERIFIED | Present, tested |
| `.../idempotency/IdempotencyInterceptor.kt` | Key inside the decision | ✓ VERIFIED | Wired in the configuration enhancer, integration-tested |
| `.../retry/ConflictRetry.kt` | Bounded conflict retry, typed overload | ✓ VERIFIED | Race tests record conflicts and retries |
| `.../capture/*` | Decision record capture | ✓ VERIFIED | Records read back from the store in integration tests |
| `backend/contracts/kernel/.../Version7UuidGenerator.kt` and the typed IDs | One identifier source | ✓ VERIFIED | Behavioural tests |
| `tooling/architecture/.../IdentifierArchitectureTest.kt` | Build guard | ✓ VERIFIED | Regex limits are advisory |
| `docs/adr/0020`..`0026`, `docs/templates/adr.md`, `docs/event-model/*` | Records and slice pages | ✓ VERIFIED | `checkAdrs`, `checkDiagrams` green |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| `SubscribeStudentHandler` | `SubscriptionDecision` | `@InjectEntity(idResolver = SubscriptionIdResolver)` | WIRED | Both races run the real path |
| Command bus | conflict retry | `CONFLICT_RETRY_DECORATION_ORDER` decorator | WIRED | Race tests record retried attempts |
| Command handling | idempotency interceptor | handler interceptor registry in the enhancer | WIRED | `IdempotencyIntegrationTest` |
| Event storage | decision capture | `EventStorageEngine` decorator | WIRED | `DecisionCaptureIntegrationTest` reads `DecisionRecorded` back |
| `TypedIdCompanion.random()` and `IdempotencyKey.random()` | `UuidGenerator.instance` | direct calls | WIRED | Kernel tests |
| Axon `IdentifierFactory` | `UuidGeneratorIdentifierFactory` | `META-INF/services` | WIRED | Component and Axon Server tests |

### Data-Flow Trace (Level 4)

No rendered UI. Decision data flows from the Axon Server DCB store through criteria-based sourcing into the decision model and back as a conditional append. Both races read the outcome back from the store (`storedSubscriptions`), not only from the command results. FLOWING.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Axon Server integration suite, fresh | `mise x -- ./gradlew :command-service:integrationTest --rerun-tasks` | 30 tests in 10 classes, 0 failures, 0 errors, 0 skipped; BUILD SUCCESSFUL in 1m 4s | ✓ PASS |
| Unit, component, kernel, architecture suites, gates, fresh | `:command-service:test :command-service:componentTest :contracts-kernel:test :tooling:architecture:architectureTest :koverVerify :checkCoverageTiers :checkAdrs :checkDiagrams --rerun-tasks --no-build-cache` | unit 181, component 13, kernel 99, architecture 118, 0 failures; BUILD SUCCESSFUL in 1m 39s | ✓ PASS |
| Coverage tiers | `coverageSummary`, read `build/reports/kover/summary.md` | backend 97.2 % / 90.3 % vs 80 / 70; high 98.1 % / 91.0 % vs 95 / 90 | ✓ PASS |
| No unreferenced debt marker | `grep -E "TBD\|FIXME\|XXX"` over `backend/command-service/src`, `backend/contracts`, `tooling/architecture/src`, `docs/adr/002*`, `docs/event-model` | no match | ✓ PASS |

Correction to the earlier report: `build/reports/kover/tier-check.txt` is the empty problem list of `checkCoverageTiers` (empty means no problem). The percentages live in `summary.md`, written by `coverageSummary`.

### Probe Execution

Step 7c: SKIPPED. No phase plan declares a `probe-*.sh` and none exists under `scripts/*/tests/`.

### Requirements Coverage

All 20 requirement IDs of the phase appear in the `requirements:` field of at least one plan and are mapped to Phase 3 in `REQUIREMENTS.md`. Gap-closure plans 03-26 to 03-29 also declare DOC-03 and IDEM-04 (Phase 2 requirements extended in Phase 3; the scope note at the end of `REQUIREMENTS.md` records the IDEM-04 extension). No orphaned requirement.

| Requirement | Source Plan(s) | Status | Evidence |
| ----------- | -------------- | ------ | -------- |
| COURSE-01, COURSE-02 | 03-03, 03-08, 03-10, 03-11 | ✓ SATISFIED | `CreateCourseSlice.kt`, `CreateCourseTest`, `CommandServiceIntegrationTest`, concurrent same-name test |
| COURSE-07, STUD-02 | 03-12 | ✓ SATISFIED | `COURSE_NOT_FOUND`, `STUDENT_NOT_FOUND`, `SubscribeStudentTest` |
| STUD-01 | 03-01, 03-02, 03-10, 03-18 | ✓ SATISFIED | `RegisterStudentTest`, `RegisterStudentIntegrationTest` |
| SUBS-01, SUBS-02, SUBS-06 | 03-12 | ✓ SATISFIED | Slices and unit tests |
| SUBS-03 | 03-12, quick 261130-w50 | ✓ SATISFIED | Unit tests plus the new Axon Server race (`@Tag("SUBS-03")`) |
| SUBS-05, SUBS-07 | 03-05, 03-10, 03-12, 03-17, 03-20 | ✓ SATISFIED | `SubscribeRaceIntegrationTest`, `OverloadIntegrationTest`, `ConflictRetry.kt` |
| IDEM-01, IDEM-02 | 03-02, 03-13, 03-18, 03-20 | ✓ SATISFIED | `IdempotencyInterceptor.kt`, `IdempotencyIntegrationTest`, client-generated TypeIDs (the HTTP header belongs to the BFF phase) |
| DEMO-01 | 03-04, 03-07, 03-10, 03-16, 03-18, 03-20 | ✓ SATISFIED | `DecisionRecorded` capture and journal tests |
| TEST-01, TEST-02, TEST-06, TEST-08, TEST-15 | 03-01 to 03-25 | ✓ SATISFIED | Given-when-then and narrow-boundary tests, `EventTagsTest`, 118 architecture tests, `koverVerify` with tier check, rule tags |
| DOC-05 | 03-06, 03-09, 03-19, 03-23 | ✓ SATISFIED | Four slice pages and the overview with rendered SVGs |
| DOC-03, IDEM-04 (gap closure) | 03-26 to 03-29 | ✓ SATISFIED | Truths 9 to 16 |

**Bookkeeping drift (WARNING, not a gap):** `.planning/REQUIREMENTS.md` still shows 14 of the 20 phase IDs unchecked and `Pending` (COURSE-01, COURSE-02, STUD-01, SUBS-05, SUBS-07, IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05). The code satisfies all 20; the phase-completion step should tick them.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| debt-marker grep over the phase sources | - | none found | ℹ️ Info | No unreferenced `TBD`, `FIXME` or `XXX` |
| `IdentifierArchitectureTest.kt` | - | WR-12, WR-13, IN-20 regex limits (deferred, todo recorded) | ⚠️ Warning | Guard has known bypasses; no violation exists |
| `InParallel.kt` (test fixture), `SKILL.md` | - | WR-10, WR-14, IN-28 to IN-33 (deferred info) | ℹ️ Info | Test helper and skill wording only |

Production code under `backend/*/src/main` is unchanged since `ef2810a` (`git diff --stat ef2810a HEAD -- 'backend/*/src/main'` is empty).

### Human Verification Required

#### 1. UAT test 21: CI coverage job

**Test:** Push the phase branch and read the `Integration tests and coverage` job of the first run.
**Expected:** Coverage table in the job summary, `coverage-report` artifact, root `koverVerify` excluded from the build job, 30 minute timeout holds.
**Why human:** Needs a real GitHub Actions run; `origin` has no phase-03 branch.

#### 2. UAT test 20 re-check: do the five aggregate bridges read well?

**Test:** Read the `### Coming from aggregates` subsection of ADR-0020 to ADR-0024.
**Expected:** Each tells a reader who knows aggregates what the aggregate habit is, why it fails here, and what DCB does.
**Why human:** Editorial judgment (plan 03-26 human check; UAT test 116 pending).

#### 3. Judgment-tier prohibitions (03-07, 03-17/03-18, 03-19, 03-24, 03-21)

**Test:** Review the non-authoritative verifier verdicts in the frontmatter (all PASS).
**Expected:** Accept or overrule. These are `unverified-prohibition` flags, not silent passes.
**Why human:** Judgment-tier prohibitions need explicit human resolution.

#### 4. Optional: triage the advisory findings

**Test:** Confirm the deferred dispositions in `03-REVIEW-DISPOSITION.md` and decide on the NFKC name-length edge.
**Expected:** Each keeps a tracked id. None blocks the phase goal.
**Why human:** Author triage.

### Gaps Summary

No failed truth and no blocker. The one gap of the earlier report (per-student limit not raced) is closed by a real-Axon-Server race test whose assertions would fail if the student axis of the boundary were missing. Every roadmap success criterion and every gap-closure must-have holds on HEAD, confirmed by my own fresh runs. Qodana was not re-run by the verifier.

---

_Verified: 2026-12-01_
_Verifier: Claude (gsd-verifier)_
