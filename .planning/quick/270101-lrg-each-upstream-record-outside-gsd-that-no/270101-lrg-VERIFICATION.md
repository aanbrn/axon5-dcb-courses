---
phase: quick-270101-lrg
verified: 2027-01-01T09:59:37Z
status: passed
score: 10/10 must-haves verified
covered_files:
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/270101-lrg-each-upstream-record-outside-gsd-that-no/270101-lrg-PLAN.md"
  - ".planning/quick/270101-lrg-each-upstream-record-outside-gsd-that-no/270101-lrg-SUMMARY.md"
  - ".planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md"
  - ".planning/todos/pending/2027-01-01-decide-whether-the-entitycreator-javadoc-is-reported.md"
  - "docs/upstream/0003-remote-conflict-classification.md"
  - "docs/upstream/0005-target-entity-id-value-classes.md"
  - "docs/upstream/0007-shared-testcontainer-latest-image.md"
  - "docs/upstream/0008-precompiled-plugin-typed-accessors.md"
  - "docs/upstream/0009-libzip-missing-provenance.md"
  - "docs/upstream/0010-codeql-kotlin-extractor.md"
  - "docs/upstream/0014-entity-creator-without-events.md"
  - "docs/upstream/0015-conflict-read-before-visibility.md"
  - "docs/upstream/0016-detekt-compiler-plugins.md"
  - "docs/upstream/0017-detekt-precompiled-script-plugins.md"
  - "docs/upstream/0018-command-execution-exception-nullable-cause.md"
  - "docs/upstream/0019-mise-http-618-checksum-mismatch.md"
  - "docs/upstream/0021-stacked-message-stream-lost-callback.md"
  - "docs/upstream/0026-retry-dispatcher-throw-never-completes.md"
covered_digest: "v4:sha256:6ff03d51901ec8311a73469e1631eb085e1153b8f03e25293a8580dbd1c42956"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 10/10
  gaps_closed: []
  gaps_remaining: []
  regressions: []
deferred:
  - truth: "UP-0002, UP-0020, UP-0032 and UP-0039 name the release that holds their fix"
    addressed_in: "Quick task 270101-mvx, branch gsd/phase-4-axon-5-4-4-records (planned, not yet executed)"
    evidence: "Its PLAN must-haves: 'A reader of UP-0032 learns that 5.4.4 is the first release with the docs, the tests and the fixes', 'A reader of UP-0002, UP-0020 or UP-0039 learns that 5.5.0-RC1 is the first release with the fix', and 'The Waits table holds no row whose condition is met by 5.4.4 or 5.5.0-RC1'"
---

# Quick task 270101-lrg: Verification Report

**Goal:** each of the 14 upstream records outside GSD that this task owns says what is true on 2027-01-01, where the
record is not closed. The other open records outside GSD that the first round found out of date belong to quick task
270101-mvx.
**Verified:** 2027-01-01T09:59:37Z
**Status:** passed
**Re-verification:** Yes, after commit `c6f94564` and the merge of `origin/main` (`5bcca0ae`)
**Verified tree:** branch `gsd/phase-4-recheck-upstream-records`, HEAD `5bcca0ae`, base `1fd75301`

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| G | Each of the 14 records that is not closed says what is true on 2027-01-01 | VERIFIED | Truths 1 to 8; UP-0015 no longer states which image the catalog pins |
| 1 | UP-0019: mise retries 618 since 2026.12.0, CI runs on such a version, record closed | VERIFIED | mise#16283's merge commit is in v2026.12.0; `min_version` 2026.12.0 came with #104 on 2026-12-08, now 2026.12.17; local reproduction with mise 2026.12.23 in an isolated home gave GET 618, GET 200, installed; the logs of the 10 failed `ci.yml` runs since 2026-12-08 (latest attempt) hold no checksum mismatch |
| 2 | UP-0014: #5124 rejected, #5422 and its milestone, steps, comment never published | VERIFIED | #5124 closed unmerged 2026-12-17 with the stated reason; #5422 open, Release 5.6.0, adds `InjectEntity` `defaultState`, does not touch `EntityCreator.java` |
| 3 | The Javadoc finding survives in a pending todo with proof, recommendation, decider | VERIFIED | The sentence is at lines 52-53 of `EntityCreator.java` at `axon-5.4.4`, `axon-5.5.0-RC1` and `main`; #5422 edits `entity-creator.adoc` |
| 4 | UP-0010: no bundle supports the build's Kotlin, action runs the newest, which issue tells | VERIFIED | `defaults.json` at `536ab0cf` names bundle 2.27.7, the newest; its docs read 1.8.0 to 2.4.2x; codeql#23167 and #23511 open. The sources of the check of 2026-11-25 now follow that check |
| 5 | UP-0016: 2.1.0, no blocker, defect stays when #9981 closes | VERIFIED | #7531 milestone 2.1.0 since 2026-12-24; #9676 closed 2026-12-10; `EnvironmentAware.kt` at alpha.8 registers no plugin; #10045 says it "fixes the rule, not the root cause" |
| 6 | UP-0018, UP-0026: RC1 has the fix, 5.4.4 not, wait for final 5.5.0; UP-0021 points to UP-0026 | VERIFIED | Both merge commits are in `axon-5.5.0-RC1` and not in `axon-5.4.4`; constructors carry `@Nullable` at RC1 only; `AsyncRetryScheduler.java` differs at RC1; UP-0021 no longer says "main only". The records credit nobody with the wait, see Notes |
| 7 | UP-0007: planned release of today; UP-0009: cause that npm and the Yarn repository show | VERIFIED | axoniq-framework#812 moved to Release 5.7.0 on 2026-12-31; libzip 3.2.2 published by `arcanis` without attestation, 3.2.1 by `yarnbot`; `2eb9830716` is in `master` with `npmPublishProvenance: true`; comment 8154915282 says what the record says |
| 8 | Records that are right keep their text, and the SUMMARY says on what evidence | VERIFIED | UP-0003, 0005, 0008 and 0017 have no diff against `1fd75301`. UP-0015, named by the plan among them, was not right and was corrected, which the SUMMARY says. The evidence line on UP-0003 now matches the blobs |
| 9 | SUMMARY names answers waiting and removable workarounds, or says none | VERIFIED | Says none; the latest comments read on the threads ask us nothing |

**Score:** 10/10 truths verified (0 present, behavior-unverified)

## Deferred Items

| # | Item | Addressed In | Evidence |
|---|------|--------------|----------|
| 1 | UP-0032 waits for a release that 5.4.4 already is; UP-0002, UP-0020, UP-0039 do not name 5.5.0-RC1; the Waits rows of UP-0032 and UP-0039 | Quick task 270101-mvx | Its PLAN must-haves. Its branch holds no commit of it yet |

## Advisory (New Scope, Unevidenced)

None.

## Changes of commit `c6f94564`

| File | Change | Result |
|------|--------|--------|
| `docs/upstream/0015-conflict-read-before-visibility.md` | The sentence on the catalog pin is gone, `updated` moved | Holds; the `UPSTREAM: UP-0015` marker is still in `DecisionCaptureEngine.kt` |
| `docs/upstream/0010-codeql-kotlin-extractor.md` | The new paragraph follows the older sources | Holds |
| `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` | G1 and G2 wait for the final 5.5.0, agreed on 2026-12-25; RC1 named | Holds: 5.4.4 lacks the fixes of UP-0018 and UP-0026 |
| `.planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md` | A pin without the fix means the todo waits, not that the status is wrong | Holds, and agrees with `fixed-upstream` |

## Notes

- **Credit for the wait.** The author accepted the wait for Axon 5.5.0 on 2026-12-25 as our recommendation (stated by the
  orchestrator). An accepted recommendation is not credited to the author, so UP-0018 and UP-0026 are right without the
  words "By the author's decision". The PLAN still asks for them. Not a gap. The first report repeated an earlier
  statement that the author had made no such decision, which was wrong.
- **Merge of `origin/main` (#418, #419).** Of the covered files only the work plan changed, by the Waits row of UP-0043,
  a GSD record outside this task. No truth depends on another file of the merge.
- **Shared file.** Quick task 270101-mvx also edits the Waits table of the work plan, which is among the covered files.
  Once both changes meet in one tree, this report reads as stale.

## Info

- UP-0026: RC1 meets its Removal criteria as written; the wait for the final 5.5.0 is stated only in the dated State
  paragraph, and UP-0021's "Until then" points at those criteria.
- UP-0018, section Upstream issue draft, still says the workaround stays "until an Axon Framework release contains the
  fix, as the removal criteria say", which no longer matches the new criteria sentence.
- UP-0010: the second form of its first criterion names a recipe for "Kotlin 2.4" (copied from ADR-0002) while the
  build is on 2.5.0. Predates this task.
- UP-0016: the report detekt#9981 is named under Upstream issue draft, not under Prior reports.
- UP-0019 is `workaround-removed` with `workaround: false`. ADR-0013 and its check allow it, though its lifecycle names
  no closing state for a record that never had a workaround.

## Artifacts, links, scope

| Check | Result |
|-------|--------|
| `verify.artifacts` on the plan | 10/10 passed |
| `verify.key-links` on the plan | 2/2 verified (UP-0014 to the todo, UP-0021 to UP-0026) |
| `git diff --name-status 1fd75301 c6f94564` | ten records `M`, the new todo `A`, the PLAN `A`, the work plan and the older todo `M` |
| Debt markers and local paths in the added lines | none |
| UPS-01, UPS-03 | no drift: the records keep their front matter and sections, and the diff holds no upstream publication |

**ADR-0013 statuses** of the changed records are allowed by it. **Data-flow, probes:** not applicable (documentation
only). **Behavioral spot-check:** the 618 reproduction above. `checkUpstreamRecords`, `spotlessCheck` and the lint
without the shell tests (19 of 19) passed on `c6f94564`, run by the orchestrator, before the merge.

## Not checked

- The gates above were not repeated, and no Qodana ran.
- UP-0019: the counts of 236 jobs and 50 runs, and the earlier attempts of re-run CI jobs.
- UP-0003, UP-0015: whether Axon Server behaves as described; no server was started.
- UP-0007: the source of `SharedAxonServerContainer` was not read again; only the milestone changed in the record.
- The upstream sources were read in the first round, on the same day, and not read again.

---

_Verified: 2027-01-01T09:59:37Z_
_Verifier: Claude (gsd-verifier)_
