---
phase: "3"
slug: "command-walking-skeleton"
# status lifecycle: draft (seeded by plan-phase) → validated (set by validate-phase §6)
# audit-milestone §5.5 distinguishes NOT-VALIDATED (draft) from PARTIAL (validated + nyquist_compliant: false) (#2117)
status: validated
nyquist_compliant: true
wave_0_complete: true
created: "2026-11-26"
validated: "2026-12-01"
---

# Phase 3 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit 6 with Kotest assertions, `AxonTestFixture` (decision tests), Testcontainers with Axon Server (integration), Konsist (architecture), Gradle TestKit (build-logic functional), Kover (coverage), Qodana (static analysis) |
| **Config file** | Gradle JVM Test Suites in `build-logic` (`courses.test-suites.gradle.kts`), `courses.coverage.gradle.kts`, `qodana.yaml` with `.qodana/profiles/courses.xml` |
| **Quick run command** | `mise x -- ./gradlew :<module>:test --tests '<Class>' --console=plain` (the per-task `<automated>` command) |
| **Full suite command** | `mise x -- ./gradlew build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh` (`workflow.test_command`) |
| **Estimated runtime** | Unit and architecture suites under a minute each; full suite with integration tests and Qodana about 10 minutes |

---

## Sampling Rate

- **After every task commit:** Run the task's `<automated>` command (targeted test class or check task)
- **After every plan wave:** Run the full suite command (post-merge gate of `/gsd-execute-phase`)
- **Before `/gsd-verify-work`:** Full suite must be green
- **Max feedback latency:** about 1 minute for a targeted test class; the full suite runs once per wave

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Threat Ref | Secure Behavior | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|------------|-----------------|-----------|-------------------|-------------|--------|
| 3-01-01 | 01 | 1 | STUD-01, IDEM-02, TEST-01 | — | N/A | integration | `./gradlew :command-service:integrationTest --tests '*RegisterStudentIntegrationTest*'` | ✅ | ✅ green |
| 3-02-01 | 02 | 2 | IDEM-01 | — | N/A | unit | `./gradlew :contracts-kernel:check` | ✅ | ✅ green |
| 3-02-02 | 02 | 2 | STUD-01, TEST-01 | — | N/A | unit (decision) | `./gradlew :command-service:test --tests '*RegisterStudentTest*'` | ✅ | ✅ green |
| 3-03-01 | 03 | 2 | COURSE-01, COURSE-02 | — | Values valid by construction | unit, property | `./gradlew :contracts-kernel:test` | ✅ | ✅ green |
| 3-03-02 | 03 | 2 | COURSE-01, COURSE-02 | — | JSON constructs only through validating constructors | unit | `./gradlew :serialization-jackson:test` | ✅ | ✅ green |
| 3-04-01 | 04 | 2 | DEMO-01 | — | N/A | unit | `./gradlew :command-service:test --tests '*DecisionRecordCoreTest*' --tests '*DecisionCapture*'` | ✅ | ✅ green |
| 3-05-01 | 05 | 2 | SUBS-07 | — | N/A | unit | `./gradlew :command-service:test --tests '*FullJitterRetryPolicyTest*'` | ✅ | ✅ green |
| 3-05-02 | 05 | 2 | SUBS-07 | — | Exhaustion is a typed overload, no raw store error | unit | `./gradlew :command-service:test --tests '*ConflictRetryTest*'` | ✅ | ✅ green |
| 3-06-01 | 06 | 2 | DOC-05 | — | Diagram image pinned by digest | functional | `./gradlew :build-logic:functionalTest --tests '*DiagramsFunctionalTest*'` | ✅ | ✅ green |
| 3-07-01 | 07 | 3 | DEMO-01 | — | N/A | unit, architecture | `./gradlew :command-service:test --tests '*DecisionRecordPublisherTest*' :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-08-01 | 08 | 3 | COURSE-02, IDEM-02 | — | N/A | unit, integration | `./gradlew :command-service:test :command-service:integrationTest :serialization-jackson:test` | ✅ | ✅ green |
| 3-08-02 | 08 | 3 | COURSE-01, COURSE-02, TEST-01 | — | N/A | unit (decision) | `./gradlew :command-service:test --tests '*CreateCourseTest*'` | ✅ | ✅ green |
| 3-09-01 | 09 | 3 | DOC-05 | — | N/A | docs check | `./gradlew checkDiagrams checkAdrs spotlessCheck` | ✅ | ✅ green |
| 3-10-01 | 10 | 4 | STUD-01, COURSE-01 | — | N/A | component | `./gradlew :command-service:componentTest --tests '*CommandServiceComponentTest*'` | ✅ | ✅ green |
| 3-10-02 | 10 | 4 | DEMO-01, SUBS-07 | — | Health endpoint only, no command REST surface | component | `./gradlew :command-service:componentTest` | ✅ | ✅ green |
| 3-11-01 | 11 | 4 | COURSE-02, TEST-01 | — | N/A | unit, integration | `./gradlew :command-service:test :command-service:integrationTest` | ✅ | ✅ green |
| 3-12-01 | 12 | 4 | SUBS-01, SUBS-02, SUBS-03, SUBS-05, SUBS-06, COURSE-07, TEST-01 | — | N/A | unit (decision) | `./gradlew :command-service:test --tests '*SubscribeStudentTest*'` | ✅ | ✅ green |
| 3-12-02 | 12 | 4 | STUD-02, TEST-01 | — | N/A | unit (decision) | `./gradlew :command-service:test --tests '*UnsubscribeStudentTest*'` | ✅ | ✅ green |
| 3-13-01 | 13 | 5 | IDEM-01, IDEM-02 | — | Key reuse with a different payload is rejected | unit | `./gradlew :command-service:test --tests '*IdempotencyTest*'` | ✅ | ✅ green |
| 3-13-02 | 13 | 5 | IDEM-01, IDEM-02 | — | N/A | unit | `./gradlew :command-service:test --tests '*CommandFingerprintTest*' --tests '*CommandOutcomesTest*' --tests '*KotlinTagResolverTest*'` | ✅ | ✅ green |
| 3-14-01 | 14 | 6 | TEST-02 | — | N/A | unit (golden) | `./gradlew :serialization-jackson:test --tests '*GoldenEventJsonTest*' :command-service:test --tests '*EventTagsTest*'` | ✅ | ✅ green |
| 3-14-02 | 14 | 6 | TEST-02 | — | N/A | architecture | `./gradlew :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-15-01 | 15 | 6 | TEST-06 | — | Diagnostics isolated from decisions | architecture | `./gradlew :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-15-02 | 15 | 6 | TEST-06 | — | N/A | architecture | `./gradlew :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-16-01 | 16 | 6 | DEMO-01 | — | N/A | unit | `./gradlew :command-service:test --tests '*DecisionReferenceTest*'` | ✅ | ✅ green |
| 3-17-01 | 17 | 7 | SUBS-05, SUBS-07, TEST-01 | — | N/A | integration (concurrency) | `./gradlew :command-service:integrationTest --tests '*SubscribeRaceIntegrationTest*' --tests '*NarrowBoundariesIntegrationTest*' --tests '*OverloadIntegrationTest*'` | ✅ | ✅ green |
| 3-18-01 | 18 | 7 | IDEM-01, IDEM-02, DEMO-01 | — | N/A | integration (concurrency) | `./gradlew :command-service:integrationTest --tests '*IdempotencyIntegrationTest*' --tests '*DecisionRecordIntegrationTest*'` | ✅ | ✅ green |
| 3-18-02 | 18 | 7 | STUD-01 | — | N/A | integration | `./gradlew :command-service:integrationTest --tests '*CommandServiceIntegrationTest*'` | ✅ | ✅ green |
| 3-19-01 | 19 | 8 | DOC-05 | — | N/A | docs check | `./gradlew checkDiagrams spotlessCheck` | ✅ | ✅ green |
| 3-19-02 | 19 | 8 | DOC-05 | — | N/A | docs check | `./gradlew checkDiagrams spotlessCheck` | ✅ | ✅ green |
| 3-19-03 | 19 | 8 | DOC-05 | — | N/A | docs check | `./gradlew checkDiagrams spotlessCheck` | ✅ | ✅ green |
| 3-20-01 | 20 | 8 | DEMO-01, IDEM-01 | — | N/A | docs check | `./gradlew checkAdrs spotlessCheck` | ✅ | ✅ green |
| 3-20-02 | 20 | 8 | SUBS-07 | — | N/A | docs check | `./gradlew checkAdrs spotlessCheck` | ✅ | ✅ green |
| 3-21-01 | 21 | 8 | TEST-08 | — | N/A | coverage gate | `./gradlew :koverVerify :coverageSummary` | ✅ | ✅ green |
| 3-21-02 | 21 | 8 | TEST-08 | — | CI workflow passes actionlint and zizmor | functional | `./gradlew :build-logic:functionalTest --tests '*CoverageTiersFunctionalTest*'` | ✅ | ✅ green |
| 3-22-01 | 22 | 8 | TEST-15 | — | N/A | architecture, drift | `./gradlew :tooling:architecture:architectureTest --tests '*CatalogueArchitectureTest*'` | ✅ | ✅ green |
| 3-23-01 | 23 | 9 | DOC-05 | — | N/A | architecture | `./gradlew :tooling:architecture:architectureTest --tests '*EventModelPageArchitectureTest*'` | ✅ | ✅ green |
| 3-24-01 | 24 | 9 | TEST-01 | — | N/A | unit | `./gradlew :contracts-kernel:test` | ✅ | ✅ green |
| 3-24-02 | 24 | 9 | TEST-15, TEST-01 | — | N/A | architecture, drift | `./gradlew :tooling:architecture:test :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-25-01 | 25 | 10 | TEST-06 | — | No suppressions, no baseline | static analysis | `scripts/qodana.sh` | ✅ | ✅ green |
| 3-25-02 | 25 | 10 | TEST-06 | — | N/A | docs check | `./gradlew checkAdrs checkQodanaProfile` | ✅ | ✅ green |
| 3-26-01 | 26 | 1 | DOC-03 | — | N/A | docs check | `./gradlew checkAdrs spotlessCheck` plus `vale` on ADR-0021 and the ADR template | ✅ | ✅ green |
| 3-26-02 | 26 | 1 | DOC-03 | — | N/A | docs check | `./gradlew checkAdrs spotlessCheck` plus `vale` on ADR-0020, 0022, 0023 and 0024 | ✅ | ✅ green |
| 3-27-01 | 27 | 1 | IDEM-04 | T-03-16 | Idempotency keys carry fresh SecureRandom bits | unit | `./gradlew :contracts-kernel:test` | ✅ | ✅ green |
| 3-27-02 | 27 | 1 | IDEM-04 | — | N/A | unit, architecture | `./gradlew :contracts-kernel:test :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-28-01 | 28 | 2 | IDEM-04 | — | N/A | integration | `./gradlew :command-service:integrationTest --tests '*CommandServiceIntegrationTest*'` | ✅ | ✅ green |
| 3-28-02 | 28 | 2 | IDEM-04 | — | N/A | unit, component | `./gradlew :command-service:test --tests '*UuidGeneratorIdentifierFactoryTest*' :command-service:componentTest --tests '*CommandServiceComponentTest*'` | ✅ | ✅ green |
| 3-28-03 | 28 | 2 | IDEM-04 | — | N/A | architecture | `./gradlew :tooling:architecture:architectureTest` (`IdentifierArchitectureTest`) | ✅ | ✅ green |
| 3-29-01 | 29 | 3 | IDEM-04, DOC-03 | — | N/A | docs check | `./gradlew checkAdrs spotlessCheck` plus `vale` on ADR-0025 and ADR-0021 | ✅ | ✅ green |
| 3-29-02 | 29 | 3 | IDEM-04, DOC-03 | T-03-16, AR-03-03 | Security register rests on UUIDv7 keys | docs check | `./gradlew checkAdrs spotlessCheck` plus `vale` on ADR-0007 and ADR-0020 | ✅ | ✅ green |
| 3-30-01 | 30 | 1 | DOC-03 | T-03-59 | Gate scripts are tested and run in CI | shell test, reader test, docs check | `bash scripts/adr/test-reader-test.sh`, `bash scripts/adr/test-shape-check.sh`, then `scripts/adr/shape-check.sh <ADR> 2fa353d` and `scripts/adr/reader-test.sh <ADR> <points> <dir>` on ADR-0022 and `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-31-01 | 31 | 2 | DOC-03 | — | N/A | docs check | `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest` (template comment and body, ROADMAP DOC-03 row) | ✅ | ✅ green |
| 3-31-02 | 31 | 2 | DOC-03 | — | N/A | reader test, docs check | `scripts/adr/shape-check.sh <ADR> 2fa353d` and `scripts/adr/reader-test.sh <ADR> <points> <dir>` on ADR-0021, then `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-31-03 | 31 | 2 | DOC-03 | — | N/A | reader test, docs check | `scripts/adr/shape-check.sh <ADR> 2fa353d` and `scripts/adr/reader-test.sh <ADR> <points> <dir>` on ADR-0024, then `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-32-01 | 32 | 3 | DOC-03 | — | N/A | reader test, docs check | `scripts/adr/shape-check.sh <ADR> 2fa353d` and `scripts/adr/reader-test.sh <ADR> <points> <dir>` on ADR-0020, then `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-32-02 | 32 | 3 | DOC-03 | — | N/A | reader test, docs check | `scripts/adr/shape-check.sh <ADR> 2fa353d` and `scripts/adr/reader-test.sh <ADR> <points> <dir>` on ADR-0023, then `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest` | ✅ | ✅ green |
| 3-32-03 | 32 | 3 | DOC-03 | — | N/A | reader test, shape check, docs check | `scripts/adr/shape-check.sh <ADR> 2fa353d` and `scripts/adr/reader-test.sh <ADR> <points> <dir>` on ADR-0026, the shape check over all six ADRs, then `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest` | ✅ | ✅ green |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

Every command runs as `mise x -- ./gradlew … --console=plain`. Green means the command passed in the plan's own verification and the suite passed again in the final post-merge gate on HEAD `961f1d3` (Gradle build with `integrationTest`, then Qodana with 0 problems). `:build-logic:functionalTest` is outside that gate command and last passed at the wave 9 base `e7f95dd`. The gap-closure plans 03-26 to 03-29 (2026-11-30) passed their own verification and the post-merge gates of their three waves; the last ran on HEAD `51b23db` (Gradle build with `integrationTest`, then Qodana with 0 problems). The code review fixes WR-01 (`16cf8a6`, two `Version7UuidGeneratorTest` cases for a regressing and a jittering clock) and WR-02 (`6cf65b0`, probe cases for each closed bypass of `IdentifierArchitectureTest`) add tests to rows 3-27-01, 3-27-02 and 3-28-03 without changing the requirement map; both suites were rerun with `--rerun` on HEAD `80a3815` and passed (`:contracts-kernel:test` 99 tests, `IdentifierArchitectureTest` 7 tests, 0 failures). The second review round's fixes (`5b970d5` to `ebba55b`) and quick task 261130-pzs (`237c8bc` to `11abf1d`: one shared `shouldBeUuidV7` assertion in the kernel `testFixtures`, a bounded HTTP client and a duplicate-record check in `CommandServiceComponentTest`) change tests under rows 3-27-01, 3-27-02, 3-28-01, 3-28-02 and 3-28-03 without changing the requirement map; the full gate (`build` with `:command-service:integrationTest --rerun`, then Qodana with 0 problems) passed on `11abf1d`, and `:tooling:architecture:architectureTest` passed again after ADR-0026 and the slice-page links (quick task 261130-rko). The third review round's fixes (`0f2761a` to `fe2aaeb`: probes for class headers with default values and annotation arguments, `Uuid.generateV7` and an aliased `Uuid` import in `IdentifierArchitectureTest`, a shared `inParallel` kernel test fixture, two redundant checks removed) change only unit and architecture tests under rows 3-27-01, 3-27-02, 3-28-02 and 3-28-03; `:contracts-kernel:test`, `UuidGeneratorIdentifierFactoryTest` and the whole `:tooling:architecture:architectureTest` suite (including the catalogue drift check) passed on them, and the regression gate of this verification run reruns the full suite. The fourth round's fixes (`2a6afc8` to `23ffb83`: the whole `generateV7` family, `Uuid.Companion` aliases and a `typealias` in `IdentifierArchitectureTest`, an `inParallel` that rethrows the task's own exception and awaits pool termination, documentation) again change only architecture and unit tests and documents; `IdentifierArchitectureTest` (7 tests) and `:contracts-kernel:test` passed on them, and the regression gate of the verification run that follows reruns the full suite. The fifth round (`3200489` to `e272027`: depth-tracked argument stripping with a probe for a call in a default value, and an `inParallel` with a bounded `get`, a restored interrupt flag and a suppressed report of a surviving worker) again touches only these two test files; `IdentifierArchitectureTest` and `Version7UuidGeneratorTest` passed on them. Quick task 261130-w50 adds to row 3-17-01 the race `one student races for four courses and exactly three are subscribed without an error` (tags `SUBS-03`, `SUBS-07`) in `SubscribeRaceIntegrationTest`, which proves the per-student limit under real concurrency on Axon Server (3 `Subscribed`, 1 `student-course-limit-reached`, conflicts only on the student axis) and fails when the student-axis criterion is narrowed; `:command-service:check`, the architecture suite, the coverage rules and Qodana (0 problems) passed on `d357443`. The sixth round (`9f6afb5` to `d39395c`) restores the interrupt flag of `inParallel` only after the pool wait and adds `InParallelTest` to the `:contracts-kernel:test` suite of rows 3-03-01, 3-24-01 and 3-27-01, which interrupts a waiting caller and fails against the earlier fixture; the other two fixes change only the verify-touched-modules skill, outside the requirement map. `:contracts-kernel:check`, `:command-service:check`, the architecture suite, the coverage rules and Qodana (0 problems) passed on `94b3448`. The seventh round (`bf3ab95`, `021a75e`) stops `inParallel` from reporting an interrupt during its final pool wait as a surviving thread and names the default Qodana work directory in the skill; neither touches the requirement map, and the same checks with Qodana (0 problems) passed on `0e19a48`. The gap-closure plans 03-30 to 03-32 (UAT gap G-03-116) rewrite the `### Coming from aggregates` subsections of ADR-0020 to ADR-0024 and ADR-0026 and replace the sentence-count gate with two standing scripts under `scripts/adr/`: a fresh-agent reader test (three readers and three judges, majority rule AD-5) and a shape check, each with its own shell test in the lint job's `scripts/*/test-*.sh` step (51 and 58 cases). Every ADR passed both gates; ADR-0023 passed after author decision AD-6 replaced a point that referred to the ADR's own rules. The post-merge gates of the three waves (Gradle build with `integrationTest`, then Qodana with 0 problems) passed, the last on `80a288f`. The reader test is non-deterministic by nature, so the author's reading at UAT test 116 stays the judgment check. The ninth review round (`b17877b` to `eadc38f`) hardens the gate scripts (the decision-section comparison now catches text appended to the base's last line and works for ADRs without a Decision Drivers section, and a malformed agent answer is retried once and then exits 2 instead of leaving an empty verdict), lets the shape check accept the front matter `date` as the day of the last update (the six ADRs now carry 2026-12-01) and makes ADR-0020's wording of the nothing-appended outcome exact; the shell tests grew to 68 and 61 cases, every new case fails against the old scripts, ADR-0020 passed its reader test again in round 1, and the six shape checks, `checkAdrs`, `spotlessCheck`, the architecture suite, shellcheck and editorconfig-checker passed on `b14ebe0`. The tenth round (`d104b27`) lets the shape check accept a base that is already in the new shape, so a later update of a rewritten subsection passes; `test-shape-check.sh` grew to 72 cases (the new case fails against the old script), and the six shape checks, `checkAdrs`, `spotlessCheck`, the architecture suite, shellcheck and editorconfig-checker passed on `797356c`.

The requirement → test catalogue `docs/catalogues/business-rules.md` (plan 03-24) lists the tests tagged with each domain requirement and is kept in sync by `CatalogueArchitectureTest`.

---

## Wave 0 Requirements

Existing infrastructure covers all phase requirements.

---

## Manual-Only Verifications

All phase behaviors have automated verification. One judgment item stays with the author: whether each
`Coming from aggregates` subsection of ADR-0020 to ADR-0024 (plan 03-26) serves a reader who moves from aggregates. The
automated checks confirm that the subsections exist, where they sit and how long they are, but not that they are
useful. The item is re-verified in UAT test 20 (gap G-03-20).

---

## Validation Sign-Off

- [x] All tasks have `<automated>` verify or Wave 0 dependencies
- [x] Sampling continuity: no 3 consecutive tasks without automated verify
- [x] Wave 0 covers all MISSING references
- [x] No watch-mode flags
- [ ] Feedback latency < 3s (targeted test classes take about a minute through Gradle; accepted for a JVM build)
- [x] `nyquist_compliant: true` set in frontmatter

**Approval:** approved 2026-11-29

## Validation Audit 2026-11-29

| Metric | Count |
|---|---|
| Gaps found | 0 |
| Resolved | 0 |
| Escalated | 0 |
