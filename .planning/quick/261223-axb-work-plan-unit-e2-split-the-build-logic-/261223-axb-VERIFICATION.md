---
phase: quick-261223-axb
verified: 2026-12-23T03:12:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/settings.json"
  - ".gitignore"
  - ".planning/quick/261223-axb-work-plan-unit-e2-split-the-build-logic-/261223-axb-PLAN.md"
  - ".planning/quick/261223-axb-work-plan-unit-e2-split-the-build-logic-/261223-axb-SUMMARY.md"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersionsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageInputsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/images/ImageReferenceCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
  - "build-logic/src/main/kotlin/courses.licences.gradle.kts"
  - "build-logic/src/main/kotlin/courses.root.gradle.kts"
  - "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/FrontMatter.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/GitIgnoredPaths.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersions.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ImageReferenceCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicenceExpression.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaEntryPointRules.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaExcludeRules.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileRules.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaXml.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt"
  - "docs/upstream/0016-detekt-compiler-plugins.md"
  - "governance/governed-paths.txt"
covered_digest: "v4:sha256:7382ab0206eb40c52a3338c5839b58b7148b53a4e6e90b25710c5b9561035593"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261223-axb: Split the build-logic packages by concern, verification report

**Goal:** the build-logic task classes live in one package per concern, the functional tests follow, the same 36
build-logic files stay governed, every citation follows the move, and the build passes.
**Verified:** 2026-12-23 at `ebd34167` (its tree equals `e8f9b6b9`), against the base `99e92030`.
**Status:** passed
**Re-verification:** No, initial verification.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | Every main type lives in the package of its concern; the root holds only two shared helpers | VERIFIED | The file list of the main root shows `ExecutableOnPath.kt`, `JavaVersionFile.kt` and the 13 packages. `generatedfiles/` holds `GeneratedFileCheck`; `governance/` holds only `AskRulesCheck`, `ConfigPolicyCheck`, `GovernanceHooks`, `GovernedPaths`. All 72 `.kt` files declare the package of their directory |
| 2   | Functional tests sit with their concern, fixture and cross-concern tests stay in the root, every lane passes | VERIFIED | The layout equals D-04. The four lanes executed in this run (not from the cache): 325 tests, 0 failures, 0 errors, 0 skipped. No class renamed, the lane lists are unchanged |
| 3   | The split changes no code | VERIFIED | 48 renames and 8 modified files. Apart from `package` and `import` lines, the only changed lines are the comment path in `build-logic/build.gradle.kts` and `GATE_SOURCE` in `QualityGatesFunctionalTest.kt` (see Deviation) |
| 4   | The governed boundary is exactly as wide as before | VERIFIED | Computed independently with the matcher of `governed-paths.sh` at both commits: 36 governed files under `build-logic/src` before and after (38 under `build-logic`), and the old set mapped through the renames is identical to the new set file by file. No entry outside the build-logic packages changed. `.claude/settings.json` changed only in the matching ask rules; `checkClaudeAskRules` passes. `CONVENTIONS.md` states the own-entry rule |
| 5   | Every file under `build-logic/src` is tracked and unignored | VERIFIED | 81 tracked, 81 on disk, `git check-ignore --no-index` matches none. With the old `.gitignore`, line 115 `coverage/` ignores the moved `CoverageTiersFunctionalTest.kt`, so the added negation is needed |
| 6   | Every moved check runs on the real repository | VERIFIED | See Behavioral Spot-Checks: `:build-logic:check`, full `build`, the package-ring rule, Qodana (0 problems) and lint (18 of 18 steps) |
| 7   | Every current citation follows the move | VERIFIED | No current file cites an old path or package of a moved type (history excluded). 116 front matter line citations of pending todos show the same text as at the base. The `.claude/CLAUDE.md` diff is one citation line |
| 8   | Todo completed with an Outcome, E2 done, F6 names `testfixtures` | VERIFIED | The todo is in `completed/` with `## Outcome`; the work plan note carries the E2 done line and `Label (buildlogic/testfixtures)` |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Deviation of the executor

Accepted. The new directory name `detekt` is shorter than `governance`, so ktfmt writes
`private const val GATE_SOURCE = "..."` on one line, within the 120 columns. The plan's literal pure-move gate then
reports the removed line `private const val GATE_SOURCE =`. I listed every changed line of the `build-logic` diff that is
not a `package` or `import` line: the two comment-path lines of `build.gradle.kts`, the two removed lines and the one
added line of `GATE_SOURCE`, and nothing else. This is a defect of the verify command, not of the move; truth 3 holds and
no override is needed.

### Required Artifacts and Key Links

`verify.artifacts`: 8 of 8 passed. `verify.key-links`: 5 of 5 verified (the plugin imports of `QodanaProfileCheck`,
`TestFixturesCheck` and `DependencyLicenceCheck`, the `parseSecurely` import of `CoverageTiers`, and the pairing of
governed entries with ask rules). The five convention plugins import the new packages. Data-flow tracing does not apply:
the task renders no data.

### Behavioral Spot-Checks

| Behavior | Command | Result |
| -------- | ------- | ------ |
| build-logic and governance checks | `mise x -- ./gradlew :build-logic:check checkClaudeAskRules checkUpstreamRecords checkAdrs spotlessCheck` | exit 0, BUILD SUCCESSFUL; lanes and `spotlessCheck` executed, detekt, Dokka and the three record checks from the build cache |
| Regression build | `mise x -- ./gradlew build` | exit 0, BUILD SUCCESSFUL, configuration cache entry stored; mostly cached or up to date |
| No package ring | `:code-rules:architectureTest --tests '*PackageCycleArchitectureTest' --rerun` | 9 tests, 0 failures |
| Lint | `mise x -- /bin/bash scripts/lint.sh` | 18 steps, 18 passed |
| Qodana on the committed HEAD | `scripts/qodana.sh` with its own work directory | exit 0, 0 problems, `ebd34167` |

Probe execution: no probes are declared for this task.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| INFRA-12 (build-logic is first-class code) | SATISFIED | Truths 1, 2 and 6 |
| AIDEV-06 (governance files need the label) | SATISFIED | Truth 4; the label on the pull request is a step of the merge, not of this task |

### Anti-Patterns Found

None. No debt marker (`TBD`, `FIXME`, `XXX`, `TODO`, `HACK`, `PLACEHOLDER`) on any added line.

### Notes (not blocking)

- The bullets of the E2 entry in the work plan still name `compose`. D-08 of the plan keeps them as history.
- `SUMMARY.md` is still untracked; it and this report are for the orchestrator to commit.
- The pull request touches governed paths and needs the `governance-approved` label.

### Human Verification Required

None.

### Gaps Summary

No gaps. The goal holds in the codebase.

---

_Verifier: Claude (gsd-verifier)_
