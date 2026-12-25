---
phase: quick-261225-ky7
verified: 2026-12-25T13:10:59Z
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
covered_digest: "v4:sha256:0079f6c483473bc4f4358182110e0f84de055ad87c1a6b6f9aa1a1fcf037c0ad"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 5/5
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick 261225-ky7: Shared secure-XML helper Verification Report

**Item goal:** one hardened XML parser lives in `SecureXml.kt` of the root `buildlogic` package, which owns it; the
qodana, detekt and coverage packages import it from there, so no package depends on qodana for it; `SecureXml.kt` is a
governed path with its ask rule; a functional test proves that a document with a DOCTYPE still fails.
**Verified:** 2026-12-25T13:10:59Z on HEAD `8c34b415` (item commit `93d4a560`)
**Status:** passed
**Re-verification:** Yes. The first report (HEAD `468d58bd`) went stale after the follow-up task 261225-qlf and the
merge of `origin/main`.

In the tables, `B` is `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic`.

## What changed since `468d58bd`

Of the covered code and governance files, `git diff 468d58bd 8c34b415` shows changes in two only:

- `governance/governed-paths.txt`: entries for `B/JavaVersionFile.kt` and `B/MajorVersion.kt`, and a reworded comment
  that still names `SecureXml` among the files listed by themselves.
- `.claude/settings.json`: the two matching ask rules.

The main sources of build-logic and the coverage, qodana and detekt functional tests are unchanged. The evidence that
depends only on them is kept from the first verification and marked "kept" below.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `SecureXml.kt` is the only main-source file of build-logic that creates an XML parser, and `parseSecurely` keeps every hardening feature | VERIFIED | Re-run: the only main-source factory is in `B/SecureXml.kt`. Kept: the rename from `qodana/QodanaXml.kt` is 1 added and 17 deleted lines |
| 2 | The qodana, detekt and coverage packages import the two helpers from the root package, and no other package under `buildlogic` imports from qodana | VERIFIED | Re-run: no file under `B` imports `buildlogic.qodana.*`. Kept: imports at `QodanaProfileCheck.kt:4`, `QodanaProfileRules.kt:4`, `QodanaEntryPointRules.kt:4`, `StaleSuppressionCheck.kt:4-5`, `CoverageTiers.kt:4-5` |
| 3 | A Qodana profile, an entry-point list and a Kover report with a DOCTYPE still fail | VERIFIED | Kept: the 3 DOCTYPE tests pass, and all 3 fail with `disallow-doctype-decl` set to `false` in a scratch clone. The full build on this HEAD passes with the test lanes run |
| 4 | `SecureXml.kt` has its own governed entry and ask rule in the commit that creates it, and `checkClaudeAskRules` passes | VERIFIED | Re-run: `governance/governed-paths.txt:179`, one ask rule, the hooks' matcher matches the path by that entry; `checkClaudeAskRules --rerun` passes in a clone of this HEAD and fails with `missing: Edit(/.../SecureXml.kt)` when the rule is removed. Kept: both arrived in `93d4a560` |
| 5 | The attribute rule stays in the qodana package in `QodanaAttributeRules.kt`, and `QodanaXml.kt` is gone | VERIFIED | Re-run: `qodana/**` governs the new file. Kept: the two functions are unchanged in body and `QodanaXml.kt` does not exist |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
|----------|----------|--------|---------|
| `B/SecureXml.kt` | hardened parser and element walk | VERIFIED | unchanged since the first report |
| `B/qodana/QodanaAttributeRules.kt` | exact-attribute-set rule | VERIFIED | unchanged since the first report |
| `governance/governed-paths.txt` | governed entry | VERIFIED | line 179, once |
| `.claude/settings.json` | ask rule | VERIFIED | one `Edit(/.../SecureXml.kt)` rule |

### Key Link Verification

| From | To | Status |
|------|----|--------|
| `QodanaProfileCheck.kt` | `parseSecurely` | WIRED (kept) |
| `StaleSuppressionCheck.kt` | `parseSecurely`, `childElements` | WIRED (kept) |
| `CoverageTiers.kt` | `parseSecurely`, `childElements` | WIRED (kept) |
| `.claude/settings.json` | `governed-paths.txt` | WIRED, re-run, checked from entry to rule (see Info 2) |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Ask rules match, this HEAD | `./gradlew checkClaudeAskRules --rerun` in a scratch clone | BUILD SUCCESSFUL | PASS |
| Fault: ask rule removed, this HEAD | `./gradlew checkClaudeAskRules` in the clone | BUILD FAILED, `missing: Edit(/.../SecureXml.kt)` | guard works |
| Broad checks, this HEAD | the full build of the lane (`qlf-build.log`) | `BUILD SUCCESSFUL in 4m 59s`, `build rc 0`; `checkClaudeAskRules` FROM-CACHE | PASS |
| DOCTYPE rejection (kept) | `:build-logic:functionalTest --tests '*DOCTYPE*'` | 3 tests, 0 failures | PASS |
| Consumers unchanged (kept) | the classes `CoverageTiersFunctionalTest`, `QodanaProfileCheckFunctionalTest`, `StaleSuppression*` | 10, 33 and 6 tests, 0 failures | PASS |
| Fault: DOCTYPE accepted (kept) | the DOCTYPE tests | 3 of 3 failed | guard works |

Qodana and `scripts/lint.sh` belong to the orchestrator and were not run here.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-12 | SATISFIED for this item | the build passes with the moved parser and the DOCTYPE tests |
| AIDEV-06 | SATISFIED for this item | the parser stays governed |

### ADR-0029 review questions

- `SecureXml.kt`, `QodanaAttributeRules.kt`: yes to all four.
- `QodanaProfileRules.kt`, `QodanaEntryPointRules.kt`, the two governance files: yes to all four. The reworded comment
  in `governed-paths.txt` names exactly the four files of its group that are listed by themselves.
- `QodanaProfileCheck.kt`, `StaleSuppressionCheck.kt`: question 2 no for the report-writing lines, which predate the
  item and belong to the pending todo "Share one helper file for build-logic task reports and file reads".
- `CoverageTiers.kt`: questions 1 and 4 no, predating the item, owned by the pending todo "Reduce CoverageTiers.kt to
  the coverage policy".

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` marker and no suppression in the files of the item (kept; the sources are
unchanged).

Notes, none blocking:

1. Info (kept).
   `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt:326-329` builds
   its own parser, which the PLAN records as deliberate. Lines 334-336 also repeat the element-children walk of
   `childElements`, which the PLAN and SUMMARY do not mention. It is test code.
2. Info (kept). `checkClaudeAskRules` requires a rule for every governed entry and allows further rules, so removing the
   entry alone passes it. This is the documented behaviour of `AskRulesCheck` and predates the item.
3. Info (kept). No functional test feeds a DOCTYPE to the detekt report path, which calls the same `parseSecurely`.
4. Info (new). The pending todo "Share one helper file for build-logic task reports and file reads" has its line numbers
   repaired, but its list of report-writing tasks still lacks `StaleSuppressionCheck.kt` and `QodanaProfileCheck.kt`.
   The SUMMARY of 261225-qlf records this, with three more tasks, as found and not changed.

### Places listed for the follow-up task

261225-qlf repaired the citations of this item that were sampled on this HEAD: `governed-paths.txt:220-224` and `:225`,
`QodanaProfileCheck.kt:22`, `:75` and `:99-100`, the `CoverageTiers.kt` lines, and the root-package sentence of
`.planning/codebase/STRUCTURE.md`. The item's own todo is under `.planning/todos/completed/`. No map document or pending
todo names `QodanaXml.kt`.

### Human Verification Required

None.

### Gaps Summary

No gaps. The item goal holds on HEAD `8c34b415`.

---

_Verified: 2026-12-25T13:10:59Z_
_Verifier: Claude (gsd-verifier)_
