---
phase: quick-261227-q0j
verified: 2026-12-27T15:15:04Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/settings.json"
  - ".claude/skills/verify-before-commit/SKILL.md"
  - ".editorconfig"
  - ".planning/quick/261227-q0j-split-courses-root-into-one-plugin-per-c/261227-q0j-PLAN.md"
  - ".planning/quick/261227-q0j-split-courses-root-into-one-plugin-per-c/261227-q0j-SUMMARY.md"
  - "backend/architecture-rules/build.gradle.kts"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ArchitectureTestInputsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ConventionsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersionsFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts"
  - "build-logic/src/main/kotlin/courses.compose-versions.gradle.kts"
  - "build-logic/src/main/kotlin/courses.diagrams.gradle.kts"
  - "build-logic/src/main/kotlin/courses.formatting.gradle.kts"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ExcludedDirectories.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/architecturetests/KotlinScriptArguments.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt"
  - "build.gradle.kts"
  - "docs/adr/0004-gsd-configuration.md"
  - "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
  - "governance/governed-paths.txt"
  - "scripts/ci/test-functional-test-inputs.sh"
  - "scripts/governance/test-check-pr.sh"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt"
  - "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt"
covered_digest: "v4:sha256:b2f57781e338df33e56ad7bf59e0e89e9a56b103609ab56592ec63a785a3a014"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 9/9
  gaps_closed:
    - "The two false sentences in ExcludedDirectories.kt and courses.formatting.gradle.kts"
    - "The three line numbers missed in two pending todos"
  gaps_remaining: []
  regressions: []
---

# Quick task 261227-q0j Verification Report

**Task goal:** each concern of the root build has a convention plugin of its own, and the list of directories that the
build leaves out has one owner.

**Status:** passed, with one open orchestrator gate. Every must-have holds and no warning is left. The full gates on
`8eb94194` had not reported when this was written.

**Orchestrator gate before the push:** the build, both lint halves and Qodana on `8eb94194`. The verdict on truth 9
rests on the green logs of `5e75faff` until then, and it does not stand if one of these gates fails.

**Re-verification:** yes, at HEAD `8eb94194`, against base `312d6b83`. Since `5e75faff` only comment lines of one `.kt`
and one `.kts` file and two pending todos changed.

## Observable truths

1. **VERIFIED. The root build applies the three plugins and `courses.root` is gone.** `build.gradle.kts` applies
   `courses.formatting`, `courses.diagrams` and `courses.compose-versions`, and ends with the `check` dependency on
   `build-logic`. The old file does not exist. The moved code matches the old lines apart from what the plan names.
2. **VERIFIED. Same tasks and same task graph of `check`.** Reproduced independently on `git archive` copies of base and
   HEAD: `tasks --all` is identical (1055 described lines, and the whole listing apart from paths and timing), and the
   dry-run graph is identical (579 lines).
3. **VERIFIED. Same file sets.** Input files of 16 scanning tasks compared on the same copies. The only differences are
   `courses.root.gradle.kts` replaced by the three plugins, and `ExcludedDirectories.kt` and
   `KotlinScriptArguments.kt` added where a scan reads build-logic sources. The other sets are equal.
4. **VERIFIED. A generator and its check are in one plugin.** Compose versions in `courses.compose-versions`, diagrams
   in `courses.diagrams`, `updateDaemonJvm` right after `checkDaemonJvm` in `courses.governance`.
5. **VERIFIED. The excluded names are written once.** `ExcludedDirectories` is read by `courses.formatting` (both its
   patterns and `GitIgnoredPaths`), `courses.diagrams`, `courses.governance`, `courses.architecture-tests` and
   `backend/architecture-rules/build.gradle.kts`. A search of `*.kt` and `*.kts` finds no second list. The
   `profile-out-2` case of `checkBuildScripts` passes.
6. **VERIFIED. The rules read the scripts that the task declares.** `ArchitectureScopes` holds no directory list and no
   walk. `ArchitectureTestInputsFunctionalTest` proves the property content and the rerun after a script edit, and
   `:code-rules:architectureTest` executed and passed.
7. **VERIFIED. The new files are governed.** Four entries, four ask rules and four boundary cases.
   `checkClaudeGovernanceSettings` passed and `test-check-pr.sh` reports 168 passed, 0 failed.
8. **VERIFIED. Living references name the right plugin, and both todos are completed.** The old-name search over the
   living files is empty. ADR-0004, ADR-0033, PROJECT.md, the four map documents, `.claude/CLAUDE.md`, the two pending
   todos and `verify-before-commit` follow. Both todos lie in `.planning/todos/completed` with an outcome.
9. **VERIFIED on `5e75faff`; `8eb94194` waits for the orchestrator gate. The build, `scripts/lint.sh` and
   `scripts/qodana.sh` pass.** The logs of `5e75faff` were read, not only the exit codes: `BUILD SUCCESSFUL` with the
   TestKit lanes and both `architectureTest` suites, 17 of 17 lint steps without the shell tests, the shell tests step
   green, and 0 Qodana problems. On `8eb94194` the verifier ran `spotlessCheck` and the lint steps `editorconfig`,
   `typos` and `vale`, all green.

**Score:** 9/9 truths verified (0 present, behavior-unverified).

## Artifacts and key links

`verify.artifacts`: 5 of 5 passed. `verify.key-links`: 5 of 5 verified. All new files are wired: the three plugins are
applied by the root build, `ExcludedDirectories` has five readers, and `KotlinScriptArguments` is added to
`jvmArgumentProviders` of `architectureTest`. Data flow (Level 4) does not apply.

## Checks run by the verifier

Run at `5d58c3d7`; truth 9 names the later checks.

| Check | Result |
| ----- | ------ |
| `checkBuildScripts`, `checkDiagrams`, `checkComposeVersions` | pass, restored from the input-keyed cache |
| `checkAdrs`, `checkUpstreamRecords`, `checkClaudeGovernanceSettings` | pass, restored from the input-keyed cache |
| `:code-rules:architectureTest --rerun` | pass, executed |
| `:build-logic:functionalTest`, the 7 changed test classes | 52 tests, 0 failures, 0 skipped |
| `scripts/governance/test-check-pr.sh` | 168 passed, 0 failed |
| `scripts/ci/test-functional-test-inputs.sh` | 162 passed, 0 failed |
| `scripts/lint.sh claude-md claude-md-citations link-cycles` | 3 passed |
| Search for `courses.root` in living files | no match |

No probes are declared. No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` marker was found in the changed code.

Not checked: that the two new tests failed before the change. CI and the `governance-approved` label follow the push
and are no must-have of this task.

## Requirements

INFRA-12 (plan frontmatter): satisfied. `build-logic` stays analysed and tested; `REQUIREMENTS.md` already marks it
complete.

## Warnings

None open. The new sentences of `8eb94194` hold against the code, and the updated citations point to the named lines:
`ArchitectureScopes.kt:33-40` and `:90`, and `governed-paths.txt:224-228`.

`scripts/ci/test-functional-test-inputs.sh:221` keeps 123 characters by the orchestrator's decision: the script already
had six longer lines, no check limits them, and a wrapped call would differ from its neighbours.

## Notes

- Konsist skips the three kinds of directory that `ExcludedDirectories` names only above a `src` directory. Below `src`
  it scans them; no file of the repository is in that case.
- Konsist also has a `buildSrc` filter behind a flag. The repository has no `buildSrc`, and leaving it out of the KDoc
  only makes the rule for a new name stricter.
- `courses.governance.gradle.kts:217-218` still writes `build`, `.gradle` and `.kotlin`. It is the older list of build
  output for Qodana, a different rule.
- The property name `courses.kotlinScripts` is written in `KotlinScriptArguments` and in `ArchitectureScopes`. A
  mismatch fails the rules, so it cannot pass silently.
- `KotlinScriptArguments.kt` is not governed, like `courses.architecture-tests`, which the governed list leaves outside
  by decision.

## ADR-0029 review questions

Asked about each whole artifact: (1) one purpose, (2) rules written only here, (3) links point to owners, (4) the name
states the purpose.

- `courses.diagrams`, `courses.compose-versions`, root `build.gradle.kts`, `KotlinScriptArguments.kt`: yes to all four.
  The one note is the property name above, under question 2.
- `courses.formatting`: 1, 3 and 4 yes. 2 no, as before this task: the line width and the format targets are copied
  elsewhere, and two pending todos hold that.
- `courses.governance`: yes. `updateDaemonJvm` is no check, which its comment and the head comment allow.
- `ExcludedDirectories.kt`: yes to all four. Its KDoc no longer names a reader of the list as a reason.
- `courses.architecture-tests`, `ArchitectureScopes.kt`, `backend/architecture-rules/build.gradle.kts`: no new finding.
  The KDoc of the list now states what Konsist skips.

---

_Verified: 2026-12-27T15:15:04Z_
_Verifier: Claude (gsd-verifier)_
