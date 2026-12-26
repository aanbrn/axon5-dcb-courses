---
phase: quick-261225-usx
verified: 2026-12-25T16:45:47Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".planning/quick/261225-usx-declare-one-repositoryroot-extension-for-the-convention-plug/261225-usx-PLAN.md"
  - ".planning/quick/261225-usx-declare-one-repositoryroot-extension-for-the-convention-plug/261225-usx-SUMMARY.md"
  - "backend/architecture-rules/build.gradle.kts"
  - "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts"
  - "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
  - "build-logic/src/main/kotlin/courses.licences.gradle.kts"
covered_digest: "v4:sha256:c60303329705dc16bf5b994c93913849cc462017ce51ea931bb68e327c46d443"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261225-usx: Read root files through Gradle's settings directory - Verification Report

**Goal (BATCH.json entry, refined by PLAN planning decision 1):** the convention plugins and
`backend/architecture-rules/build.gradle.kts` share one owner of the repository root, the build works with isolated
projects and the configuration cache, and the todo is closed. The plan chose Gradle's `layout.settingsDirectory`
instead of a `Project.repositoryRoot` extension. That recorded choice counts as the goal.

**Verified on:** HEAD `ec795131359735691a28c58f2ed8629d1ae85be6` (item commits `2bbcb872`, `d33011a4`)
**Status:** passed, with warnings
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | No build script of the root build and no applied convention plugin declares the repository root for itself (cases of planning decision 4 aside) | VERIFIED | `git grep` for `isolated.rootProject`, `rootProject.layout`, `rootProject.file`, `rootProject.projectDir`, `rootDir` over `*.kts`/`*.kt` exits 1. A wider search (`settingsDirectory`, `repositoryRoot`, `..`, `parentFile`) finds only the decision 4 cases |
| 2 | The four scripts read root files through `layout.settingsDirectory`, without a local value, comment or suppression | VERIFIED | Uses at `courses.licences.gradle.kts:30`, `courses.kotlin-library.gradle.kts:30,55,138,170`, `courses.architecture-tests.gradle.kts:37,46`, `architecture-rules/build.gradle.kts:75,83,89`. The diff of `2bbcb872` only removes the declarations and replaces the uses. The remaining `@Suppress` above `testing` is for the test suite API |
| 3 | Every task gets the same root files; `:build-logic:check` and root `build` pass with configuration cache and isolated projects; `generateCatalogues` leaves the pages unchanged | VERIFIED | Orchestrator log `e5-build.log` on this HEAD: `BUILD SUCCESSFUL in 7m 32s`, `build rc 0`, lanes 1-4 and `:build-logic:check` ran. Own behavioral checks below |
| 4 | The closed todo says why no extension was written | VERIFIED (with a factual error, warning 1) | `completed/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md`, `## Outcome`; pending copy is gone |
| 5 | Every line citation in pending todos into `courses.kotlin-library.gradle.kts` names the lines of the cited code | VERIFIED | `53-57` detekt block; `153-167` suppression analysis task; `59-189` stale-suppression mechanism; `69` `val checkStaleSuppressions`; `191-232` `checkTestFixtures`; `201` its registration. Old-citation count is 0 |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 5/5 passed, exit 0. `verify.key-links`: 4/4 verified, exit 0. All four scripts are applied by the
build, and the root build log shows their tasks running.

### Behavioral Spot-Checks

All fault planting ran in a scratch clone of this HEAD with `--no-build-cache`; the clone is removed.

| Behavior | How | Result |
|----------|-----|--------|
| Both `architectureTest` input trees resolve to the repository root | Edit REQUIREMENTS.md, a golden JSON and `Tags.kt` of another module, rerun `:code-rules:architectureTest --info` | PASS: not up-to-date, naming all three files under `scannedDataFiles` / `scannedKotlinFiles` |
| Catalogue inputs resolve to the root | Edit REQUIREMENTS.md, rerun `:architecture-rules:generateCatalogues --info` | PASS: `catalogueSources` changed; the generator ran in the root; no page changed |
| Licence policy and detekt config are read from the root | Edit both, rerun `:contracts-kernel:checkDependencyLicences :contracts-kernel:detektMain` | PASS: `policy` and `config` inputs changed |
| `.java-version` is read from the root | Set it to another major version, rerun `:contracts-kernel:compileKotlin` | PASS: `javaVersion` input changed |
| Guard: licence policy directory replaced by `layout.projectDirectory` | `DependencyLicenceCheckFunctionalTest` | PASS: fails (1 of 18) |
| Guard: `modulePath` base replaced | `StaleSuppressionCheckFunctionalTest` | PASS: fails (2 of 6) |
| Guard: `.java-version` directory replaced | `ConventionsFunctionalTest` | PASS: fails (2 of 6) |
| Guard: detekt config directory replaced | `QualityGatesFunctionalTest` | PASS: fails (3 of 8) |
| Guard: both architecture-test trees replaced | `TestSuitesFunctionalTest` | NOT CAUGHT: passes (warning 2) |
| The method is not incubating in the used Gradle | `javap` on `ProjectLayout` of 9.9.4; javadoc per release | PASS for 9.9.4; incubating from 8.13 to 9.3, stable from 9.4.0 |

### Probe Execution

No probes declared or implied.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-10 | SATISFIED | Root build and `:build-logic:check` pass with configuration cache and isolated projects |
| INFRA-12 | SATISFIED | The duplicated declaration is gone; no new convention or helper was added |

### ADR-0029 review questions (whole artifacts)

| Artifact | Result |
|----------|--------|
| `courses.licences.gradle.kts` | Yes to 1, 3, 4. Question 2: the header `:8-11` restates the "Per module, not aggregated" reason of `docs/adr/0012-dependency-licence-policy.md:46-50` (predates the item) |
| `courses.kotlin-library.gradle.kts` | 1 and 4 no (open rename todo). 2 also no: `build-logic/build.gradle.kts` copies its detekt wiring, which the "Guard the detekt wiring" todo tracks, although the PLAN table says yes. 3 yes |
| `courses.architecture-tests.gradle.kts` | Yes to 1, 3, 4. Question 2: warning 3 |
| `backend/architecture-rules/build.gradle.kts` | 2 and 3 yes; 1 and 4 no for the module (open split todo) |
| Closed todo and the two repointed todos | Yes; the factual error of warning 1 aside |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, placeholder or new suppression in the changed lines.

| # | File | Line | Finding | Severity |
|---|------|------|---------|----------|
| 1 | `.planning/todos/completed/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md` | 33 | "the call is stable since Gradle 8.13" is false. `getSettingsDirectory` was added in 8.13 as `@Incubating` and stayed so through 9.3; it is stable from 9.4.0. Suggested text: "the call exists since Gradle 8.13 and is not incubating in 9.9.4". The wrong wording comes from PLAN task 2; the decision itself holds | Warning |
| 2 | `build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts` | 37, 46 | No test fails when the two input trees point at another directory: the suite then serves cached green results. The current wiring is correct (proven above). Predates the item, but T-usx-02 of the PLAN overstates what the functional tests cover | Warning |
| 3 | `build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts` | 10-12, 39 | The skipped-directory rule is written here and in `tooling/code-rules/.../ArchitectureScopes.kt:105-107`. The pending todo "Give the excluded-directory list of the build one owner" names neither file. Predates the item | Info |

### Follow-up places

The SUMMARY list is complete for this item: `CONVENTIONS.md:142-145` and `:402-403`, `CONCERNS.md:193` (new numbers
`:25-34` and `:64-75,180` match the code), `.claude/CLAUDE.md:229`, `STATE.md:162`. No other stale mention or line
citation was found.

### Human Verification Required

None.

### Gaps Summary

No gaps. The four declarations of the repository root are gone, Gradle's settings directory is the one owner, and the
build passes. Fix warning 1 before the record ships. `scripts/qodana.sh` and `scripts/lint.sh` belong to the
orchestrator and were not run here.

---

_Verified: 2026-12-25T16:45:47Z_
_Verifier: Claude (gsd-verifier)_
