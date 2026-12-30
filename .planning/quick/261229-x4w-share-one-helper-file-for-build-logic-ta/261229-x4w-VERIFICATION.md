---
phase: quick-261229-x4w
verified: 2026-12-30T01:38:36Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/settings.json"
  - ".planning/quick/261229-x4w-share-one-helper-file-for-build-logic-ta/261229-x4w-PLAN.md"
  - ".planning/quick/261229-x4w-share-one-helper-file-for-build-logic-ta/261229-x4w-SUMMARY.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheckFunctionalTest.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/InputFiles.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ProblemReport.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/RecordProblem.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ImageReferenceCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt"
  - "governance/governed-paths.txt"
  - "scripts/governance/test-check-pr.sh"
covered_digest: "v4:sha256:0a057cb834c3a203b193289ebd974a7c4cf6ca2b9e041b866b53c109f9e00e88"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 6/6
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-x4w: shared reports and file reads of the build-logic checks, verification report

**Goal:** the build-logic checks write their reports, fail and read their input files through `ProblemReport.kt` and
`InputFiles.kt`, every check still fails on the same problems with the same text, and both helpers are governed.

**Verified:** 2026-12-30T01:38:36Z, at `e48a56ac` (the fixes `c2a946a5` merged with `origin/main` `0198cd30`)
**Status:** passed
**Re-verification:** Yes, after the remarks of the first verification at `a75d089c`

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | One function writes the problem report of a check, one problem per line, and one builds its failure | VERIFIED | `reportProblems` and `failOnProblems` in `ProblemReport.kt`; 13 classes call the first, `QodanaConfigurationCheck` and `LicencePolicy` the second. `GeneratedFileCheck` stays outside on purpose (W2) |
| 2 | A missing input file and invalid JSON fail with one wording from one function each | VERIFIED | `requiredFile` and `parseJson` in `InputFiles.kt`, unchanged since `a75d089c` |
| 3 | Every changed task prints the same failure and writes the same report, byte for byte | VERIFIED | 30 planted and clean cases identical between `42dffe8c` and `a75d089c`; since then only `StaleSuppressionVariants.kt` changed in `build-logic`, and two planted stale suppressions give the same exit status, failure and reports at `42dffe8c` and `e48a56ac` |
| 4 | Declared inputs, outputs and cacheability are unchanged | VERIFIED | The first run found no changed annotation and the same up-to-date tasks; the fix changes one expression and one import |
| 5 | An edit of either helper asks the author and needs the `governance-approved` label | VERIFIED | List, ask rules and boundary cases unchanged apart from one comment; the merge touches none of them |
| 6 | The todo is completed with its outcome and unit E12 is marked as done | VERIFIED | The todo lies under `completed/`; E12 is marked and merged cleanly with the F5 change of `main` |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 4 of 4 passed. `verify.key-links`: 3 of 3 verified.

### Behavioral Spot-Checks

Scratch clones, one directory for both commits of each comparison.

| Case group | Cases | Result |
| ---------- | ----- | ------ |
| Clean tree and clean coverage | 2 | identical, pass, every report written |
| Missing file | 3 | identical |
| Invalid JSON and wrong JSON type | 7 | identical |
| Licence policy format problems | 2 | identical |
| Failure without a hint (coverage tiers) | 1 | identical |
| Failure with a hint, one or several problems | 14 | identical |
| Single message without summary (stale compose versions) | 1 | identical |
| Stale suppressions, two planted in `contracts-kernel` (at `e48a56ac`) | 1 | identical, both repository paths as before, the other compilations write empty reports |

A control commit that drops the empty line before the hint was caught by the comparison. `renderDiagrams` was not run
(Docker); its relative path is covered by 17 JVM cases and the sharpened functional assertion.

### The fixes

| Remark | State | Check |
| ------ | ----- | ----- |
| W1, path built by hand in `StaleSuppressionVariants` | closed | Line 170 uses `relative.invariantSeparatorsPathString`; no other hand-built repository path is left in `build-logic/src/main`; the planted case above runs the changed line |
| N1, E12 row out of date | closed | It names `ProblemReport.kt` and `InputFiles.kt`; see N4 for its count |
| N2, comment in `test-check-pr.sh` | closed | "Many checks ... so an edit there can let them all pass" is true |
| N3, places left on purpose | closed | The four statements of the new SUMMARY section agree with the code |
| W2, report form also in `GeneratedFileCheck` | declined, reason accepted | See below |

**W2.** The reason holds. `GeneratedFileCheck` has at most one problem and its failure is that message alone. A drift
of its report form could not let any check pass or change what a failure says. A function that only writes a report
would add a way to report without failing, which `reportProblems` rules out today. What stays is a few lines that look
like the shared form, recorded in the SUMMARY and the todo.

### The merge of `origin/main`

`e48a56ac` merges without conflict hunks. Its changes touch no file under `build-logic/` or `governance/`, nor
`.claude/settings.json`, `test-check-pr.sh`, `CONVENTIONS.md`, `STRUCTURE.md` or the todo. The one file both sides
changed is the work plan, in different units. Nothing in it contradicts the task.

### ADR-0029 review questions

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
| -------- | --------- | ----------- | ------- | ------ | ------- |
| `ProblemReport.kt` | yes | W2, accepted | yes, JDK and Gradle only | yes | yes, root package beside `SecureXml.kt`, used from several sub-packages |
| `InputFiles.kt` | yes | yes | yes | yes | yes, same facts |
| The changed check classes, `StaleSuppressionVariants` included | yes | yes, except W2 | yes, sub-package to root | yes | yes |
| The three changed test classes | yes | yes | yes | yes | yes, build-logic has only TestKit tests, so the shared behaviour is proven through the notice and licence tasks |
| `governed-paths.txt`, `settings.json`, `test-check-pr.sh` | yes | yes | yes | yes | yes, beside the existing entries of root helpers |
| `CONVENTIONS.md`, `STRUCTURE.md` | yes | yes | yes | yes | yes |
| Work plan row, completed todo | yes | yes | yes | yes | yes; see N4 and N5 |

## Findings

No blockers and no warnings. Two notes on the new texts:

**N4. The E12 row counts 16 classes.** `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` says under "Files" that
16 classes were changed. 19 were: 16 call the helpers, and `RenderDiagrams`, `GeneratedFileCheck` and
`StaleSuppressionVariants` changed only a path.

**N5. The todo outcome names the wrong expression for the fifth path.** It says the four copies became
`relativeTo(...).invariantSeparatorsPath` "and so did a fifth in `StaleSuppressionVariants`". The fifth keeps
`relativize` and takes `invariantSeparatorsPathString`. The SUMMARY says it correctly.

### Anti-patterns

The fix adds no debt marker and no `@Suppress`.

### Human Verification Required

None.

## Not repeated

As the caller reported for the content of `c2a946a5`: `:build-logic:check`, `checkStaleSuppressions`,
`checkClaudeGovernanceSettings` and `spotlessCheck` passed, and `test-check-pr.sh` gave 172 passed. Qodana on `HEAD`
and the whole lint on the final commit had no reported result when this report was written.

---

_Verifier: Claude (gsd-verifier)_
