---
phase: quick-261226-05f
verified: 2026-12-26T00:47:46Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/codebase/ARCHITECTURE.md"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/codebase/STRUCTURE.md"
  - ".planning/codebase/TESTING.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261226-05f-repoint-what-the-build-owner-batch-and-t/261226-05f-PLAN.md"
  - ".planning/quick/261226-05f-repoint-what-the-build-owner-batch-and-t/261226-05f-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-rename-checkclaudeaskrules-and-cut-hook-behaviour-from-gover.md"
  - ".planning/todos/pending/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md"
  - ".planning/todos/pending/2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md"
  - ".planning/todos/pending/2026-12-20-make-the-shell-governed-paths-grammar-the-only-implementatio.md"
  - ".planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md"
  - ".planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md"
  - ".planning/todos/pending/2026-12-26-stop-an-interrupted-write-from-failing-the-governed-paths-re.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ArchitectureTestInputsFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPathsFormatFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt"
  - "docs/adr/0004-gsd-configuration.md"
  - "docs/adr/0012-dependency-licence-policy.md"
  - "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
  - "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
  - "docs/adr/0019-prose-linting-and-spell-checking.md"
  - "governance/governed-paths.txt"
  - "scripts/governance/governed-paths.sh"
  - "scripts/governance/hook-protocol.sh"
  - "scripts/governance/test-check-pr.sh"
covered_digest: "v4:sha256:d84f15777790b46ded84685953cdfeb8e2d6a916ed15003c0386d91fc831ea29"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261226-05f: Repoint what the build-owner batch and the capture change made stale, Verification Report

**Goal:** every document, comment and name that batch 261225-usu and quick task 261225-usm made stale says what the code
does now, the check of the Claude Code settings has a name that covers all it checks, and a functional test guards the
input trees of the architecture tests.

**Verified:** 2026-12-26T00:47:46Z, on HEAD `cb597ffe` of the lane worktree, change `ecaf4485..cb597ffe`
**Status:** passed
**Re-verification:** Yes, after the documentation commit `cb597ffe`. Only `647d1062..cb597ffe` was checked again; the
evidence of the spot-checks is from `647d1062`, and no code, build or script file changed since

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | `checkClaudeGovernanceSettings` checks what the check did under its old name, and `check` runs it | VERIFIED | The class differs from `AskRulesCheck.kt` at `ecaf4485` in line 33 only. The `@Test` and assertion lines of the three moved test classes are identical. The governed entries are identical, `.claude/settings.json` is unchanged, the registration is in the `check` list of `courses.governance.gradle.kts`. 40 cases, 0 failures |
| 2   | No living file names `checkClaudeAskRules` or `AskRulesCheck` | VERIFIED | `git grep` for both names and `claude-ask-rules`, history paths and `STATE.md` excluded, exits 1. At `cb597ffe` a case-insensitive search for variants finds only a history file name (`CONCERNS.md:100`) |
| 3   | The new test fails when either input tree is rooted at the project directory, and passes on the plugin as it is | VERIFIED | Scratch clone: 2/2 pass; fault on line 37 alone fails only the Kotlin case; fault on line 46 alone fails only the data case |
| 4   | Every stale KDoc, comment, map entry, todo and plan entry says what the code does now and cites the owner | VERIFIED | Table below |
| 5   | E5 and G3 of the work plan say what is done and that the conflict test item waits with G1 for Axon Framework 5.5.0 | VERIFIED | Checked against the batch, the completed todos, the pending conflict todo and lines 16-18 of the plan; G3 is sized for the one item left |
| 6   | `.claude/CLAUDE.md` is what `generate-claude-md` writes | VERIFIED | `scripts/lint.sh claude-md`: `7 sections equal what generate-claude-md writes (GSD 1.25.0)` |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

The seventh truth of the PLAN (`./gradlew build` with the configuration cache and `scripts/lint.sh` pass) is not counted
and was not evaluated here: the dispatch gives the full build, the full lint and Qodana to the orchestrator. The SUMMARY
claims both passed on `c3a00ec5`, which is not evidence. A failure of those gates overrides this verdict.

### Follow-up places and verifier findings

| Source | Place | Result |
| ------ | ----- | ------ |
| usv | comment above the coverage entries in `governed-paths.txt` | Corrected; matches `courses.coverage.gradle.kts` and the six files of the package; line count unchanged |
| usv, usw | `STRUCTURE.md:113` (`coverage/`, `documents/`) | Corrected; matches both packages |
| usw | work plan E5, E6, E7, E8 | `201-251`, `44,108-109`, `UpstreamRecordRules.kt` all match the tree |
| usw | two report writers in the helper todo | Added with the rest; every report writer of `build-logic/src/main` is now listed, cited ranges hold the code |
| usx | `CONVENTIONS.md` (incubating types, `layout.settingsDirectory`), `CONCERNS.md:193`, `CLAUDE.md` | Corrected; no `isolated.rootProject` or `Project.isolated` left; line citations hold |
| usm | `ARCHITECTURE.md:64`, `CONCERNS.md:146,232,300`, work plan G3 | Corrected; `362-373` and `:360` hold the cited code |
| findings | `TESTING.md` coverage policy | Cites `CoverageTiers.kt`, which holds the rules; the copy is gone |
| findings | Kover version in `CoverageTiersCheck.kt` | Gone; `0.9.11` is in the catalog only |
| findings | `CONVENTIONS.md` coverage task | `CoverageTiersCheck.kt` is cited |
| findings | KDoc of `NumberedRecordRules` | True against `AdrRules` and `UpstreamRecordRules`: only `consulted` and `informed` may be missing, `null` of `reported` and `updated` passes |
| findings | KDoc of `AttemptCounter` | States `next` and `peek` without callers; true against the code |
| findings | two pending todos | Cover the named places |
| description | KDoc of `GovernanceHooks` | Says what the object holds; the dropped behaviour is in ADR-0015 (anchoring, hook form, `ask` over `allow`) |

The line shifts of this change (`GovernanceHooks.kt`, `NumberedRecordRules.kt`, `AttemptCounter.kt`, `TESTING.md`, the
ADRs) break no living line citation.

### Required Artifacts and Key Links

`verify.artifacts`: 3/3 passed (exit 0). `verify.key-links`: 3/3 verified (exit 0). `verify.commits`: `dde6f48c`,
`6cb6d0ad`, `c3a00ec5` valid.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| New test, plugin unchanged (clone) | `:build-logic:functionalTest --tests '*ArchitectureTestInputsFunctionalTest'` | 2 tests, 0 failures | PASS |
| Line 37 rooted at the project directory (clone) | same | 1 of 2 failed, the Kotlin case | PASS (caught) |
| Line 46 rooted at the project directory (clone) | same | 1 of 2 failed, the data case | PASS (caught) |
| Renamed check tests (clone) | `--tests '*ClaudeSettingsGovernanceCheck*' --tests '*GovernedPathsFormatFunctionalTest'` | 9 + 16 + 6 + 9 = 40, 0 failures | PASS |
| Check on the real files (lane) | `checkClaudeGovernanceSettings checkAdrs checkUpstreamRecords` | `BUILD SUCCESSFUL` | PASS |
| Shell tests (clone scripts) | `test-check-pr.sh`, `test-hook-protocol.sh` | 165 and 45 passed, 0 failed | PASS |
| Generated sections (lane) | `scripts/lint.sh claude-md` | 1 step passed | PASS |

The scratch clone was removed.

### Probe Execution

No probe is declared or implied.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| INFRA-12 | SATISFIED | Task class, test and KDoc changes in `build-logic`; no new suppression or debt marker |
| AIDEV-08 | SATISFIED | The ask-rule and hook check is unchanged in what it accepts |
| TEST-08 | SATISFIED | The coverage gate changed in comments only |

### ADR-0029 review questions

Yes to all four for `GovernanceHooks.kt`, `AttemptCounter.kt`, `NumberedRecordRules.kt`, the new and the moved tests and
the changed places of the map documents. Question 2 stays "no" for the report writer of
`ClaudeSettingsGovernanceCheck.kt` and `CoverageTiersCheck.kt`, for the excluded directories of
`courses.governance.gradle.kts` and for the grammar in `governed-paths.txt`; a pending todo owns each.

### Anti-Patterns and Findings

No `TBD`, `FIXME`, `XXX`, placeholder or new suppression in the added lines.

Findings of the run on `647d1062`, checked against `cb597ffe`:

| # | Finding | Severity then | Now |
| - | ------- | ------------- | --- |
| 1 | E5 and G12 of the work plan named a `repositoryRoot` extension that does not exist | Warning | Resolved. E5 says the root comes from `layout.settingsDirectory`, which the four named scripts use; G12 says "repository root" (line 544); no `repositoryRoot` is left in the plan |
| 2 | The interrupted `printf` at `scripts/governance/governed-paths.sh:55` was tracked nowhere | Warning | Tracked: pending todo `2026-12-26-stop-an-interrupted-write-from-failing-the-governed-paths-re.md`. Its citations (`governed-paths.sh:55`, `governed-hook.sh:21`, `check-pr.sh:64`, the test case) match the tree. The defect itself is not fixed |
| 3 | G3 still sized three items | Info | Resolved: "Size S. Qodana. ~0.25M.", as the conflict test todo sizes it |
| 4 | The new test proves one file per input tree, so dropping a single include would stay green | Info | Unchanged; not asked for |
| 5 | A pending todo said "the ask-rules cases" | Info | Resolved: "the cases of `checkClaudeGovernanceSettings`" |
| 6 | The excluded-directory todo did not name `ScopeSanityArchitectureTest.kt:59` | Info | Resolved: named in `files:` and in Problem; line 59 holds the rule |

For the orchestrator: the "No half measures" rule of `.claude/CLAUDE.md` asks for the fix of a flawed check rather than
its deferral, and allows a todo only for a wait on someone outside the repository. Whether this failure, which is older
than the task and outside its change, may wait in a todo is the author's decision. It does not affect the goal.

`.planning/STATE.md` still lists and links the moved rename todo and does not list the new todo; the orchestrator
regenerates the list.

The orchestrator reports that Qodana passed on `647d1062` (rc 0); it was not checked here. No Gradle task was started in
this re-verification, and `cb597ffe` changes planning documents only.

### Human Verification Required

None. The SUMMARY item D4 (whether the corrected sentences are true) was judged by reading them against the tree.

### Gaps Summary

No gaps. The goal is achieved.

---

_Verified: 2026-12-26T00:47:46Z_
_Verifier: Claude (gsd-verifier)_
