---
phase: quick-261225-kya
verified: 2026-12-25T13:11:07Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261225-kya-share-one-major-version-rule-and-one-binary-version-probe-in/261225-kya-PLAN.md"
  - ".planning/quick/261225-kya-share-one-major-version-rule-and-one-binary-version-probe-in/261225-kya-SUMMARY.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt"
  - "docs/upstream/0016-detekt-compiler-plugins.md"
covered_digest: "v4:sha256:ba84e50b13c479ac36334f7f6c5815567dea9e517a0707e65eb84ba21c636042"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261225-kya: One major-version rule and one binary-version probe Verification Report

**Item goal:** `JavaVersionFile` owns how a major version is read and `VerifyFormatterBinary` owns the binary-version
probe, `DaemonJvmConsistencyCheck` and `VerifyNodeVersion` repeat neither, and a functional test proves that
`verifyNodeVersion` still fails on a wrong `.nvmrc`.
**Verified:** 2026-12-25T13:11:07Z on HEAD 8c34b415 (item commit 65f7a582)
**Status:** passed
**Re-verification:** Yes, of the report of HEAD 468d58bd, which passed without gaps and read as stale after later
commits

The PLAN records a deliberate departure from the file names of the goal (planning decision 5): the two rules live in
`MajorVersion.kt` and `formatting/BinaryVersion.kt`. That choice counts as the goal.

## What changed since 468d58bd

`git diff 468d58bd 8c34b415`, limited to the covered files, shows one changed line of code:
`FormattingFunctionalTest.kt:80` now asserts `is active, but .nvmrc requires 1.` (commit a9ac44c9). The other two
entries of that diff are the SUMMARY and the earlier report, which are now committed. The main sources of build-logic,
`DaemonJvmCheckFunctionalTest.kt`, `ExecutableOnPathFunctionalTest.kt` and UP-0016 are unchanged.

Outside the covered files, f8acde64 added the governed entries and ask rules of `JavaVersionFile.kt` and
`MajorVersion.kt`, and 6be75e4f updated the codebase map and moved the source todo.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Only `MajorVersion.kt` cuts a version text at its first dot in the main sources of build-logic | VERIFIED | `git grep` at 8c34b415 over `build-logic` and `tooling` finds `substringBefore('.')` only in `MajorVersion.kt:12` |
| 2 | Only `BinaryVersion.kt` runs a binary with `--version` | VERIFIED | `git grep` at 8c34b415 over `build-logic/src/main` and `tooling` finds `"--version"` only in `formatting/BinaryVersion.kt:28` |
| 3 | The name of every created or changed file states its one purpose | VERIFIED | Kept: no covered file was renamed or gained a purpose |
| 4 | `verifyNodeVersion` fails on another major in `.nvmrc` and on a `.nvmrc` with no major | VERIFIED | Both cases pass on a clone of 8c34b415. With the probe planted to always fail, the mismatch case now fails too, so it proves the mismatch by itself |
| 5 | `verifyNodeVersion` and `verifyTaplo` fail with their own `mise install` hint when the binary is missing or exits with an error | VERIFIED | Kept: sources and cases unchanged. The full build of the lane ran the TestKit lanes again and passed |
| 6 | `checkDaemonJvm` reports a non-numeric `.java-version` with the message of `readJavaMajorVersion`, other messages unchanged | VERIFIED | Kept: sources and cases unchanged, and the full build passed |
| 7 | UP-0016 lists `BinaryVersion.kt` as the one probe, and `checkUpstreamRecords` passes | VERIFIED | UP-0016 unchanged; `checkUpstreamRecords` ran in the full build |
| 8 | The SUMMARY hands the governed entries and ask rules of the two files to the follow-up task | VERIFIED | SUMMARY unchanged. The hand-over is now carried out: `governance/governed-paths.txt:177-178`, `.claude/settings.json:44-45`, and `checkClaudeAskRules` passes (`FROM-CACHE`) |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

Kept from the report of 468d58bd, because no file they name changed except the one assertion:
`verify.artifacts` 6/6 and `verify.key-links` 5/5.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Broad checks with `:build-logic:check` and all TestKit lanes | the full build log of the lane (`qlf-build.log`) | `BUILD SUCCESSFUL in 4m 59s`, `build rc 0` | PASS |
| The two `.nvmrc` cases on a scratch clone of 8c34b415 | `:build-logic:functionalTest --tests '*FormattingFunctionalTest.*nvmrc*'` | `BUILD SUCCESSFUL in 1m 37s`; 2 tests, 0 failed, 0 skipped | PASS |
| Planted: probe always reports "not available" | `--tests '*FormattingFunctionalTest.a Node major different*'` | `BUILD FAILED`, the mismatch case failed | guard proven |

Kept from the report of 468d58bd, inputs unchanged: the focused run of 32 tests on a clone, and the planted faults in
the major-version rule and the exit status (12 tests, 6 failed).

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-09 | SATISFIED | `.java-version` and `.nvmrc` stay the only version sources; both are read through one rule |
| INFRA-12 | SATISFIED | KDoc, TestKit cases and `:build-logic:check` pass in the full build. Qodana and `scripts/lint.sh` belong to the orchestrator and were not run here |

### Warnings and Notes

No warning is open. The one warning of the earlier report, the weak assertion of the mismatch case, is closed by
a9ac44c9. No finding blocks the goal. These notes stand, all in unchanged files:

1. **ADR-0029 question 1 and 4, `ExecutableOnPathFunctionalTest.kt:17-18`.** The class KDoc and name speak of resolving
   binaries from `PATH`; the case at line 133 tests a resolved binary that exits with an error.
2. **Question 2, `VerifyNodeVersion.kt:51-52` and `72-73`.** The hint "Run `mise install` locally, or use
   setup-node ..." is written twice. This predates the item.
3. **Question 2, `JavaVersionFile.kt:14`.** `@throws` still restates "the part before the first dot", which
   `MajorVersion.kt` owns.
4. **Outside the item, `renovate.json5:75-76`.** `extractVersionTemplate` reduces a Java release to its major in
   Renovate's own regex. It cannot call the Kotlin rule.

### Human Verification Required

None.

---

_Verified: 2026-12-25T13:11:07Z_
_Verifier: Claude (gsd-verifier)_
