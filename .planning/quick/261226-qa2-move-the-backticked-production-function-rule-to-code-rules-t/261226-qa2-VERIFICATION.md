---
phase: quick-261226-qa2
verified: 2026-12-26T13:30:00Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - .claude/CLAUDE.md
  - .planning/quick/261226-qa2-move-the-backticked-production-function-rule-to-code-rules-t/261226-qa2-PLAN.md
  - .planning/quick/261226-qa2-move-the-backticked-production-function-rule-to-code-rules-t/261226-qa2-SUMMARY.md
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ProductionFunctionNamingArchitectureTest.kt
covered_digest: "v4:sha256:1055064cbcafce9d0325953f52d2bbad01e733b08d4a2d976f7a126b82aaecfe"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 8/9
  gaps_closed:
    - "Every pending todo that cites a line of a changed file cites the right one"
  gaps_remaining: []
  regressions: []
---

# Quick task 261226-qa2: Move the backticked-production-function rule to :code-rules, Verification Report

**Goal:** the rule that no production function carries a backticked name covers every module of the repository, tooling
and build-logic included, stands in `:code-rules` in a class of its own, `RuleTagArchitectureTest` holds only the
rule-tag rules, a planted function in a backend, a tooling and a build-logic module fails the check, and the map
documents that name the old place name the new one.

**Judged:** HEAD 454605f9 of the lane worktree (commits fd3aa308 and 3e3f02d5, with the follow-ups 293d5dc8 and
454605f9).
**Status:** passed.
**Re-verification:** Yes, after the fix of the one gap found at 293d5dc8.

## What changed since 293d5dc8

`git diff --stat 293d5dc8 HEAD` lists two files, 3 lines: `.planning/codebase/CONVENTIONS.md` (one sentence) and the
pending todo on the subscribe and unsubscribe results (two citations).

`git diff --stat 293d5dc8 HEAD -- backend tooling build-logic config gradle docs scripts governance .github
settings.gradle.kts build.gradle.kts gradle.properties .claude/skills .planning/REQUIREMENTS.md
.planning/codebase/TESTING.md .planning/codebase/ARCHITECTURE.md .planning/todos/completed` is empty, and
`.claude/CLAUDE.md` is not among the changed files. The Gradle, planted-fault and artifact evidence gathered at 293d5dc8
therefore holds, and no Gradle run was made for this round.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | A backticked function in a `main` source set of a backend, tooling or build-logic module fails `:code-rules:architectureTest`, which names file and function | VERIFIED | At 293d5dc8, scratch clone: files planted in all 8 backend modules, `code-rules`, `doctor` and `build-logic` (plain, member and private generic extension forms) were all 11 named. `*.gradle.kts` scripts are note N1 |
| 2 | The same planted functions leave `:architecture-rules:architectureTest` green | VERIFIED | At 293d5dc8, scratch clone with one plant in each of the three trees: `BUILD SUCCESSFUL`, `:code-rules` failed 1 of 48 and named all three |
| 3 | The planted case moved with the rule | VERIFIED | 2 tests, 0 failures; reader and pattern are identical to the removed ones in the diff of fd3aa308 |
| 4 | `RuleTagArchitectureTest` holds the tag rule, the prose-name rule of the decision tests, their scope check and two probes, and its KDoc says why | VERIFIED | File read whole; 5 tests, 0 failures. The prose-name rule stays by a choice the plan records |
| 5 | `RuleCatalogue` holds no reader for a rule of another module | VERIFIED | `backtickedFunctionNames` and `BACKTICKED_FUNCTION` are gone; `git grep` finds them only in the new class |
| 6 | `generateCatalogues` changes nothing in docs/catalogues | VERIFIED | Run in the scratch clone at 293d5dc8: exit 0, no change under `docs/catalogues` |
| 7 | The map names the new place, and every generated section of `.claude/CLAUDE.md` equals the generator output | VERIFIED | At 454605f9 `claude-md`: 7 sections equal; `CONVENTIONS.md:54-56` |
| 8 | The camelCase line of `.claude/CLAUDE.md` is a complete sentence that names requirement and check | VERIFIED | `.claude/CLAUDE.md:131`, unchanged |
| 9 | The todo is completed with its outcome, and every pending todo that cites a line of a changed file cites the right one | VERIFIED | Gap closed. The plan's `cited()` gate returns 0 for all three of its citations (`CONVENTIONS.md:77`, `CLAUDE.md:484`, `CLAUDE.md:486`). The other citations of changed map documents (`CONVENTIONS.md:20-22`, `:36`, `CONCERNS.md:142`) and `:77` hold the same line text as at 9d7749f1, the commit before the batch |

**Score:** 9/9 truths verified (0 present, behavior-unverified)

### The changed sentence

`CONVENTIONS.md:55` now says that the check fails on a backticked name "in a `.kt` file of the `main` source set of any
module". This matches the scope (`ArchitectureScopes.kotlinSources()` collects `.kt` files only) and both probes: the 11
`.kt` plants were named, and the plant in a precompiled script plugin was not. No tracked `.kt` file under `src/main`
lies outside `src/main/kotlin`, so the source-set filter drops none. The first line of the bullet, which alone is copied
into `.claude/CLAUDE.md`, is unchanged.

### Required Artifacts and Key Links

At 293d5dc8: `verify.artifacts` 4/4 passed, `verify.key-links` 2/2 verified. The new class is run by `check` through the
`architectureTest` suite of `:code-rules`, and `ScopeSanityArchitectureTest` fails when the scope loses `backend/`,
`tooling/` or `build-logic/src/main/`.

### Behavioral Spot-Checks and Commands

At 454605f9:

| Command | Result |
|---------|--------|
| `scripts/lint.sh claude-md claude-md-citations link-anchors typos vale` | 5 passed, 0 failed (Vale: 0 errors, 3 warnings in `docs/agent-skills-survey.md`) |

At 293d5dc8, still valid by the empty diff above:

| Command | Result |
|---------|--------|
| `./gradlew :code-rules:check :code-rules:architectureTest --rerun :architecture-rules:check :architecture-rules:architectureTest --rerun :koverVerify :checkCoverageTiers spotlessCheck` in the lane | `BUILD SUCCESSFUL`; 18 executed, 41 from cache, 79 up-to-date. Both architecture suites ran again; the component and integration tests behind coverage were up to date |
| `./gradlew :architecture-rules:generateCatalogues` (clone) | exit 0, no diff |
| Planted `.kt` files, 11 modules, `:code-rules:architectureTest` | exit 1, all 11 named |
| Same 11 plants, `:architecture-rules:architectureTest` | exit 1 by `java.lang.OutOfMemoryError: Java heap space` in script compilation, so no rule result; not counted |
| Planted `.kt` files in three trees, both suites with `--rerun` (clone) | `:architecture-rules` exit 0; `:code-rules` exit 1, all three named |
| Planted function in a precompiled script plugin of build-logic, `:code-rules:architectureTest` | exit 0, not found (N1) |
| Same plant, `:build-logic:detektPrecompiledScripts` | exit 1, `FunctionNaming` |
| Planted function in `tooling/doctor`, `:doctor:detektMain` | exit 1, `FunctionNaming` |
| `scripts/lint.sh link-cycles` | passed; `.claude` skills, ADRs and docs are unchanged since |

The scratch clone was removed. Nothing was planted in the lane. Qodana and the whole lint belong to the orchestrator. No
probe scripts apply. No link was added or moved by 454605f9.

### Requirements Coverage

| Requirement | Source | Status | Evidence |
|-------------|--------|--------|----------|
| TEST-15 (prose names only in test sources, enforced statically) | 261226-qa2-PLAN.md | SATISFIED | Konsist rule over every `.kt` production source; detekt `FunctionNaming` also covers precompiled script plugins |

### Notes (no action required)

| ID | Where | Finding |
|----|-------|---------|
| N1 | `ProductionFunctionNamingArchitectureTest.kt:10-11` | The rule reads `.kt` files only, so a backticked function in `build-logic/src/main/kotlin/*.gradle.kts` passes it; `check` still fails through detekt (`build-logic/build.gradle.kts:120`). The map now says `.kt`; the class KDoc says "the `main` source set of every ... module" and leaves the file kind to the KDoc of `ArchitectureScopes.kotlinSources()`. The scope is the same as before the move |
| N2 | `config/detekt/detekt.yml:46-47` | detekt `FunctionNaming` (test sources excluded) is a second, broader check that rejects the same backticked names. It predates this task |
| N3 | `ProductionFunctionNamingArchitectureTest.kt:55` | By reading the pattern, not run: an extension receiver that holds `*`, parentheses or `->` is not matched. The pattern is moved character for character |

No debt markers in the changed Kotlin files.

### Advisory (New Scope, Unevidenced)

None.

### Coupling and Cohesion (ADR-0029, whole artifacts)

| Artifact | 1 purpose | 2 one owner | 3 direction | 4 name |
|----------|-----------|-------------|-------------|--------|
| `ProductionFunctionNamingArchitectureTest.kt` | yes | yes for authored text; overlap with detekt (N2) | yes | yes; the name is broader than the backtick ban alone |
| `RuleTagArchitectureTest.kt` | yes, both rules serve the tagged tests | `TEST_SOURCE_SETS` is a copy, held by a pending todo | yes | yes |
| `RuleCatalogue.kt` | unchanged state, one foreign reader gone | held by pending todos | yes | yes |
| Three map documents | yes | yes, each line cites its check | yes | yes |

No second authored copy of the rule or its pattern stands outside the new class. `RuleTagArchitectureTest` is still
named in ADR-0009, `orchestrate-gsd`, `TESTING.md` and pending todos, each for the tag rules or the file, which stay.

### Human Verification Required

None.

### Gaps Summary

No gaps. The rule, its reader and its planted case stand in their own class in `:code-rules`, nothing of them is left in
`:architecture-rules`, planted names in every module with a `.kt` production source fail the new check, the map names
the new place and says which files the check reads, and the stale citation is corrected.

---

_Verified: 2026-12-26T13:30:00Z_
_Verifier: Claude (gsd-verifier)_
