---
phase: quick-261229-q66
verified: 2026-12-29T13:39:00Z
status: passed
score: 10/10 must-haves verified
covered_files:
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261229-q66-record-the-merge-of-the-eventtag-docs-pu/261229-q66-PLAN.md"
  - ".planning/quick/261229-q66-record-the-merge-of-the-eventtag-docs-pu/261229-q66-SUMMARY.md"
  - ".planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md"
  - "docs/upstream/0004-tag-resolver-value-classes.md"
  - "docs/upstream/0032-tag-resolver-contract.md"
covered_digest: "v4:sha256:082810216c41db7534b60565f2e1aa78ac9d91e57506ce66de4c89c770ff48a1"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 261229-q66 Verification Report

**Goal:** UP-0032, UP-0004, unit U1, the waits rows U1 and U2 and the pending todo say what happened on 2026-12-29
around `@EventTag` and the Kotlin tag resolver, and what each open item waits for now.
**Verified:** 2026-12-29, on HEAD `16149351` (merge of `origin/main` at `d0aff450`), clean tree but for this report
**Status:** passed
**Re-verification:** A second, short pass. The first one ran on `f55d305c` and passed. This one checked the correction
commit `ea0ad957` against the sources and what the merge of #366 changed in the covered files.

The goal is achieved. No finding blocks it. Commit `ea0ad957` closes five findings of the first pass, and three stay
on purpose.

## Goal Achievement

### Observable Truths

| #   | Truth                                                                              | Status   | Evidence                                                                                                                                                                                                                                                                          |
| --- | ---------------------------------------------------------------------------------- | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | UP-0032 tells the merge of #5437, the suggestion that the code contradicts, the reply | VERIFIED | Review 6542406855 is an approval by `smcvb`. Merge `2d23b7cd9a` at 09:44. The merged `EventTag.java` says "null or empty, no tag will be created". Comment ids r5084250241 and r5084534236 match author and content.                                                               |
| 2   | UP-0032 gives milestone, assignees, priorities, consent, #5439, no own fix          | VERIFIED | Issue timelines of #5432 to #5436: all set on 2026-12-29, Release 5.4.4, `aanbrn` and `smcvb`, priorities as written. Comment 8181469424 and forum post 6 are by `smcvb`. #5439 opened 10:54:21Z for `main`, Release 5.5.0; its diff covers the five cases and the empty text. |
| 3   | UP-0032 says #5440 brought docs and fixes into `axon-5.4.x`                          | VERIFIED | #5440 merged at 12:17:36Z as `b3bcd99f27` into `axon-5.4.x`, contained in that branch; its diff holds the five fixes and the corrected sentence.                                                                                                                                 |
| 4   | Symptom and Root cause tell the missing contract as the past, no release has it      | VERIFIED | Lines 27-31 and 96-97. The newest release is `axon-5.4.3` of 2026-12-08.                                                                                                                                                                                                            |
| 5   | The end of UP-0032 names what is left, nothing waits for the review of #5437        | VERIFIED | Lines 638-642. #5439 is open with `schananas`, `hatzlj` and `MateuszNaKodach` requested.                                                                                                                                                                                           |
| 6   | UP-0004 Contract describes `c74a511d22` and the two limits                           | VERIFIED | `c74a511d22` is the head of #5387; CI green on JDK 21 and 25.                                                                                                                                                                                                                      |
| 7   | UP-0004 tells the first `box-impl` answer as the past and the corrected point        | VERIFIED | Published r5080443238 and r5084410954 read back; the summary of both is accurate.                                                                                                                                                                                                  |
| 8   | UP-0004 says #5387 has to take in #5439 and names the two files                      | VERIFIED | Trial merge of `c74a511d22` and `9e21e134f5` reproduced in a temporary object store: exactly `AnnotationBasedTagResolver.java` and `AnnotationBasedTagResolverTest.java` conflict.                                                                                                |
| 9   | Row U1 and the todo name the same open conditions, the todo says why it stays        | VERIFIED | Work plan line 790; todo, section "The docs are merged (2026-12-29)".                                                                                                                                                                                                              |
| 10  | Row U2 names both conditions of #5387                                                | VERIFIED | Work plan line 791.                                                                                                                                                                                                                                                                |

**Score:** 10/10 truths verified (0 present, behavior-unverified)

Other claims checked: run 28 (the CodeRabbit review record has head `77ced6d40f`, comparison base `cb1a4df1a1`, and the
output has no verified and one unverified finding; the CLI pin is that of runs 26 and 27); the files of `77ced6d40f`
and `c74a511d22` differ in one KDoc comment; the requested reviewers of #5387; #4735 is open in Release 5.6.0; "Opus
reviewed the patch before its first commit" (the subagent run "Fact review of resolver fix" ran on `claude-opus-5-6`
from 08:57Z to 09:26Z, and the commit is of 09:38Z).

The merge of #366 changed unit G9 of the work plan only. Unit U1 and the rows U1 and U2 read as before.

### Required Artifacts

| Artifact                                                                                                  | Status   | Details                                        |
| --------------------------------------------------------------------------------------------------------- | -------- | ---------------------------------------------- |
| `docs/upstream/0032-tag-resolver-contract.md`                                                             | VERIFIED | `verify.artifacts` 4/4; content read and checked |
| `docs/upstream/0004-tag-resolver-value-classes.md`                                                        | VERIFIED | As above                                       |
| `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`                                                 | VERIFIED | As above                                       |
| `.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md`       | VERIFIED | As above                                       |

### Key Link Verification

| From    | To      | Via                                    | Status |
| ------- | ------- | -------------------------------------- | ------ |
| UP-0004 | UP-0032 | Paragraph on what #5387 waits for      | WIRED  |
| Work plan | UP-0032 | Unit U1 and its waits row            | WIRED  |

Data-flow trace, probes and behavioural spot-checks: not applicable, documents only.

### Gates

| Check                                                                 | Result                                                                                               |
| --------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| Text check of the plan over `docs/upstream` and `.planning`, run here  | `32 texts, 2 wrong`: B8 and B9, which `ea0ad957` rewrote on purpose. The other 30 are as it expects       |
| `checkUpstreamRecords`, `spotlessCheck` on this content                | Reported as passed by the orchestrator; Gradle was not run here                                      |
| Lint                                                                  | The orchestrator runs it after this record; on `f55d305c` 17 steps passed without the shell tests    |
| Shell tests                                                           | Reported as passed at `6a354d79`                                                                     |

### Correction Commit `ea0ad957`

| Changed text                                                                 | Checked against                                                                  | Result   |
| ---------------------------------------------------------------------------- | -------------------------------------------------------------------------------- | -------- |
| UP-0004 line 3820: the reply reports the failure on full value classes        | The published reply r5084410954                                                  | Accurate |
| UP-0004 line 3835: "a local version whose files differ only in a comment"     | `git diff 77ced6d40f c74a511d22` in the upstream clone                           | Accurate |
| UP-0032 lines 265-267: the matrix shows core before #5392                     | The probe commit `a43b1e85c1`; four classification rows name #5392               | Accurate |
| UP-0032 line 322: the sentence on a repeated search is gone                   | The section Upstream issue draft still records the search right before the post  | Accurate |
| UP-0032 lines 364-365: the post groups and shortens the questions             | The published body of topic 6865 in the record                                   | Accurate |

### Requirements Coverage

| Requirement | Status    | Evidence                                                                                |
| ----------- | --------- | --------------------------------------------------------------------------------------- |
| UPS-01      | SATISFIED | Both records carry the current upstream links and state; both stay `reported`           |
| UPS-03      | SATISFIED | The published replies are recorded with their links; nothing was written upstream here  |

### ADR-0029 review questions

UP-0004, UP-0032 and the work plan answer yes to questions 1, 2, 3 and 5. The links between the two records are links
out of records, so they form no cycle. Question 4 has one weak point for the UP-0032 title and the todo title (rows 1
and 2 below). The dated section on the merge stands where the section of 2026-12-28 does.

## Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` marker in the added lines. The findings of the first pass on UP-0032 lines 266, 321
and 364 and on UP-0004 lines 3820 and 3835 are closed by `ea0ad957`. What stays was kept on purpose and blocks nothing.

| #   | File                                                                  | Line  | Finding                                                                                      | Why it stays                                                    | Severity |
| --- | --------------------------------------------------------------------- | ----- | -------------------------------------------------------------------------------------------- | --------------------------------------------------------------- | -------- |
| 1   | `docs/upstream/0032-tag-resolver-contract.md`                         | 23    | The title says "has no written contract", which now holds for releases only                  | Kept on purpose, as the plan says                               | Info     |
| 2   | `.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-...` | 3, 15 | The title and "## Problem" say in the present tense that there is no explicit contract       | The last section of a todo carries its state (orchestrator)     | Info     |
| 3   | `261229-q66-SUMMARY.md`                                               | 140   | "Observed and left as it is: ... Gray zones surface" is overtaken by commit `393b75a8`       | History of the executor's run (orchestrator)                    | Info     |

Checked and not findings: no text still says that #5437 waits, that this project fixes one of the five cases, or that
`50420a8bbf` is the published head. Unit U2 (work plan line 617) names `50420a8bbf` as what was done on 2026-12-29,
which is history. The present-tense code description under Root cause of UP-0032 is framed at lines 43-44 as that of
the probed commit.

## Human Verification Required

None. The author's reading at the pull request approval stays where clarity is confirmed (ADR-0044).

---

_Verifier: Claude (gsd-verifier)_
