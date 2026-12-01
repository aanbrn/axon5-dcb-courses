---
phase: 03-command-walking-skeleton
verified: 2026-12-01T08:30:00Z
status: human_needed
score: 20/20 must-haves verified
covered_files: [".planning/phases/03-command-walking-skeleton/03-01-PLAN.md",".planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-02-PLAN.md",".planning/phases/03-command-walking-skeleton/03-02-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-03-PLAN.md",".planning/phases/03-command-walking-skeleton/03-03-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-04-PLAN.md",".planning/phases/03-command-walking-skeleton/03-04-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-05-PLAN.md",".planning/phases/03-command-walking-skeleton/03-05-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-06-PLAN.md",".planning/phases/03-command-walking-skeleton/03-06-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-07-PLAN.md",".planning/phases/03-command-walking-skeleton/03-07-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-08-PLAN.md",".planning/phases/03-command-walking-skeleton/03-08-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-09-PLAN.md",".planning/phases/03-command-walking-skeleton/03-09-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-10-PLAN.md",".planning/phases/03-command-walking-skeleton/03-10-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-11-PLAN.md",".planning/phases/03-command-walking-skeleton/03-11-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-12-PLAN.md",".planning/phases/03-command-walking-skeleton/03-12-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-13-PLAN.md",".planning/phases/03-command-walking-skeleton/03-13-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-14-PLAN.md",".planning/phases/03-command-walking-skeleton/03-14-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-15-PLAN.md",".planning/phases/03-command-walking-skeleton/03-15-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-16-PLAN.md",".planning/phases/03-command-walking-skeleton/03-16-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-17-PLAN.md",".planning/phases/03-command-walking-skeleton/03-17-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-18-PLAN.md",".planning/phases/03-command-walking-skeleton/03-18-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-19-PLAN.md",".planning/phases/03-command-walking-skeleton/03-19-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-20-PLAN.md",".planning/phases/03-command-walking-skeleton/03-20-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-21-PLAN.md",".planning/phases/03-command-walking-skeleton/03-21-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-22-PLAN.md",".planning/phases/03-command-walking-skeleton/03-22-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-23-PLAN.md",".planning/phases/03-command-walking-skeleton/03-23-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-24-PLAN.md",".planning/phases/03-command-walking-skeleton/03-24-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-25-PLAN.md",".planning/phases/03-command-walking-skeleton/03-25-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-26-PLAN.md",".planning/phases/03-command-walking-skeleton/03-26-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-27-PLAN.md",".planning/phases/03-command-walking-skeleton/03-27-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-28-PLAN.md",".planning/phases/03-command-walking-skeleton/03-28-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-29-PLAN.md",".planning/phases/03-command-walking-skeleton/03-29-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-30-PLAN.md",".planning/phases/03-command-walking-skeleton/03-30-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-31-PLAN.md",".planning/phases/03-command-walking-skeleton/03-31-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-32-PLAN.md",".planning/phases/03-command-walking-skeleton/03-32-SUMMARY.md","backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt","docs/adr/0020-decision-records-as-diagnostic-events.md","docs/adr/0021-idempotency-keys-inside-the-decision.md","docs/adr/0022-valid-by-construction-command-values.md","docs/adr/0023-event-catalogue-and-versioning.md","docs/adr/0024-bounded-conflict-retry-and-typed-overload.md","docs/adr/0025-uuidv7-identifiers-from-one-generator.md","docs/adr/0026-one-narrow-decision-model-per-slice.md","docs/templates/adr.md","scripts/adr/reader-test.sh","scripts/adr/shape-check.sh","scripts/adr/test-reader-test.sh","scripts/adr/test-shape-check.sh"]
covered_digest: "v4:sha256:5ecd291ca2eb40e05ad372e2cd29c3f3d4d89f9077f83b4a45395cf0207aca5e"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 16/16
  gaps_closed: []
  gaps_remaining: []
  regressions: []
advisory:
  - finding: "ADR-0020 `Coming from aggregates` was edited after its passing reader test: fix eadc38f (IN-37) changed the phrase `rejected` to `turned away with nothing stored` in one sentence. The later review rounds ran the two shell tests only (`The LLM reader test was not run`, 03-REVIEW-FIX.md). The passing round of record (03-32 SUMMARY) was on commit 2a53831."
    category: other
    reason: "A one-phrase wording change in a subsection that three of three readers found clear; the shape check passes on HEAD. Resolve by re-running `scripts/adr/reader-test.sh` on ADR-0020 in a Claude Code session, or by the author's reading at UAT test 116."
    evidence_status: "03-REVIEW-FIX.md line 49; git show eadc38f"
  - finding: "The four `scripts/adr/` files no longer match the plan 03-30 blocks byte for byte: plan 03-30 says none of them changes after Task 1, but the review fixes WR-20 to WR-24 changed `shape-check.sh` and `reader-test.sh` (and their tests)."
    category: other
    reason: "Review-driven correctness fixes, each with test cases (both shell tests pass on HEAD). The byte-identity rule was an acceptance criterion of the gap plans, not of the phase goal."
    evidence_status: "git log of scripts/adr: fe3c2ac (WR-22), d104b27 (WR-24), plus WR-20 and WR-21 commits"
  - finding: "WR-12, WR-13 and IN-20 of the fifth review round (deferred): the regular-expression identifier rule in `IdentifierArchitectureTest` still has bypasses. No source violates the rule."
    category: other
    reason: "Limit of the regex approach; a pending todo replaces the regexes with type-resolved checks."
    evidence_status: "todo 2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks"
  - finding: "Deferred and open info findings of 03-REVIEW-DISPOSITION.md (test-helper refinements of `inParallel`, ADR and skill wording, the untested `ServiceLoader` substitution path of `UuidGenerator`)."
    category: other
    reason: "Test-fixture or documentation accuracy; none touches a must-have."
    evidence_status: "03-REVIEW-DISPOSITION.md, 03-REVIEW.md"
  - finding: "The NFKC name-length edge (the normalised course name is unbounded as a tag value; U+FDFA expands to 18 code points) is still untested on Axon Server."
    category: other
    reason: "Not confirmed as a defect. It touches SC1 ('never as technical errors'). Resolve with a test on Axon Server or a bound on the normalised length, under a tracked id."
    evidence_status: "none provided"
human_verification:
  - test: "UAT test 116 (UAT test 20 re-check): read the six rewritten `### Coming from aggregates` subsections (ADR-0020 to ADR-0024 and ADR-0026) as a reader who knows aggregates and has not met DCB terms"
    expected: "Each tells one concrete moment of the courses domain, how an aggregate design models it, what visibly goes wrong (or, for ADR-0020, what the cost of DCB is) and what DCB does, with no unexplained DCB term. This is the author's reading that closes G-03-116 (UAT gap status is still `failed` in 03-UAT.md until then)."
    why_human: "Comprehension and pain-visibility are an editorial judgment. The fresh-agent reader test is non-deterministic and ran in Claude Code sessions (evidence from the SUMMARYs only, not re-run here); it stands in for, and does not replace, the author's reading that raised the gap."
  - test: "UAT test 21: run the phase branch through GitHub Actions and read the `Integration tests and coverage` job"
    expected: "The job summary shows the coverage table, the `coverage-report` artifact exists, the build job excludes the root `koverVerify`, and the 30 minute job timeout holds. The lint job's `Run shell tests` step also runs both `scripts/adr/test-*.sh`."
    why_human: "Still blocked: no `gsd/phase-03-*` branch exists on origin, so `.github/workflows/ci.yml` cannot be exercised before the pull request exists."
  - test: "Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names"
    expected: "Verifier verdict (non-authoritative, LLM judgment): PASS. `DecisionRecorded` holds types, tags, criteria, markers and codes only. Tension for the author: for `CreateCourse` the criteria strings and appended-event tags carry `course-name=<normalised course name>`, a transformed user-entered name; the prohibition allows tags and criteria. The author ruled PASS in UAT test 2."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened"
    expected: "Verifier verdict (non-authoritative): PASS. `SubscribeRaceIntegrationTest` (two races) asserts zero exceptions, uses the default retry bound, asserts nothing on timing, never purges the store and asserts exact outcome counts (10 of 40; 3 of 4). Production and test code under `backend/` and `tooling/` are byte-identical between the previous report and HEAD, so the green Axon Server run of the previous report stands."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains"
    expected: "Verifier verdict (non-authoritative): PASS (carried from the previous report; `docs/event-model` unchanged). `EventModelPageArchitectureTest` proves test names exist, not that every prose sentence matches the test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue"
    expected: "Verifier verdict (non-authoritative): PASS on a spot check (carried); the catalogue drift test is green. Not every tag was read against its test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing"
    expected: "Verifier verdict (non-authoritative): PASS (carried: backend 97.2 % line and 90.3 % branch against 80 and 70, high tier 98.1 % and 91.0 % against 95 and 90; no code changed since). Whether tests assert behaviour and do not only execute lines is a judgment."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
---

# Phase 3: Command Walking Skeleton Verification Report

**Phase Goal:** The command service enforces the core multi-entity invariants (unique course name, course capacity, per-student course limit) through DCB decisions, proven under real concurrency. Decision records and idempotency are built in from the very first event.
**Verified:** 2026-12-01
**Status:** human_needed
**Re-verification:** Yes. The previous report (`0d424b9`, `human_needed`, 16/16) had no failed truth. Since then plans 03-30 to 03-32 (UAT gap G-03-116) and two review fix rounds on the new scripts landed. I re-verified the new must-haves against HEAD (`378448b`) and regression-checked the old ones.

## Result

The phase goal is achieved and no truth failed. Every backend and tooling file is byte-identical to the previous report (`git diff --stat 0d424b9 HEAD -- . ':!.planning' ':!docs' ':!scripts/adr'` is empty), so the earlier fresh runs of the Axon Server integration suite, the unit, component, kernel and architecture suites and the coverage gates (all green, three invariants raced on a real Axon Server) still describe HEAD. I did not repeat them. The new work is documentation and shell tooling; I ran that myself.

The status stays `human_needed` because of items no program settles: the author's reading of the six rewritten ADR subsections (UAT test 116, whose UAT gap entry is still `failed`), a GitHub Actions run that cannot exist before the branch is pushed, and seven judgment-tier prohibition verdicts.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | SC1: commands register students, create courses, subscribe and unsubscribe; duplicate names, full courses, duplicate subscriptions, the 3-course limit and unknown ids are typed rejections, never technical errors | ✓ VERIFIED | Regression check: no source change since the previous report, which read `SubscribeStudentSlice.kt` and `CreateCourseSlice.kt` and ran unit 181, component 13, integration 30 green. |
| 2 | SC2: a real-Axon-Server race for the last seats ends with exactly `capacity` subscriptions and zero infrastructure errors; bounded conflict retry | ✓ VERIFIED | `SubscribeRaceIntegrationTest` first race (40 threads, 10 seats) and `ConflictRetry.kt`, unchanged; green in the previous report. |
| 3 | SC3: a re-sent keyed command returns the original outcome and appends nothing | ✓ VERIFIED | `IdempotencyInterceptor.kt`, `IdempotencyIntegrationTest`, unchanged. |
| 4 | SC4: every appended event carries its tags and decision record; tag reflection test; narrow-boundary tests | ✓ VERIFIED | `DecisionRecordIntegrationTest`, `DecisionCaptureIntegrationTest`, `NarrowBoundariesIntegrationTest`, `EventTagsTest`, unchanged. |
| 5 | SC5: prose tests with rule tags, architecture tests, Kover high threshold, Event Modeling per slice | ✓ VERIFIED | Architecture suite 118, `koverVerify`, `checkCoverageTiers`, `checkDiagrams`, unchanged. `checkAdrs` re-run now: BUILD SUCCESSFUL on HEAD. |
| 6 | Goal clause: unique name under real concurrency | ✓ VERIFIED | `DecisionCaptureIntegrationTest` concurrent same-name creations, exactly one course. |
| 7 | Goal clause: capacity under real concurrency | ✓ VERIFIED | Truth 2. |
| 8 | Goal clause: per-student limit under real concurrency | ✓ VERIFIED | Second race of `SubscribeRaceIntegrationTest` (one student, four courses, exactly 3 subscribed, 1 `STUDENT_COURSE_LIMIT_REACHED`, conflicts traced to the student axis); file unchanged since it was read and run. |
| 9 | G-03-20 (03-26): ADR-0020 to ADR-0024 each carry `### Coming from aggregates` | ✓ VERIFIED | Headings present in all five on HEAD, and in ADR-0026; now scenario-led (truth 18). |
| 10 | G-03-20 recurrence guard: template guidance and DOC-03 ROADMAP clause | ✓ VERIFIED | Superseded and strengthened by truth 19. |
| 11 | G-03-114 one source: entity IDs on `timeOrdered()`, idempotency keys on `unguessable()` | ✓ VERIFIED | `IdentifierArchitectureTest` and kernel tests; unchanged. |
| 12 | 03-27: `Version7UuidGenerator` returns RFC 9562 v7 UUIDs, strictly increasing under a regressing clock | ✓ VERIFIED | `Version7UuidGeneratorTest`; unchanged. |
| 13 | 03-27: `UuidGenerator.instance` through `ServiceLoader` | ✓ VERIFIED | `UuidGeneratorTest`; the substitution path stays untested (info). |
| 14 | G-03-114 Axon half: one UUIDv7 `IdentifierFactory` | ✓ VERIFIED | `CommandServiceComponentTest`, `CommandServiceIntegrationTest`; unchanged. |
| 15 | IDEM-04 and the catalogue | ✓ VERIFIED | `REQUIREMENTS.md` clause, drift test. |
| 16 | G-03-114 record: ADR-0025 | ✓ VERIFIED | ADR-0025 present, in `checkAdrs`. |
| 17 | G-03-116 gate (03-30): the DOC-03 gate exists as four committed executable scripts with their tests, standing and independent of any plan file | ✓ VERIFIED | `scripts/adr/{reader-test,shape-check,test-reader-test,test-shape-check}.sh` exist, git mode 100755. Run now: `test-shape-check.sh` 72 passed, 0 failed; `test-reader-test.sh` 61 passed, 0 failed (exit 0 each; the reader test runs against a stand-in `claude`). `shellcheck` over all four: clean. No debt marker (the only `XXX` match is the `mktemp` template `case.XXXXXX`). Substantive, not a stub: the tests cover pass, majority, case-insensitive match, retried malformed answers, exit 2 cases. |
| 18 | G-03-116 ADRs (03-30, 03-31, 03-32): ADR-0020, 0021, 0022, 0023, 0024 and 0026 each open the Context with a scenario-led `### Coming from aggregates`, the rest under `### In this project`, and no decision changed | ✓ VERIFIED | `grep` of headings: all six have `### Coming from aggregates` then `### In this project` directly after `## Context and Problem Statement`. `scripts/adr/shape-check.sh <ADR> 0d424b9` prints `shape: PASS` for all six, including `rest-of-context-unchanged`, `front-matter-and-title-unchanged` and `decision-sections-unchanged`; without a base it also passes for all six. I read ADR-0020, 0022 and 0024: each tells a concrete moment (thirty-first student; two administrators and one name; forty students for ten seats), the aggregate outcome with its visible price, and the DCB answer in plain words. ADR-0020 is framed as the cost DCB adds, as planned. All ADR files are ASCII except pre-existing intentional examples in ADR-0022 (a full-width letter and an eszett in the Decision). |
| 19 | G-03-116 rule (03-31): `docs/templates/adr.md` and the DOC-03 ROADMAP clause carry the scenario-led rule and name the two scripts | ✓ VERIFIED | `git diff 0d424b9 HEAD -- docs/templates/adr.md`: the three-to-five-sentence cap is replaced by the reader, shape, placement, inverted-case and gate text naming `scripts/adr/shape-check.sh` and `scripts/adr/reader-test.sh`; the placeholder body and the `### In this project` heading are in the template. `ROADMAP.md` line 387 (Phase 2 requirements table, DOC-03) carries the same clause. `checkAdrs` green. |
| 20 | G-03-116 evidence (03-30 to 03-32): each of the six ADRs passed the fresh-agent reader test (majority of three runs) on the committed text | ✓ VERIFIED (evidence from SUMMARYs; non-deterministic, not re-run) | SUMMARYs record `PASS (majority of 3 runs)` for ADR-0022 (03-30), ADR-0021 and ADR-0024 (03-31, on `687fde9` and `bc2e875`) and ADR-0020, ADR-0023, ADR-0026 (03-32, on `2a53831`, `8b8b711`, `e1b9c82`), with compact verdicts per round (counted terms none, clear 3 of 3, headings conveyed 3 of 3 in the rounds of record). 03-32 records two halted attempts at ADR-0023 (six failed rounds) before the author's decision AD-6 and a pass in round 1; no prompt, point or script was weakened to pass. The reader test needs a Claude Code session, so I did not re-run it; its mechanics are covered by `test-reader-test.sh`. Caveat in `advisory`: ADR-0020 changed by one phrase after its pass (fix eadc38f). |

**Score:** 20/20 truths verified (0 present, behavior-unverified)

### Deferred Items

None. UAT 116 and the CI run are open human items of this phase, not work scheduled for a later phase. Phase 13 (DOC-07, DOC-08) adds diagrams, code and the cross-scenario comparison to the ADR scenarios, which is outside this gap.

### Advisory (New Scope, Unevidenced)

| # | Finding | Category | Why Advisory |
|---|---------|----------|--------------|
| 1 | ADR-0020 subsection changed by one phrase after its reader pass (eadc38f) and the reader test was not re-run | other | one-phrase wording change; shape check passes; author reads at UAT 116 |
| 2 | `scripts/adr/` files diverged from plan 03-30's byte-identity rule through review fixes WR-20 to WR-24 | other | review-driven fixes with tests; criterion of the gap plans only |
| 3 | WR-12, WR-13, IN-20 regex limits of `IdentifierArchitectureTest` | other | todo recorded; no violation |
| 4 | Deferred info findings of `03-REVIEW-DISPOSITION.md` | other | documentation and test-helper accuracy |
| 5 | NFKC name-length edge untested on Axon Server | other | not a confirmed defect; no evidence |

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `scripts/adr/reader-test.sh` | Three-run reader test with majority verdict | ✓ VERIFIED | 13 KB, mode 100755, shellcheck clean, 61 test cases pass against a stand-in agent |
| `scripts/adr/shape-check.sh` | Placement, room, stand-alone check, no-decision-change diff against a base | ✓ VERIFIED | mode 100755, shellcheck clean, 72 test cases pass, `PASS` on all six ADRs |
| `scripts/adr/test-reader-test.sh`, `scripts/adr/test-shape-check.sh` | Self-contained tests, last line `<n> passed, <m> failed` | ✓ VERIFIED | Both exit 0 |
| `docs/adr/0020`, `0021`, `0022`, `0023`, `0024`, `0026` | Scenario-led subsection plus `### In this project` | ✓ VERIFIED | See truth 18 |
| `docs/templates/adr.md` | Rule and gate for later ADRs | ✓ VERIFIED | See truth 19 |
| Backend, tooling and Event Modeling artifacts of the earlier report | Slices, interceptor, retry, capture, ID generator, architecture guard | ✓ VERIFIED | Byte-identical to the previous report |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| `scripts/adr/reader-test.sh` | ADR `### Coming from aggregates` | takes the lines under the heading up to the next heading | WIRED | Script and test cover missing subsection (exit 2, no agent run) |
| `scripts/adr/shape-check.sh` | ADR `### In this project` and base commit | requires the heading, diffs the rest against the base | WIRED | Run on all six ADRs against `0d424b9` |
| `.github/workflows/ci.yml` lint job | `scripts/adr/test-*.sh` | step `Run shell tests` runs every tracked `scripts/*/test-*.sh` | WIRED by pattern (not run on GitHub) | Both tests pass locally; the CI run is a human item |
| `docs/templates/adr.md` and DOC-03 clause | the two scripts | named in the text | WIRED | Both name `scripts/adr/shape-check.sh` and `reader-test.sh` |
| Earlier links (decision to criteria, retry decorator, idempotency interceptor, capture, ID generator) | | | WIRED | Unchanged code |

### Data-Flow Trace (Level 4)

No rendered UI. For the backend: decision data flows from the Axon Server DCB store through criteria-based sourcing into the decision model and back as a conditional append; unchanged since the previous report. For the new scripts: the reader test passes real subsection text to the agent and computes the verdict from the agent answers with `jq`; the test with the stand-in shows the verdict follows the scripted answers (majority and exit codes), so the verdict is not static.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Shape check test | `bash scripts/adr/test-shape-check.sh` | 72 passed, 0 failed | ✓ PASS |
| Reader test test (stand-in agent) | `bash scripts/adr/test-reader-test.sh` | 61 passed, 0 failed | ✓ PASS |
| Shape check on each rewritten ADR with the pre-rewrite base | `scripts/adr/shape-check.sh docs/adr/00NN-*.md 0d424b9` for 0020, 0021, 0022, 0023, 0024, 0026 | `shape: PASS` six times | ✓ PASS |
| Shape check without a base | same, no base | `shape: PASS` six times | ✓ PASS |
| ADR gate | `mise x -- ./gradlew checkAdrs` | BUILD SUCCESSFUL | ✓ PASS |
| Lint of the scripts | `mise x -- shellcheck scripts/adr/*.sh` | no findings | ✓ PASS |
| No code change since the previous report | `git diff --stat 0d424b9 HEAD -- . ':!.planning' ':!docs' ':!scripts/adr'` | empty | ✓ PASS |
| Reader test on a real agent | `scripts/adr/reader-test.sh ...` | not run: needs a Claude Code session, non-deterministic | ? SKIP (SUMMARY evidence, see truth 20) |
| Integration, unit, architecture suites | not repeated | code identical to the previous report, which ran them fresh and green | ? SKIP (no change) |

`shfmt` is not installed in this shell, so I did not run Spotless on the scripts; the review rounds record `spotlessCheck` on them. Qodana was not run by the verifier.

### Probe Execution

Step 7c: SKIPPED. No phase plan declares a `probe-*.sh` and none exists under `scripts/*/tests/`. The `test-*.sh` scripts under `scripts/adr/` are shell tests, run above.

### Requirements Coverage

All 20 requirement IDs of the phase appear in the `requirements:` field of at least one plan and are mapped to Phase 3 in `REQUIREMENTS.md`: COURSE-01, COURSE-02, COURSE-07, STUD-01, STUD-02, SUBS-01, SUBS-02, SUBS-03, SUBS-05, SUBS-06, SUBS-07, IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05. Gap-closure plans also declare DOC-03 (03-26, 03-30, 03-31, 03-32) and IDEM-04 (03-27 to 03-29), Phase 2 requirements extended in Phase 3. No orphaned requirement.

| Requirement | Source Plan(s) | Status | Evidence |
| ----------- | -------------- | ------ | -------- |
| COURSE-01, COURSE-02 | 03-03, 03-08, 03-10, 03-11 | ✓ SATISFIED | `CreateCourseSlice.kt`, concurrent same-name test |
| COURSE-07, STUD-02 | 03-12 | ✓ SATISFIED | `COURSE_NOT_FOUND`, `STUDENT_NOT_FOUND` |
| STUD-01 | 03-01, 03-02, 03-10, 03-18 | ✓ SATISFIED | `RegisterStudentTest`, `RegisterStudentIntegrationTest` |
| SUBS-01, SUBS-02, SUBS-06 | 03-12 | ✓ SATISFIED | Slices and unit tests |
| SUBS-03 | 03-12, quick 261130-w50 | ✓ SATISFIED | Unit tests and the per-student race |
| SUBS-05, SUBS-07 | 03-05, 03-10, 03-12, 03-17, 03-20 | ✓ SATISFIED | `SubscribeRaceIntegrationTest`, `OverloadIntegrationTest`, `ConflictRetry.kt` |
| IDEM-01, IDEM-02 | 03-02, 03-13, 03-18, 03-20 | ✓ SATISFIED | `IdempotencyInterceptor.kt`, `IdempotencyIntegrationTest` |
| DEMO-01 | 03-04, 03-07, 03-10, 03-16, 03-18, 03-20 | ✓ SATISFIED | `DecisionRecorded` capture and journal tests |
| TEST-01, TEST-02, TEST-06, TEST-08, TEST-15 | 03-01 to 03-25 | ✓ SATISFIED | Given-when-then, narrow-boundary, `EventTagsTest`, architecture suite, `koverVerify` with tier check, rule tags |
| DOC-05 | 03-06, 03-09, 03-19, 03-23 | ✓ SATISFIED | Four slice pages and the overview with rendered SVGs |
| DOC-03 (gap closure) | 03-26, 03-30, 03-31, 03-32 | ✓ SATISFIED (reader comprehension pending the author) | Truths 9, 10, 17 to 20 |
| IDEM-04 (gap closure) | 03-27 to 03-29 | ✓ SATISFIED | Truths 11 to 16 |

**Bookkeeping drift (WARNING, not a gap):** `.planning/REQUIREMENTS.md` still shows 14 of the 20 phase IDs unchecked and `Pending` (COURSE-01, COURSE-02, STUD-01, SUBS-05, SUBS-07, IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05). The code satisfies all 20; the phase-completion step should tick them.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `scripts/adr/*.sh`, ADR-0020 to 0024 and 0026, `docs/templates/adr.md` | - | debt-marker grep: only the `mktemp` template `XXXXXX` in `test-reader-test.sh:171`, not a marker | ℹ️ Info | None |
| `IdentifierArchitectureTest.kt` | - | WR-12, WR-13, IN-20 regex limits (deferred, todo recorded) | ⚠️ Warning | Known bypasses; no violation exists |
| `InParallel.kt` (test fixture), `SKILL.md` | - | WR-10, WR-14, IN-28 to IN-33 (deferred info) | ℹ️ Info | Test helper and skill wording only |

### Human Verification Required

#### 1. UAT test 116: do the six aggregate bridges read well?

**Test:** Read the `### Coming from aggregates` subsection of ADR-0020, ADR-0021, ADR-0022, ADR-0023, ADR-0024 and ADR-0026 as a developer who knows Axon Framework 4 aggregates and has not met DCB terms.
**Expected:** Each tells one concrete moment, how aggregates model it, what visibly goes wrong (ADR-0020: the cost DCB adds), and what DCB does; the pain is visible and no DCB term is left unexplained.
**Why human:** Editorial judgment, and the test that raised G-03-116. The fresh-agent reader test is evidence from the SUMMARYs (non-deterministic, Claude Code session) and does not replace the author's reading. The UAT gap entry for test 116 stays `failed` until the author accepts the texts. ADR-0020 changed by one phrase after its reader pass (see advisory); re-run `scripts/adr/reader-test.sh` on it if the author wants fresh evidence.

#### 2. UAT test 21: CI coverage job

**Test:** Push the phase branch and read the `Integration tests and coverage` job of the first run, and the lint job's `Run shell tests` step.
**Expected:** Coverage table in the job summary, `coverage-report` artifact, root `koverVerify` excluded from the build job, 30 minute timeout holds, both `scripts/adr/test-*.sh` pass in CI.
**Why human:** Needs a real GitHub Actions run; `origin` has no phase-03 branch.

#### 3. Judgment-tier prohibitions (03-07, 03-17/03-18, 03-19, 03-24, 03-21)

**Test:** Review the non-authoritative verifier verdicts in the frontmatter (all PASS).
**Expected:** Accept or overrule. These are `unverified-prohibition` flags, not silent passes.
**Why human:** Judgment-tier prohibitions need explicit human resolution.

#### 4. Optional: triage the advisory findings

**Test:** Confirm the deferred dispositions in `03-REVIEW-DISPOSITION.md` and decide on the NFKC name-length edge.
**Expected:** Each keeps a tracked id. None blocks the phase goal.
**Why human:** Author triage.

### Gaps Summary

No failed truth and no blocker. The phase goal (three multi-entity invariants enforced by DCB decisions and proven under real concurrency, with decision records and idempotency from the first event) holds on HEAD: all backend and tooling files are identical to the previous report, whose fresh runs were green. Plans 03-30 to 03-32 delivered what they claimed: the standing DOC-03 gate (four executable scripts with two passing shell tests, shellcheck clean), six ADRs in the scenario-led shape that `shape-check.sh` confirms against the pre-rewrite base with no decision changed, and the rule in the template and the ROADMAP DOC-03 clause. Whether the texts read well enough to close G-03-116 is the author's call at UAT test 116; the reader-test passes are recorded evidence from the SUMMARYs and were not re-run here.

---

_Verified: 2026-12-01_
_Verifier: Claude (gsd-verifier)_
