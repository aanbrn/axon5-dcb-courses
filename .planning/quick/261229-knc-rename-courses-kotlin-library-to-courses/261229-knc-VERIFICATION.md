---
phase: quick-261229-knc
verified: 2026-12-29T10:19:31Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/settings.json"
  - ".planning/quick/261229-knc-rename-courses-kotlin-library-to-courses/261229-knc-PLAN.md"
  - ".planning/quick/261229-knc-rename-courses-kotlin-library-to-courses/261229-knc-SUMMARY.md"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.detekt.gradle.kts"
  - "build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts"
  - "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
  - "config/detekt/stale-suppression-variants.yml"
  - "docs/adr/0010-test-levels-as-jvm-test-suites.md"
  - "docs/adr/0012-dependency-licence-policy.md"
  - "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
  - "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
  - "docs/tooling.md"
  - "docs/upstream/0035-detekt-plugin-default-language-version.md"
  - "governance/governed-paths.txt"
  - "scripts/governance/test-check-pr.sh"
  - "tooling/doctor/build.gradle.kts"
covered_digest: "v4:sha256:bda330861c7ff1abfd51e05116079598e611009936ff675fb0dc431668d95194"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 7/7
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-knc: verification report

**Goal:** the Kotlin JVM convention is `courses.kotlin-jvm`, the detekt gates live in `courses.detekt`,
`checkTestFixtures` lives in `courses.test-suites`, the copied detekt wiring is guarded by a test, and every plugin that
wires a gate is governed.

**Verified:** HEAD `3c761642` of `gsd/phase-4-kotlin-jvm-plugin`, base `6b1d05f8`, `origin/main` `d9e32504` merged.
**Status:** passed. The three warnings and N1 to N5 are corrected. No must-have regressed. No new remark.
**Re-verification:** yes. The first run checked `2f2292a3`, the second `76fdb7b3`, this one the diff up to the HEAD.

## The merge and the correction commits

- `bfff8ada` merges `d9e32504` (#361). `git show --remerge-diff` is empty, so nothing was changed by hand. The merged
  content adds no old plugin name.
- `76fdb7b3` changes comments, documents and one test line. The only other change in a Gradle script is the layout of
  the `plugins` block in `tooling/doctor/build.gradle.kts`.
- `3c761642` changes comments, wording and line wraps only, in five files. It touches no file of `build-logic`, and no
  line it adds is over 120 columns.
- The regions `DetektWiring` and `DetektCompilerErrorGate` are the same as at `2f2292a3`, and each copy equals its
  original.

## Observable truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Every Kotlin module gets its conventions from `courses.kotlin-jvm`; the old name is left only in records and dated notes | VERIFIED | `courses.test-suites.gradle.kts:8` applies it. All 10 Kotlin modules of the root build apply `courses.test-suites`, 8 directly and 2 through `courses.architecture-tests`. Outside `.planning` the old name is only in ADR-0010:229, ADR-0035:397 and :403, ADR-0041:96 and :106, UP-0017:32. |
| 2 | `courses.detekt` owns the detekt wiring and the stale-suppression gate and is applied by `courses.kotlin-jvm`; `checkTestFixtures` is wired in `courses.test-suites` | VERIFIED | `courses.kotlin-jvm.gradle.kts:8`, `courses.detekt.gradle.kts:33-180`, `courses.test-suites.gradle.kts:130-171`. At `2f2292a3` a test-fixtures dependency planted into `:doctor` of a clone failed `:doctor:checkTestFixtures`. |
| 3 | `check` runs every task it ran before; the only added tasks are those of the test suites of `:doctor` | VERIFIED | `check --dry-run` of a clone of `76fdb7b3`, since when no Gradle code changed: 599 tasks, the same list as at `2f2292a3`, none of the 576 of the base lost, every added one of `:doctor`. The added ones include five Kover tasks, which the SUMMARY now says. |
| 4 | Any change of the region `DetektWiring` in one file alone fails a functional test; lines outside it are not compared | VERIFIED | `QualityGatesFunctionalTest.kt:35-47`. I ran no functional test. The lane's reports, written at 17:17 after `76fdb7b3`, have `QualityGatesFunctionalTest` 9 tests, 0 failures, and 345 tests of 35 suites, 0 failures. The executor's five planted clones each show the expected failure. `build-logic` has not changed since. |
| 5 | An edit of any plugin that wires a required gate into a module needs `governance-approved` | VERIFIED | `governed-paths.txt:172,222-224`, one ask rule each. At this HEAD `checkClaudeGovernanceSettings` passed. At `76fdb7b3` `test-check-pr.sh` gave 170 passed, 0 failed, the new `courses.licences` case included; the entries and the test have not changed since. |
| 6 | ADR-0041, ADR-0010, ADR-0012, ADR-0035, tooling page, UP-0035, codebase map and generated CLAUDE.md name the new plugins | VERIFIED | Diffs read. `generate-claude-md` in a clone of `76fdb7b3` changes nothing, and no source of it changed since. |
| 7 | The two todos of 2026-12-20 lie in `completed` with their outcome | VERIFIED | Unchanged since the first run. |

**Score:** 7/7 truths verified, 0 behaviour-unverified.

## Artifacts and key links

At the first run `verify.artifacts` passed 7/7 and `verify.key-links` 5/5. The correction removes none of the required
contents or patterns, and `courses.kotlin-library.gradle.kts` is still gone.

## Old gates against the three new plugins

Compared line by line (`courses.kotlin-library` at `6b1d05f8` against the new files). Nothing is lost or weakened.

| Old setting or gate | New owner | Value |
|---|---|---|
| `java-library`, Kotlin JVM, Dokka, `courses.licences` | `courses.kotlin-jvm:5-9` | same |
| `dev.detekt` | `courses.detekt:11` | same |
| Platform alignment, JDK toolchain from `.java-version` | `courses.kotlin-jvm:14-27` | same |
| `allWarningsAsErrors`, `-Xjsr305=strict`, `-Xjspecify-annotations=strict` | `courses.kotlin-jvm:28-31` | same |
| `useJUnitPlatform`, `maxParallelForks` | `courses.kotlin-jvm:34-37` | same |
| Dokka `failOnWarning`, `check` on `dokkaGeneratePublicationHtml` | `courses.kotlin-jvm:39-41` | same |
| `buildUponDefaultConfig`, rule set, `source.setFrom()` | `courses.detekt:34-38` | same, the path now through `repositoryRoot` = `layout.settingsDirectory` |
| `check` on each type-resolved task, `DetektCompilerErrorGate` | `courses.detekt:40-44` | same |
| UP-0035 language and API version | `courses.detekt:115-124` | same |
| Variant analysis: ten type-resolution values, configs, `ignoreFailures`, reports | `courses.detekt:46-65,154-168` | same ten values, same settings |
| `checkStaleSuppressions` per compilation and module, compiler classpath | `courses.detekt:79-99,126-179` | same |
| `checkTestFixtures`, its `java-test-fixtures` sources, `check` on it | `courses.test-suites:139-171` | word for word |

## Governed list and ask rules

The three new entries and `courses.licences` cover every module convention plugin that wires one of the six gates
(compiler warnings, Dokka, detekt, stale suppressions, licences, test fixtures). Each of the four now has a boundary
case. The root and settings plugins were governed already. The diff of `.claude/settings.json` against the base is the
one old rule replaced by three.

`courses.architecture-tests` stays outside, as before this task. With its `check` line removed in a clone of
`2f2292a3`, `:code-rules:check --dry-run` still held `:code-rules:architectureTest`, so an edit of that line alone does
not drop the suite. The plugin still declares the inputs of the suite (lines 31-69), and narrowing them could serve a
stale green result. That residue predates this task.

## Earlier remarks

| Remark | State | Check |
|---|---|---|
| W1, comment of the test input | corrected | `build-logic/build.gradle.kts:341-343` names both regions; true |
| W2, no boundary case for `courses.licences` | corrected | `test-check-pr.sh:892`; passes |
| W3, tooling page overstated the copy | corrected | `docs/tooling.md:176-179` names the two regions; true |
| S1, Kover tasks unnamed | corrected in SUMMARY | coverage D3; the plan keeps its wording |
| S2, loop without lead comment | corrected | `courses.detekt:101-102`; true |
| S4, `:doctor` without a reason | corrected | `tooling/doctor/build.gradle.kts:3`; true |
| S7, S8, ADR-0041 wording | corrected | lines 62, 86, 105-106 |
| S9, governed list comments | corrected in part, the rest kept on purpose | the comment at :219-221 is fixed. The sentence on CI naming the checks stays under "Outside the boundary" (:37-39): moving it shifts line numbers that other documents cite, and the open todo T-42 rewrites that block |
| S12, "other conventions" | corrected | `courses.detekt:27` |
| S14, `ci.yml` line range | corrected | `CONCERNS.md:193,289` |
| S3, S5, S6, S11, S13 | left on purpose | they predate the task, are generator output or are named in the pull request |
| S10, `STATE.md:169,189` | open | follows with the record step |
| N1, stale line number | corrected | `CONCERNS.md:52` says 429, which is the `check(...)` line |
| N2, lines over 120 | corrected | ADR-0041, `tooling.md` and `governed-paths.txt` rewrapped or reworded |
| N3, "every module" | corrected | `tooling/doctor/build.gradle.kts:3` says "every Kotlin module" |
| N4, tooling page read wider than the region | corrected | it now says the shared rule set and the type-resolved tasks in `check` |
| N5, "the rule" | corrected | ADR-0041:105 says "the rule on module convention plugins" |

## New remarks

None.

## Review questions of ADR-0029

Questions: 1 one purpose, 2 one owner of each rule, 3 one-way links, 4 name, 5 place.

| Artifact | 1 | 2 | 3 | 4 | 5 | Findings |
|---|---|---|---|---|---|---|
| `courses.kotlin-jvm` | yes | no | yes | yes | yes | `allWarningsAsErrors` and Dokka `failOnWarning` are written again in `build-logic/build.gradle.kts:48,125`, unguarded (predates) |
| `courses.detekt` | yes | no | no | yes | yes | S3 (the task-name rule at :41 and :107); its comment at :29-30 names its copier, needed for "change both" |
| `courses.test-suites` | yes | yes | yes | yes | yes | Purpose is broad (suites, coverage, images, native access, fixtures gate), mostly predates |
| `build-logic/build.gradle.kts` | yes | yes | yes | yes | yes | The two copies are guarded by tests |
| `tooling/doctor/build.gradle.kts` | yes | yes | yes | yes | yes | none |
| `QualityGatesFunctionalTest`, `GradleFixture`, the three other tests | yes | yes | yes | yes | yes | none |
| `stale-suppression-variants.yml`, `.claude/settings.json` | yes | yes | yes | yes | yes | none; the ask rules derive from the list and are checked |
| `governed-paths.txt` | yes | no | no | yes | yes | Restates the ADR-0041 boundary and lists consumers (predates, open todo T-42); S9 |
| `test-check-pr.sh` | yes | yes | yes | yes | yes | none |
| ADR-0041 | yes | yes | yes | yes | yes | S5, S6 |
| ADR-0010, 0012, 0035, UP-0035 | yes | yes | yes | yes | yes | S13 |
| `docs/tooling.md` | yes | no | yes | yes | yes | Duplications elsewhere on the page have their own open todos (predates) |
| Codebase map, generated `CLAUDE.md`, work plan, todos | yes | yes | yes | yes | yes | Copies by design or records; S10, S11 |

Question 5, the facts for what moved:

- Detekt wiring: places compared were the old plugin (now `courses.kotlin-jvm`) and a plugin of its own. Every module
  passes through either, by way of `courses.test-suites`. A neighbour precedent is `courses.licences`, one plugin for
  one gate.
- `checkTestFixtures`: places compared were `courses.kotlin-jvm` and `courses.test-suites`. All 10 Kotlin modules of the
  root build pass through the second. The `java-test-fixtures` handling of the suites stands there already. The author
  named this place in the todo. A module that applies only `courses.kotlin-jvm` would lack the gate
  (`CONCERNS.md:286-291` records that).
- The wiring test: beside the comparison of the gate class, run by the same functional-test tasks.

## Checks run

- On a clone of `3c761642`, passed: `checkAdrs`, `checkClaudeGovernanceSettings`, `spotlessCheck`. `vale`, `typos` and
  `editorconfig-checker` passed on the files the last commit changed, as far as each tool reads them.
- On clones of `76fdb7b3`, passed: `check --dry-run`; `checkUpstreamRecords`, `checkToolingInventory`, `:doctor:check`;
  `test-check-pr.sh`; `generate-claude-md` without a diff.

## Not run here

I ran no Qodana, full build, functional tests or whole lint. The orchestrator reports for `76fdb7b3`: Qodana 0 problems,
the shell tests passed and `:build-logic:check` successful. Of these I saw only the functional-test reports in the lane.
The SUMMARY's results are not evidence of this report.

## Anti-patterns

No `TBD`, `FIXME` or `XXX` marker was added. No stub.

---

_Verifier: Claude (gsd-verifier)_
