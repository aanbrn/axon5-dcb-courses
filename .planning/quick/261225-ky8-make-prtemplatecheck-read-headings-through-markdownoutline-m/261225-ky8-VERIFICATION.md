---
phase: quick-261225-ky8
verified: 2026-12-25T13:11:03Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - .planning/quick/261225-ky8-make-prtemplatecheck-read-headings-through-markdownoutline-m/261225-ky8-PLAN.md
  - .planning/quick/261225-ky8-make-prtemplatecheck-read-headings-through-markdownoutline-m/261225-ky8-SUMMARY.md
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
covered_digest: "v4:sha256:ecb2f243d7f2191fc3ede9d538057bcb8bd2dd5bac86fec20592ed0d7a3fd974"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 6/6
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick 261225-ky8: one Markdown heading reader for the document checks, Verification Report

**Goal:** `MarkdownOutline` is the only code in build-logic that decides what a Markdown heading is, with a start line
and HTML comment skipping, and `PrTemplateCheck` holds no heading or fence parsing of its own, proven by tests with a
fenced heading and a commented heading.

**Verified on:** HEAD `8c34b415` (item commit `f6979c09`).
**Status:** passed, no warnings.
**Re-verification:** Yes. The report on `468d58bd` went stale after the follow-up task 261225-qlf and the merge of
`origin/main`.

## What Changed Since `468d58bd`

Among the covered sources only `PrTemplateCheckFunctionalTest.kt` differs: it gained the test
`a fence line inside an HTML comment does not hide the headings after it` (line 110). The four main files, the other two
test classes and the plan are unchanged, and so is every file under `build-logic/src/main`. The follow-up and the merge
also touched `docs/adr/0010`, `docs/adr/0012` and `docs/upstream/0022`, which the document checks read.

The new test answers the earlier warning. With a fence opened by a line inside a comment (fault m4), it fails, and it is
the only one of the 12 tests of the class that does.

## Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | `MarkdownOutline.kt` is the only main source of build-logic that parses headings, code fences or HTML comment blocks of a Markdown text | VERIFIED | Re-run: the plan's grep gate passes (rc 0), and no build-logic main source changed. Kept: `PrTemplateCheck.kt:41-44`, `AdrCheck.kt:168` and `UpstreamRecordCheck.kt:515` call `MarkdownOutline.headings`, and the template scanner is gone. |
| 2   | A heading inside a code fence or an HTML comment of the template does not count, and `checkPrTemplate` names the missing section | VERIFIED | Re-run: the 12 template tests pass, `:83` among them. Kept: it fails when comment skipping is removed (m1). |
| 3   | A fence of the template ends only at its own marker | VERIFIED | Re-run: `:98` passes. Kept: it fails on the old sources and on a short closing line (m2). |
| 4   | A required ADR section that stands only inside an HTML comment is reported missing | VERIFIED | Kept, inputs unchanged: `AdrCheckFunctionalTest.kt:299` fails on the old sources and on m1. The lane build of this HEAD runs `:build-logic:check` successfully. |
| 5   | The ADR and upstream checks report an empty section on its line in the file | VERIFIED | Kept, inputs unchanged: `AdrCheckFunctionalTest.kt:250` and `UpstreamRecordCheckFunctionalTest.kt:119` fail when the start line is ignored (m3). |
| 6   | `checkPrTemplate`, `checkAdrs` and `checkUpstreamRecords` pass on the repository documents | VERIFIED | Re-run evidence: the lane build log of this HEAD holds all three tasks and ends `BUILD SUCCESSFUL in 4m 59s`, `build rc 0`. |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

## Artifacts, Key Links and Requirements

Kept, since the main files are unchanged: all artifacts exist, are substantive and are wired, and the three planned key
links hold. INFRA-12 and GH-08 are satisfied for this item.

## Behavioral Spot-Checks and Planted Faults

| Run | HEAD | Result | Evidence state |
| --- | ---- | ------ | -------------- |
| template tests and the three checks, scratch clone | `8c34b415` | 12 tests, 0 failures, rc 0 | new |
| m4, a fence line inside a comment opens a fence, template tests | `8c34b415` | 1 of 12 failed, the new test | new |
| the three test classes | `468d58bd` | 66 tests, 0 failures | kept |
| main files at `f6979c09~1` with the new tests | `468d58bd` | 2 failed, the two tests of the item | kept |
| m1, no comment skipping | `468d58bd` | 2 failed | kept |
| m2, a short fence line closes a longer fence | `468d58bd` | 1 failed | kept |
| m3, start line ignored | `468d58bd` | 2 failed | kept |

## Findings

**Info: heading readers outside build-logic that the SUMMARY does not name** (kept, these files are unchanged; none can
use a class of the included build)

- `scripts/upstream/changed-dependencies.sh:199-209` reads the title and `Removal criteria` of the same upstream records
  as `checkUpstreamRecords`, with no fence or comment skipping.
- `scripts/adr/check-coming-from-aggregates.sh:43-83` reads ADR headings the same way.
- `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt:34-35`
  reads the headings of the requirements file.
- `scripts/lib/markdown-links.awk:115-140` holds a second fence rule (CommonMark, closing run at least as long).

## ADR-0029 Review Questions

Kept for the main files. The changed test class still proves only its own check: yes to all four.

The source todo of this item now lies in `.planning/todos/completed/`, and the helper-file todo cites the current lines.
No human verification is needed.

---

_Verified: 2026-12-25T13:11:03Z_
_Verifier: Claude (gsd-verifier)_
