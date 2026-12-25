---
phase: quick-261225-ky8
verified: 2026-12-25T12:07:21Z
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
covered_digest: "v4:sha256:f6fea7463eb4122072ea23651f31c5a96bf715c284ea4825cb318e9e8d1fe95c"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261225-ky8: one Markdown heading reader for the document checks, Verification Report

**Goal:** `MarkdownOutline` is the only code in build-logic that decides what a Markdown heading is, with a start line
and HTML comment skipping, and `PrTemplateCheck` holds no heading or fence parsing of its own, proven by tests with a
fenced heading and a commented heading.

**Verified on:** HEAD `468d58bd` (item commit `f6979c09`; no later commit touches `documents/`).
**Status:** passed, with one test-coverage warning.
**Re-verification:** No, initial verification.

## Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | `MarkdownOutline.kt` is the only main source of build-logic that parses headings, code fences or HTML comment blocks of a Markdown text | VERIFIED | The plan's grep gate passes (rc 0). A wider search of `build-logic/src/main` finds no other heading, fence or comment block parser. `PrTemplateCheck.kt:41-44` calls `MarkdownOutline.headings` with `startLine = 1`, keeps level 2 and maps to text; `templateHeadings` and its five constants are gone. `AdrCheck.kt:168` and `UpstreamRecordCheck.kt:515` pass `front.body` and `front.bodyStartLine`. |
| 2   | A heading inside a code fence or an HTML comment of the template does not count, and `checkPrTemplate` names the missing section | VERIFIED | `PrTemplateCheckFunctionalTest.kt:83` passes; it fails when comment skipping is removed (planted fault m1). |
| 3   | A fence of the template ends only at its own marker | VERIFIED | `PrTemplateCheckFunctionalTest.kt:98` passes; it fails on the old sources and when a three-character line closes a longer fence (m2). |
| 4   | A required ADR section that stands only inside an HTML comment is reported missing | VERIFIED | `AdrCheckFunctionalTest.kt:299` passes; it fails on the old sources and on m1. |
| 5   | The ADR and upstream checks report an empty section on its line in the file | VERIFIED | `AdrCheckFunctionalTest.kt:250` (line 17) and `UpstreamRecordCheckFunctionalTest.kt:119` (line 14) pass; both fail when the start line is ignored (m3). |
| 6   | `checkPrTemplate`, `checkAdrs` and `checkUpstreamRecords` pass on the repository documents | VERIFIED | The orchestrator's `./gradlew build` log runs all three and ends `BUILD SUCCESSFUL in 13m 43s`, `build rc 0`. |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

## Artifacts and Key Links

The four main files and the functional test classes exist, are substantive and are wired: `checkPrTemplate`,
`checkAdrs` and `checkUpstreamRecords` run the tasks, and each task calls `MarkdownOutline.headings`. The `contains`
strings of the plan are present. All three planned key links are wired. No data-flow trace applies to these checks.

## Behavioral Spot-Checks and Planted Faults

All in a scratch clone of `468d58bd`, since removed. Command per run: `./gradlew :build-logic:functionalTest
--tests '*AdrCheckFunctionalTest' --tests '*UpstreamRecordCheckFunctionalTest'
--tests '*PrTemplateCheckFunctionalTest' --no-daemon`.

| Run | Fault | Result | Meaning |
| --- | ----- | ------ | ------- |
| head (with the three checks) | none | 66 tests, 0 failures | pass |
| red-old-main | the four main files at `f6979c09~1` | 66 tests, 2 failed, the two new ones | the SUMMARY's red run is confirmed |
| m1 | no comment skipping | 2 failed (template and ADR comment tests) | guarded |
| m2 | a short fence line closes a longer fence | 1 failed (longer fence test) | guarded |
| m3 | start line ignored | 2 failed (both empty section tests) | guarded |
| m4 | a fence line inside a comment opens a fence | 66 tests, 0 failures | **not guarded**, see warning |

One earlier run of the same tests in the lane worktree failed with `NoSuchFileException ...
build-logic/build/test-results/functionalTest/binary/in-progress-results-generic.bin`. Another Gradle run of
`:build-logic:functionalTest` was active in the same worktree, so this is an output directory collision and not a fault
of the item. The scratch clone runs above are the evidence.

## Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| INFRA-12 | SATISFIED for this item | truths 4, 5, 6 |
| GH-08 | SATISFIED for this item | truths 2, 3, 6 |

## Findings

No debt markers and no stubs in the seven changed files.

**Warning**

- `MarkdownOutline.kt:13-14` promises that fence lines inside a comment mean nothing, and `:45-46` does so, but no test
  holds it: fault m4 leaves all 66 tests green. The template is full of comments, so a regression here would hide the
  real headings behind a commented fence example. It would fail closed (a section reported missing). It is not one of
  the plan's truths. A case with a lone fence line inside a comment would pin it.

**Info: heading readers outside build-logic that the SUMMARY does not name** (none can use a class of the included
build, and the item covers build-logic only)

- `scripts/upstream/changed-dependencies.sh:199-209` reads the title and `Removal criteria` of the same upstream records
  as `checkUpstreamRecords`, with no fence or comment skipping.
- `scripts/adr/check-coming-from-aggregates.sh:43-83` reads ADR headings the same way.
- `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt:34-35`
  reads the headings of the requirements file.
- `scripts/lib/markdown-links.awk:115-130` holds a second fence rule (CommonMark, closing run at least as long).

`ToolingTableCheck.kt:86-103` reads table rows of `docs/tooling.md` without skipping fences or comments. It decides
nothing about headings and the item did not change it.

## ADR-0029 Review Questions

| Artifact | Answers |
| -------- | ------- |
| `MarkdownOutline.kt` | yes to all four within build-logic |
| `PrTemplateCheck.kt` | 1, 3, 4 yes; 2 no for the report writing and JSON read lines, owned by the pending helper-file todo |
| `AdrCheck.kt`, `UpstreamRecordCheck.kt` | 3 yes; the no answers are owned by the pending numbered-record todo |
| the three functional test classes | yes to all four |

## Notes for the Orchestrator

The SUMMARY's new line numbers for the helper-file todo are correct (`PrTemplateCheck.kt:55-63` and `:84`). The source
todo of this item still cites the old lines, which the planned follow-up covers. No human verification is needed.

---

_Verified: 2026-12-25T12:07:21Z_
_Verifier: Claude (gsd-verifier)_
