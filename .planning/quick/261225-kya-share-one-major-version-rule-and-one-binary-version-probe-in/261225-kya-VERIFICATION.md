---
phase: quick-261225-kya
verified: 2026-12-25T12:06:07Z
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
covered_digest: "v4:sha256:37ddc84023ac4bf570b56d8414e66e2150b0885afa6a8125697a923eb494f035"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261225-kya: One major-version rule and one binary-version probe Verification Report

**Item goal:** `JavaVersionFile` owns how a major version is read and `VerifyFormatterBinary` owns the binary-version
probe, `DaemonJvmConsistencyCheck` and `VerifyNodeVersion` repeat neither, and a functional test proves that
`verifyNodeVersion` still fails on a wrong `.nvmrc`.
**Verified:** 2026-12-25T12:06:07Z on HEAD 468d58bd (item commit 65f7a582)
**Status:** passed
**Re-verification:** No, initial verification

The PLAN records a deliberate departure from the file names of the goal (planning decision 5): the two rules live in
`MajorVersion.kt` and `formatting/BinaryVersion.kt`. That choice counts as the goal.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Only `MajorVersion.kt` cuts a version text at its first dot in the main sources of build-logic | VERIFIED | `grep -rlF "substringBefore('.')" build-logic/src/main` prints only `MajorVersion.kt`; `git grep` finds no other version parse in build scripts, tooling or scripts |
| 2 | Only `BinaryVersion.kt` runs a binary with `--version` | VERIFIED | `grep -rlF '"--version"' build-logic/src/main` prints only `formatting/BinaryVersion.kt`; `runsVersion`, `activeNodeVersion`, `missingNode` and `parseMajor` are gone |
| 3 | The name of every created or changed file states its one purpose | VERIFIED | `JavaVersionFile.kt` holds only `readJavaMajorVersion`, `VerifyFormatterBinary.kt` only its task; see the note on `ExecutableOnPathFunctionalTest.kt` below |
| 4 | `verifyNodeVersion` fails on another major in `.nvmrc` and on a `.nvmrc` with no major | VERIFIED | Both cases of `FormattingFunctionalTest` pass; with the rule planted to return a constant, the mismatch case fails |
| 5 | `verifyNodeVersion` and `verifyTaplo` fail with their own `mise install` hint when the binary is missing or exits with an error | VERIFIED | The missing-node, missing-taplo and exit-status cases pass; with the exit status planted to be ignored, the exit-status case fails |
| 6 | `checkDaemonJvm` reports a non-numeric `.java-version` with the message of `readJavaMajorVersion`, other messages unchanged | VERIFIED | Diff of `DaemonJvmConsistencyCheck.kt` removes only the second parse and its message; all 9 cases of `DaemonJvmCheckFunctionalTest` pass |
| 7 | UP-0016 lists `BinaryVersion.kt` as the one probe, and `checkUpstreamRecords` passes | VERIFIED | `docs/upstream/0016-detekt-compiler-plugins.md:80`; marker at `BinaryVersion.kt:25`; the task passes |
| 8 | The SUMMARY hands the governed entries and ask rules of the two files to the follow-up task | VERIFIED | SUMMARY section "Left for the follow-up task of the batch" names both entries, both `Edit(...)` rules and the proof command. Neither is in `governed-paths.txt` yet, as planned |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`gsd-tools query verify.artifacts`: 6/6 passed (exit 0). `verify.key-links`: 5/5 verified (exit 0). Both new functions
are imported and called: `readJavaMajorVersion` by `courses.kotlin-library`, `courses.root` and
`DaemonJvmConsistencyCheck`; `majorVersionOrNull` by `JavaVersionFile.kt` and `VerifyNodeVersion`; `binaryVersion` by
both verify tasks.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Broad checks, `:build-logic:check` with all TestKit lanes included | orchestrator's `./gradlew build` log | `BUILD SUCCESSFUL in 13m 43s`, `build rc 0` | PASS |
| Focused run in the lane worktree | `mise x -- ./gradlew checkUpstreamRecords checkDaemonJvm verifyNodeVersion :build-logic:functionalTest --tests ...` (four filters of the PLAN) | `BUILD FAILED`, `NoSuchFileException ... test-results/functionalTest/binary/in-progress-results-generic.bin`; no test failed. Most likely another run shared the build directory | not evidence |
| The same command on a scratch clone of the same HEAD | as above | `BUILD SUCCESSFUL in 2m 18s`; 32 tests (2, 6, 9, 15), 0 failed, 0 skipped | PASS |
| Planted: rule returns 24 for any number, and exit status ignored | focused filters on the clone | 12 tests, 6 failed: Node mismatch, exit-status hint, 4 cases of `DaemonJvmCheckFunctionalTest` | guards proven |
| Planted: probe always reports "not available" | `--tests '*FormattingFunctionalTest.a Node major different*'` on the clone | `BUILD SUCCESSFUL`, the test passed | weak assertion, warning 1 |

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-09 | SATISFIED | `.java-version` and `.nvmrc` stay the only version sources; both are read through one rule |
| INFRA-12 | SATISFIED | KDoc, TestKit cases and `:build-logic:check` pass in the orchestrator's build. Qodana and `scripts/lint.sh` belong to the orchestrator and were not run here |

### Warnings and Notes

No debt markers in the files of the commit. No finding blocks the goal.

1. **Warning, `formatting/FormattingFunctionalTest.kt:80-81`** (older than this item). The mismatch case asserts only
   `.nvmrc` and `mise install`, which the "not available" message (`VerifyNodeVersion.kt:72-73`) contains too, so the
   case passes when the probe is broken. The suite as a whole still catches that fault: the matching-major case and the
   "Node.js 1 is active" assertion of `ExecutableOnPathFunctionalTest` cannot pass with it. Asserting "but .nvmrc
   requires 1" would make the case prove the mismatch by itself.
2. **Note, ADR-0029 question 1 and 4, `ExecutableOnPathFunctionalTest.kt:17-18`.** The class KDoc and name speak of
   resolving binaries from `PATH`; the new case at line 133 tests a resolved binary that exits with an error.
3. **Note, question 2, `VerifyNodeVersion.kt:51-52` and `72-73`.** The hint "Run `mise install` locally, or use
   setup-node ..." is written twice. This predates the item, and the PLAN's table of answers does not list it.
4. **Note, question 2, `JavaVersionFile.kt:14`.** `@throws` still restates "the part before the first dot", which
   `MajorVersion.kt` owns.
5. **Note, outside the item, `renovate.json5:75-76`.** `extractVersionTemplate` reduces a Java release to its major in
   Renovate's own regex. It cannot call the Kotlin rule; the SUMMARY's "no other place" does not mention it.

Known and planned for the follow-up task of the batch, so not gaps: the two governed entries, the codebase map
(`STRUCTURE.md:113`), the source todo and shifted line citations.

### Human Verification Required

None.

---

_Verified: 2026-12-25T12:06:07Z_
_Verifier: Claude (gsd-verifier)_
