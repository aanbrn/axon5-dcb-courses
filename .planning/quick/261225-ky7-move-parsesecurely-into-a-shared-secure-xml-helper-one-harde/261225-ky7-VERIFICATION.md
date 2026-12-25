---
phase: quick-261225-ky7
verified: 2026-12-25T12:04:34Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/settings.json"
  - ".planning/quick/261225-ky7-move-parsesecurely-into-a-shared-secure-xml-helper-one-harde/261225-ky7-PLAN.md"
  - ".planning/quick/261225-ky7-move-parsesecurely-into-a-shared-secure-xml-helper-one-harde/261225-ky7-SUMMARY.md"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/SecureXml.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaAttributeRules.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaEntryPointRules.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileRules.kt"
  - "governance/governed-paths.txt"
covered_digest: "v4:sha256:d6ee9431213c2bd68b01ceb6b083fde97300a908c66db73a7100c39dcab6e5fc"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261225-ky7: Shared secure-XML helper Verification Report

**Item goal:** one hardened XML parser lives in `SecureXml.kt` of the root `buildlogic` package, which owns it; the
qodana, detekt and coverage packages import it from there, so no package depends on qodana for it; `SecureXml.kt` is a
governed path with its ask rule; a functional test proves that a document with a DOCTYPE still fails.
**Verified:** 2026-12-25T12:04:34Z on HEAD `468d58bd` (item commit `93d4a560`)
**Status:** passed
**Re-verification:** No, initial verification

In the table, `B` is `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic`.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `SecureXml.kt` is the only main-source file of build-logic that creates an XML parser, and `parseSecurely` keeps every hardening feature | VERIFIED | A search of all `*.kt` and `*.kts` for parser factories finds one in the main sources, `B/SecureXml.kt:22`. `git diff -M --numstat 245e3001 HEAD` shows one rename from `qodana/QodanaXml.kt`, 1 added and 17 deleted: the package line and the attribute rule |
| 2 | The qodana, detekt and coverage packages import the two helpers from the root package, and no other package under `buildlogic` imports from qodana | VERIFIED | Imports at `QodanaProfileCheck.kt:4`, `QodanaProfileRules.kt:4`, `QodanaEntryPointRules.kt:4`, `StaleSuppressionCheck.kt:4-5`, `CoverageTiers.kt:4-5`. No file under `B` imports `buildlogic.qodana.*`; the one importer is the plugin `courses.governance.gradle.kts:15`, which registers the task |
| 3 | A Qodana profile, an entry-point list and a Kover report with a DOCTYPE still fail | VERIFIED | The 3 DOCTYPE tests pass on HEAD. With `disallow-doctype-decl` set to `false` in a scratch clone, all 3 fail (`3 tests completed, 3 failed`) |
| 4 | `SecureXml.kt` has its own governed entry and ask rule in the commit that creates it, and `checkClaudeAskRules` passes | VERIFIED | Commit `93d4a560` adds `governance/governed-paths.txt:176` and the rule in `.claude/settings.json`. The shell matcher of the hooks matches the path by that entry. With the ask rule removed in the clone, `checkClaudeAskRules` fails and names it |
| 5 | The attribute rule stays in the qodana package in `QodanaAttributeRules.kt`, and `QodanaXml.kt` is gone | VERIFIED | `attributeProblems` and the private `attributeMap` are unchanged in body; `QodanaXml.kt` does not exist; `qodana/**` governs the new file |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
|----------|----------|--------|---------|
| `B/SecureXml.kt` | hardened parser and element walk | VERIFIED | 44 lines, used by three packages |
| `B/qodana/QodanaAttributeRules.kt` | exact-attribute-set rule | VERIFIED | used by the profile and entry-point rules |
| `governance/governed-paths.txt` | governed entry | VERIFIED | line 176, once; comment at lines 170-173 updated |
| `.claude/settings.json` | ask rule | VERIFIED | one `Edit(/.../SecureXml.kt)` rule |

### Key Link Verification

| From | To | Status |
|------|----|--------|
| `QodanaProfileCheck.kt` | `parseSecurely` | WIRED (lines 78-79) |
| `StaleSuppressionCheck.kt` | `parseSecurely`, `childElements` | WIRED (lines 74-77) |
| `CoverageTiers.kt` | `parseSecurely`, `childElements` | WIRED (lines 116, 186) |
| `.claude/settings.json` | `governed-paths.txt` | WIRED, checked from entry to rule (see Info 2) |

### Behavioral Spot-Checks

All Gradle runs of this verification used a scratch clone of HEAD, so the lane worktree was not touched.

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| DOCTYPE rejection | `./gradlew checkClaudeAskRules checkQodanaProfile :build-logic:functionalTest --tests '*DOCTYPE*'` | BUILD SUCCESSFUL, 3 tests, 0 failures; both checks and `compileKotlin` FROM-CACHE | PASS |
| Consumers unchanged, the `counter` rewrite included | `./gradlew :build-logic:functionalTest --tests '*CoverageTiersFunctionalTest' --tests '*QodanaProfileCheckFunctionalTest' --tests '*StaleSuppression*'` | BUILD SUCCESSFUL; 10, 33 and 6 tests, 0 failures, 0 skipped | PASS |
| Fault: ask rule removed | `./gradlew checkClaudeAskRules` | BUILD FAILED, `missing: Edit(/.../SecureXml.kt)` | guard works |
| Fault: governed entry removed, rule kept | `./gradlew checkClaudeAskRules` | BUILD SUCCESSFUL | by design, see Info 2 |
| Fault: DOCTYPE accepted | `./gradlew :build-logic:functionalTest --tests '*DOCTYPE*'` | BUILD FAILED, 3 of 3 tests failed | guard works |
| Broad checks | orchestrator's `./gradlew build` on this HEAD (`e4-build.log`) | `BUILD SUCCESSFUL in 13m 43s`, `build rc 0` | PASS |

Qodana and `scripts/lint.sh` belong to the orchestrator and were not run here.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-12 | SATISFIED for this item | the build passes with the moved parser and the DOCTYPE tests |
| AIDEV-06 | SATISFIED for this item | the parser stays governed |

### ADR-0029 review questions

- `SecureXml.kt`, `QodanaAttributeRules.kt`: yes to all four.
- `QodanaProfileRules.kt`, `QodanaEntryPointRules.kt`, the two governance files: yes to all four.
- `QodanaProfileCheck.kt`, `StaleSuppressionCheck.kt`: question 2 no for the report-writing lines, which predate the
  item and belong to the pending todo "Share one helper file for build-logic task reports and file reads".
- `CoverageTiers.kt`: questions 1 and 4 no, predating the item, owned by the pending todo "Reduce CoverageTiers.kt to
  the coverage policy". The item removed one copy (the child-node walk in `counter`).

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` marker and no suppression in the files of the item.

Notes, none blocking:

1. Info. `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt:326-329`
   builds its own parser, which the PLAN records as deliberate (the Kover report names a DTD). Lines 334-336 also repeat
   the element-children walk of `childElements`, which the PLAN and SUMMARY do not mention. It is test code.
2. Info. `checkClaudeAskRules` requires a rule for every governed entry and allows further rules, so removing the entry
   alone passes it. This is the documented behaviour of `AskRulesCheck` and predates the item. The list itself is
   governed (`governance/**`). The PLAN's T-ky7-02 reads as if the check also proved the entry; the exact-line grep did.
3. Info. No functional test feeds a DOCTYPE to the detekt report path. It calls the same `parseSecurely`, and the goal
   asks for one proving test; three exist.

### Places left for the follow-up task

The line shifts listed in the SUMMARY were compared line by line between `245e3001` and `93d4a560` and are correct. A
search for line citations of the touched files found no further one that this item made stale.

### Human Verification Required

None.

### Gaps Summary

No gaps. The item goal holds on HEAD `468d58bd`.

---

_Verified: 2026-12-25T12:04:34Z_
_Verifier: Claude (gsd-verifier)_
