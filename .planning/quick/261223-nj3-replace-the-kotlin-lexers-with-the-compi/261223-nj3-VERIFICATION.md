---
phase: quick-261223-nj3
verified: 2026-12-25T01:36:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/quick/261223-nj3-replace-the-kotlin-lexers-with-the-compi/261223-nj3-PLAN.md"
  - ".planning/quick/261223-nj3-replace-the-kotlin-lexers-with-the-compi/261223-nj3-SUMMARY.md"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheckFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/KotlinSourceParser.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionManifest.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/SuppressionSites.kt"
  - "docs/upstream/0016-detekt-compiler-plugins.md"
  - "gradle/libs.versions.toml"
  - "tooling/code-rules/build.gradle.kts"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/SuppressReasonArchitectureTest.kt"
  - "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinCodeView.kt"
  - "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinSourceParser.kt"
  - "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotation.kt"
  - "tooling/code-rules/src/test/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotationTest.kt"
covered_digest: "v4:sha256:b5a650acaeb9ce107be5ed06ba7626099d66f9f9c49f6645b3ec33b76076453c"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261223-nj3: verification report

**Goal:** Work plan unit E3. The Kotlin compiler front end replaces the hand-written Kotlin lexers, the two
stale-suppression tasks share one manifest type, and both todos are completed.
**Verified:** 2026-12-25 on `35f2dc02`, clean tree.
**Status:** passed
**Re-verification:** No, initial verification.

## Goal achievement

### Observable truths

| #   | Truth                                                                                      | Status   | Evidence |
| --- | ------------------------------------------------------------------------------------------ | -------- | -------- |
| 1   | The stale gate finds suppressions through the compiler PSI, only in an isolated worker      | VERIFIED | `StaleSuppressionVariants.kt:85-102` submits to `classLoaderIsolation` with `compilerClasspath`. Forced variants tasks passed twice; the first run stored a configuration cache entry and the second reused it. `:build-logic:dependencies --configuration runtimeClasspath` holds 0 compiler lines. The probe report has start-up cost and daemon residency, committed before the Task 2 commits |
| 2   | No hand-written lexer or regex parser of `@Suppress` remains; one set-up helper per build   | VERIFIED | `git grep` for the old scanner classes and escaped annotation regexes finds nothing (exit 1). `KotlinCodeView` uses `KotlinLexer`; `SuppressAnnotation` and `SuppressionSites` read `KtAnnotationEntry`; each build has its `KotlinSourceParser` |
| 3   | Array forms are found by all four checks and a bare rule-set id is checked                  | VERIFIED | Forced run of the three suites: 13, 11 and 3 tests, 0 failures. The stale functional test ran fresh in lane 3: 6 tests, 0 failures, with `@[...]`, `@file:[...]`, `exceptions` needed and `style` stale |
| 4   | Everything the old lexers caught is still caught                                            | VERIFIED | Independent comparison, see below: 0 differences. `KotlinCodeViewTest` unchanged (18 tests pass), `SuppressAnnotationTest` only gained lines (15 pass). 42 manifests equal the probe report hashes. `generateCatalogues` leaves the tree clean |
| 5   | One manifest type; sites, catalogue and manifest each in their own file                     | VERIFIED | `StaleSuppressionManifest.write` is called by the worker and `read` by the check. `SuppressionSites.kt` holds only `SuppressedId` and `SuppressionSites`; `DetektSuppressionSites.kt` is gone |
| 6   | All gates pass, todos completed, citations hold, no process of the plan is left             | VERIFIED | See the spot checks. Both todos are in `completed/` with an Outcome. 108 citations into build-logic and the catalog: 1 admitted (`courses.kotlin-library.gradle.kts:64-192`), 0 bad. Only the shared Gradle daemon and its Kotlin daemon remain, which D-13 allows and the SUMMARY names |

**Score:** 6/6 (0 behavior-unverified)

### Independent equivalence check

The executor's comparison was never committed, and it compared only the `:code-rules` parsers directly. I compiled the
merge-base (`f940b5e7`) `KotlinCodeView`, `SuppressAnnotation` and build-logic `SuppressionSites` beside the current
ones in the session scratchpad and ran both over all 284 tracked `.kt` and `.kts` files. The worktree was not touched.

- Mask differences: 0.
- `:code-rules` annotations: 23 old, 23 new, 0 differences, with and without `SuppressWarnings`.
- build-logic sites (name, id, line, offsets): 23 old, 23 new, 0 differences. No site is lost by the text filter.
- Extra shapes (array, file and use-site array, local, type and expression annotation, CRLF, BOM, script with shebang,
  named and multi-line arguments, mentions in strings and nested comments): both adapters behave as intended, and every
  offset selects its id.

### Artifacts and key links

`verify.artifacts`: 10 of 10 passed. `verify.key-links`: 5 of 5 verified. Both adapters are used by real callers: the
three suppression suites, `ContainerImageArchitectureTest`, the two catalogue generators of `:architecture-rules` and
the variants worker.

### Behavioral spot checks

All on `35f2dc02`.

| Command                                                                               | Result | Status |
| ------------------------------------------------------------------------------------- | ------ | ------ |
| `./gradlew build`                                                                     | BUILD SUCCESSFUL, 85 executed and 220 from cache; the four functional-test lanes executed; no compiler classpath warning | PASS |
| `checkStaleSuppressions` with forced variants tasks, twice                            | exit 0; entry stored, then reused; 42 manifests byte-identical to the baseline | PASS |
| Three suppression suites and `:code-rules:test` with `--rerun`                        | BUILD SUCCESSFUL | PASS |
| `:architecture-rules:generateCatalogues`                                              | no diff | PASS |
| `scripts/qodana.sh` (own work dir)                                                    | exit 0, 0 problems | PASS |
| `mise x -- scripts/lint.sh`                                                           | 18 steps, 18 passed, 0 skipped | PASS |

No probes are declared for this task.

### Requirements coverage

| Requirement | Status    | Evidence |
| ----------- | --------- | -------- |
| INFRA-09    | SATISFIED | One catalog entry `kotlin-compiler-embeddable` at `version.ref = "kotlin"`, used by both builds |
| INFRA-10    | SATISFIED | Configuration cache stored and reused with the worker |
| INFRA-12    | SATISFIED | build-logic takes the compiler from the catalog; `:build-logic:check` passes within `build` |
| TEST-13     | SATISFIED | Suppression checks cover more forms; Qodana 0 problems |
| AIDEV-06    | SATISFIED in the repository | No file of `governance/`, `config/` or `scripts/` changed; the `governance-approved` label is still needed on the pull request |

## Findings

No blockers. No `TBD`, `FIXME` or `XXX` marker and no new suppression outside test fixtures.

### Warnings

1. **One pending todo citation is now off by one line.** The new bullet at `.claude/CLAUDE.md:86` moves the shell test
   rule, so `.claude/CLAUDE.md:484-491` in
   `.planning/todos/pending/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md` (front matter
   line 7 and line 19) should read `485-492`. D-12 covers only build-logic and the catalog, so the plan's gate did not
   look here. The citation `487-488` in the ADR-0010 amendments todo was already stale at the merge base.
2. **`STATE.md` still lists both completed todos as pending** (lines 219 and 223), with links to files that moved. The
   lane does not edit `STATE.md`; the orchestrator closes this.

### Process findings

1. **Governed files edited by script.** The SUMMARY reports that `StaleSuppressionVariants.kt` and
   `StaleSuppressionCheck.kt` were edited with Python scripts and then rewritten with the Write tool. This went around
   the ask hooks of ADR-0015 at the time of the edit, against the Working Rule on governed paths. The content is
   confirmed: the committed files are the intended ones, and the diff of `4368e02f` holds only the `Suppress` text
   filter and the `writeVariants` extraction. Git cannot show which tool made an edit, so the rewrite itself is not
   verifiable. `4368e02f` also changes the governed `DetektSuppressionSites.kt` (the `mayHold` function), for which the
   SUMMARY names no tool. The author still sees all of it at the `governance-approved` label.
2. **Grants.** The SUMMARY asks the orchestrator to confirm the grants of the `git mv` and of the UP-0016 line, because
   the Task 3 executor saw none. The verification brief states that the author granted both on 2026-12-23. The
   repository holds no independent record of that.
3. **Lint ran after the fix commit `85a2dcba`** instead of before it. It passes on the current HEAD.

### Information

- D-02 changed: the compiler is not `compileOnly` but a non-transitive `suppressionCompiler` configuration prepended to
  the main compile classpath (`build-logic/build.gradle.kts`). The goal (never on the plugin classpath) holds. The
  missing warning depends on how Gradle 9.9.4 captures the classpath, so a Gradle upgrade could bring it back.
- The probe report describes Task 1; the later text filter and classpath change are described in the SUMMARY.
- No committed test covers the carriage-return replacement in the two `KotlinSourceParser` files. An ad hoc CRLF case
  passed here.
- `origin/main` has moved past the merge base `f940b5e7`; a trial merge is clean.

## Human verification required

None.

## Gaps summary

No gaps. The goal is achieved in the codebase.

---

_Verifier: Claude (gsd-verifier)_
