---
phase: quick-261225-qlf
verified: 2026-12-25T13:17:08Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/settings.json"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/STRUCTURE.md"
  - ".planning/quick/261225-qlf-repoint-the-copies-and-citations-that-qu/261225-qlf-PLAN.md"
  - ".planning/quick/261225-qlf-repoint-the-copies-and-citations-that-qu/261225-qlf-SUMMARY.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt"
  - "docs/adr/0012-dependency-licence-policy.md"
  - "governance/governed-paths.txt"
covered_digest: "v4:sha256:87fc0f645731d089446e60888573601b0775744916391af0d3d0958079a5961f"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 7/8
  gaps_closed:
    - "Every line citation in .planning/todos/pending into a file that batch 261225-ky6 or this task changed names the lines that hold the cited content"
  gaps_remaining: []
  regressions: []
---

# Quick task 261225-qlf Verification Report

**Task goal:** every place outside the items of quick batch 261225-ky6 that copies or cites something the batch moved is
true again.
**Verified:** 2026-12-25T13:17:08Z on HEAD `e98fc94d`
**Status:** passed
**Re-verification:** Yes, after the gap fix. The first run judged `8c34b415`.

`git diff 8c34b415 e98fc94d` changes three pending todos and adds one section to the SUMMARY. No code, governance,
settings, map or ADR file differs, so the evidence for truths 1 to 4 and 6 to 8 is kept from the first run.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The governed list and the ask rules name `JavaVersionFile.kt` and `MajorVersion.kt` next to `SecureXml.kt` | VERIFIED (kept) | `governed-paths.txt:177-179`; two rules in `.claude/settings.json`; gate of task 1 rc 0 |
| 2 | `STRUCTURE.md` names the files of the root package and places no XML reader in `qodana/` | VERIFIED (kept) | Line 113 names exactly the four files of the package |
| 3 | `CONCERNS.md` cites the licence check, and `.claude/CLAUDE.md` is the generator's output | VERIFIED (kept) | `courses.licences.gradle.kts:30-39`; lint step `claude-md` ok again on this HEAD |
| 4 | ADR-0012 states no count of test cases and no count or list of exceptions | VERIFIED (kept) | Whole file read against `dependency-licences.json` |
| 5 | Every line citation of the pending todos into a changed file names the cited lines | VERIFIED (re-run) | See the citation sample below |
| 6 | The wrong-`.nvmrc` case fails when the version probe fails | VERIFIED (kept) | Scratch clone: passes as is, fails at `FormattingFunctionalTest.kt:80` with the fault planted |
| 7 | A case fails when a fence line inside an HTML comment opens a fence | VERIFIED (kept) | Passes as is, fails at `PrTemplateCheckFunctionalTest.kt:116` with the fault planted |
| 8 | No production code of build-logic changes | VERIFIED (kept) | `build-logic/src/main` equals 140733e8, and the new commit touches only planning files |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### The closed gap

| Citation | Now | Check at `e98fc94d` |
|----------|-----|---------------------|
| `CONCERNS.md:148` in the performance todo, twice | `:142` | line 142 names `docs/performance.md` |
| `STATE.md:179` in the milestone todo | no line number | no pending todo cites a line of `STATE.md` |
| ADR-0010 `:91` and `:108` in the two-amendments todo, `files:` list and text | `:93` and `:110` | each line equals line 91 and 108 of 245e3001 |

### Citation sample (re-run)

743 citations in the 96 pending files, 134 into files that differ between 245e3001 and HEAD, none past the end of its
file. 124 compared pairs hold the same text as at 245e3001. The other differences were judged in the first run and their
inputs did not change: the corrected off-by-one `courses.governance.gradle.kts:188-195`; the blocks of `AdrCheck.kt`,
`UpstreamRecordCheck.kt` and `courses.root.gradle.kts` that changed inside; the planned removal of `NoticeCheck.kt:67`;
and a `:97-98` that the script reads as `settings.json` but that the todo means for the unchanged `AskRulesCheck.kt`.

### Artifacts, Key Links and Broad Checks

| Check | Result | Status |
|-------|--------|--------|
| `verify.artifacts` / `verify.key-links` (kept) | 6 of 6, 3 of 3 | PASS |
| `./gradlew build` on `8c34b415` (kept: no Gradle input changed) | BUILD SUCCESSFUL, 311 tasks, rc 0 | PASS |
| Full `scripts/lint.sh` on `8c34b415` (orchestrator's run) | 18 of 18 steps passed | PASS |
| `scripts/lint.sh editorconfig reuse typos vale claude-md link-cycles link-anchors` on `e98fc94d` | 7 of 7 steps passed | PASS |

Qodana is run by the orchestrator and is not judged here. No probes are declared.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AIDEV-06 | SATISFIED | truth 1 |
| INFRA-12 | SATISFIED | truths 6 and 7 |
| CICD-09 | SATISFIED | truth 4; the policy and its checks are unchanged |

### ADR-0029 review questions per changed artifact

| Artifact | Answers |
|----------|---------|
| `governance/governed-paths.txt` | 1 and 4 yes; 2 and 3 no for the restated ADR-0041 scope, the grammar and the consumer list, which predate the task and have pending todos |
| `.claude/settings.json`, `STRUCTURE.md`, `CONCERNS.md` | yes to all four |
| `docs/adr/0012-dependency-licence-policy.md` | yes to all four. It still writes the `allowed` identifiers that the JSON holds, as the text of decision D-31 |
| the pending todos of both commits | yes to all four |
| the two functional test classes | yes to all four |

### Anti-Patterns Found

None. The new commit adds no debt marker.

### Advisory (New Scope, Unevidenced)

None.

### Warnings

None open. The uncommitted records in the lane (the VERIFICATION files of 261225-ky7, ky8 and kya and one line of the
work plan note) are the orchestrator's and are not part of HEAD.

---

_Verified: 2026-12-25T13:17:08Z_
_Verifier: Claude (gsd-verifier)_
