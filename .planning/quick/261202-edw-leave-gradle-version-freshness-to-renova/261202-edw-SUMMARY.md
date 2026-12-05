---
phase: quick-261202-edw
plan: 01
subsystem: qodana-governance
tags: [qodana, gradle, renovate, governance, adr]
requires: []
provides:
  - "Qodana profile with LatestMinorVersion switched off, pinned as the only switched-off inspection"
  - "checkQodanaProfile disabledTools policy input"
  - "ADR-0018 amendment of 2026-12-02: Renovate alone keeps the Gradle wrapper current"
affects: [qodana-gate, renovate, docs/tooling.md, PROJECT.md Key Decisions]
tech-stack:
  added: []
  patterns: ["add-alongside policy input (disabledTools next to toolLevels)"]
key-files:
  created: []
  modified:
    - .qodana/profiles/courses.xml
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/tooling.md
    - .planning/PROJECT.md
key-decisions:
  - "Renovate alone keeps the Gradle wrapper current; LatestMinorVersion is switched off in the committed profile (author decision 2026-12-02)"
  - "The profile, not a qodana.yaml exclude, carries the switch-off, so the IDE and the gate agree"
requirements-completed: [CICD-04, CICD-01]
duration: about 55 min (plus a failed and a repeated Qodana run)
completed: 2026-12-02
status: complete
actuals:
  tokens: 21000
  tasks: 3
  commits: 2
plan_head_before: 855511da42365b3307e53bd78df2770da6027fc8
plan_head_after: 3536b7d3504f714933dfdb48841156f14377e902
---

# Phase quick-261202-edw Plan 01: Leave Gradle version freshness to Renovate Summary

The committed Qodana profile switches `LatestMinorVersion` off, and `checkQodanaProfile` pins it, through a new `disabledTools` input, as the only switched-off inspection. ADR-0018, `docs/tooling.md` and the PROJECT.md Key Decisions record the author decision of 2026-12-02.

## Commits

| Task | Commit    | Message                                                                           |
| ---- | --------- | --------------------------------------------------------------------------------- |
| 1    | `81abe09` | ci(qodana): switch off LatestMinorVersion and leave Gradle version freshness to Renovate |
| 2    | `3536b7d` | docs: record that Renovate alone keeps the Gradle wrapper current                 |
| 3    | none      | proof run and this SUMMARY (not committed by the executor)                        |

Nothing was pushed. `git rev-list --count 855511d..HEAD` prints 2.

## What changed

- `.qodana/profiles/courses.xml`: one self-closing element, `LatestMinorVersion` with `enabled="false" level="WARNING" enabled_by_default="false"`, last child of `<profile>`; header comment extended by one sentence without element text.
- `QodanaProfileCheck.kt`: `@get:Input abstract val disabledTools: SetProperty<String>`, passed into `ProfilePolicy`; the report line names the switched-off count; class KDoc updated.
- `QodanaProfileRules.kt`: `ProfilePolicy.disabled`; `toolProblems` expects `enabled` and `enabled_by_default` to be `false` for a name in `policy.disabled` and `true` otherwise. All other rules are unchanged.
- `courses.governance.gradle.kts`: `"LatestMinorVersion" to "WARNING"` in `toolLevels`, `disabledTools.add("LatestMinorVersion")`, policy comment rewritten in prose.
- `QodanaProfileCheckFunctionalTest.kt`: three new tests (switching back on, enabled by default, removed element) and the rename of the old "a disabled tool" test; 33 tests, 0 skipped, 0 failures. The `UnusedSymbol` fixture is unchanged and still fails.
- ADR-0018: front matter date 2026-12-02, three deviations in "The profile", new closing section `### Gradle version freshness` (problem, options, outcome and guard, consequences, confirmation, revisit).
- `docs/tooling.md`: Qodana section (three deviations, `LatestMinorVersion` off, extended `checkQodanaProfile` failure list) and the Notes cooldown bullet (9.9.3 kept as history, past tense, no prediction of later failures).
- `.planning/PROJECT.md`: 9.9.3 row final sentence replaced; new Key Decisions row of 2026-12-02 (43 table rows).

## RED evidence (Task 1)

After the profile and tests were changed and before the guard, `mise x -- ./gradlew checkQodanaProfile --console=plain` failed:

```
Execution failed for task ':checkQodanaProfile' (registered by plugin 'courses.governance').
> The Qodana profile, entry-point list or exclude list of qodana.yaml deviates from the committed policy:
    inspection tool `LatestMinorVersion` is not allowed; the profile may configure only `Annotator`, `SameParameterValue`
```

After GREEN the same command printed `BUILD SUCCESSFUL`.

## Verification

Commit column: "81abe09 content" means the working tree that became commit `81abe09` (verified identical: no file changed between the run and the commit). "HEAD 3536b7d" is the final committed HEAD.

| Command | Result | Commit |
| ------- | ------ | ------ |
| `mise x -- ./gradlew checkQodanaProfile --console=plain` (RED, before the guard) | FAILED: "inspection tool `LatestMinorVersion` is not allowed" | working tree before 81abe09 |
| `mise x -- ./gradlew checkQodanaProfile --console=plain` (GREEN) | BUILD SUCCESSFUL | working tree before 81abe09 |
| `mise x -- ./gradlew :build-logic:check --console=plain` (first run) | BUILD SUCCESSFUL, but `spotlessKotlinCheck` of the next command then failed on a KDoc wrap, so this run is not counted | superseded |
| `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` (first run) | FAILED `:spotlessKotlinCheck`: KDoc reflow of `QodanaProfileCheck.kt` | superseded |
| `mise x -- ./gradlew spotlessApply --console=plain` | BUILD SUCCESSFUL, changed only `QodanaProfileCheck.kt` (comment wrap) | working tree |
| `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL (TestKit suite included; `QodanaProfileCheckFunctionalTest` 33 tests, 0 failures) | 81abe09 content |
| `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` | BUILD SUCCESSFUL (Docker engine up) | 81abe09 content |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | 81abe09 content |
| `mise x -- editorconfig-checker` | exit 0 | 81abe09 content |
| `mise x -- ./gradlew :tooling:architecture:architectureTest --console=plain` | BUILD SUCCESSFUL | 81abe09 content |
| Task 1 greps: profile element 1, `<inspection_tool ` 3, `enabled="false"` 1, `disabledTools.add("LatestMinorVersion")` 1, `policy.disabled` 1, `@Test` 33, `UnusedSymbol` 4 | all as expected | 81abe09 content |
| `git diff --quiet fedc2c2 -- qodana.yaml renovate.json5` | exit 0 (byte-identical) | 81abe09 and HEAD 3536b7d |
| `mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL; the architecture test showed UP-TO-DATE, so it was rerun on its own (next row) | 3536b7d content |
| `mise x -- ./gradlew :tooling:architecture:architectureTest --rerun --console=plain` | BUILD SUCCESSFUL, task executed | 3536b7d content |
| `mise x -- vale --no-global --config .vale.ini docs/adr/0018-qodana-profile-and-axon-framework-plugin.md docs/tooling.md` | 0 errors, 0 warnings, 0 suggestions (after fixing one `Google.LyHyphens` warning) | 3536b7d content |
| `mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0018-... docs/tooling.md .planning/PROJECT.md` | exit 0 | 3536b7d content |
| `mise x -- editorconfig-checker` | exit 0 | 3536b7d content |
| `mise x -- reuse lint` | compliant, 962/962 files | 3536b7d content |
| Task 2 greps (Amendment 1, `### Gradle version freshness` 1, date 1, `LatestMinorVersion` in ADR 5, "plus two deviations" 0 and 0, "fails the gate the same way" 0 and 0, Qodana section 1, Notes ADR link 1, Notes `9.9.3` 1, Key Decisions `LatestMinorVersion` 2, Key Decisions rows 43) | all as expected | 3536b7d |
| `scripts/qodana.sh` (work dir `$HOME/.cache/axon5-dcb-courses/qodana-edw`), first attempt | exit 137, "Qodana was terminated after running out of memory"; no analysis. Two other Qodana containers (quick tasks 261202-eop and 261202-dsd) shared the colima VM | HEAD 3536b7d |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-edw" scripts/qodana.sh`, second attempt, after the other runs ended | exit 0, "Analysis results: 0 problem detected", printed "analysing the committed HEAD 3536b7d" | HEAD 3536b7d |
| `actionlint` | exit 0 | HEAD 3536b7d |
| `zizmor --no-progress .github/workflows .github/actions` | "No findings to report" (5 ignored, 6 suppressed) | HEAD 3536b7d |
| `shellcheck` over the 27 tracked `*.sh` files (names from `git ls-files '*.sh'`, passed as arguments; see the note below) | exit 0, no output | HEAD 3536b7d |
| `git ls-files -z \| xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude` | exit 0 | HEAD 3536b7d |
| `git ls-files -z -- '*.md' \| xargs -0 -r mise x -- vale --no-global --config .vale.ini` | 0 errors, 0 warnings, 0 suggestions in 64 files | HEAD 3536b7d |
| Renormalisation check (CI step, run as a script from the scratchpad because the sandbox refuses the compound form) | `RENORM-OK` | HEAD 3536b7d |
| `mise x -- renovate-config-validator --strict renovate.json5` | "Config validated successfully" (a RE2 native-module warning is printed, environmental) | HEAD 3536b7d |
| `docker compose config --quiet` | exit 0 | HEAD 3536b7d |
| `git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' \| xargs -0 -r -n1 mise x -- bash` | exit 0, no `not ok` line | HEAD 3536b7d |
| `scripts/upstream/changed-dependencies.sh fedc2c2 HEAD` | "No dependency version changed." | HEAD 3536b7d |

Note on the shellcheck form: the sandbox refused `git ls-files -z '*.sh' | xargs -0 -r shellcheck` together with a redirect or status echo, so the tracked file list came from a plain `git ls-files '*.sh'` and went to shellcheck as arguments. The typos, Vale and shell-test steps ran in the CI pipeline form.

## Effective-profile comparison (Task 3)

- Baseline source: `$HOME/.cache/axon5-dcb-courses/qodana-x4k/results/log/effective.profile.xml` (run of 2026-12-02 08:00). Extracted with `grep -o '<inspection_tool class="[^"]*" enabled="true"' ... | sed ... | sort -u`: 1134 lines, including `LatestMinorVersion`.
- New run: `$HOME/.cache/axon5-dcb-courses/qodana-edw/results/log/effective.profile.xml`: 1133 lines.
- `comm -23 baseline new` printed exactly `LatestMinorVersion`. `comm -13 baseline new` printed nothing.
- `grep 'class="LatestMinorVersion"' <new> | grep -c 'enabled="true"'` printed 0.
- All 14 Gradle inspections are still enabled: `AvoidApplyPluginMethod`, `AvoidDependencyNamedArgumentsNotation`, `AvoidDuplicateDependencies`, `AvoidDuplicateRepositories`, `BintrayPublishingPlugin`, `ConfigurationAvoidance`, `DependencyNotationArgument`, `DeprecatedConfigurations`, `ForeignDelegate`, `IncorrectPluginDslStructure`, `JCenterRepository`, `MultipleRepositoryUrls`, `RedundantKotlinStdLibDependency`, `TaskMissingDescription`.
- `idea.log` names "Inspecting with the 'courses' profile" and the loaded plugins include "Axon Framework (io.axoniq.ide.intellij, 0.10.1)".

## Renovate lookup

`LOG_LEVEL=debug LOG_FORMAT=json mise x -- renovate --platform=local --dry-run=lookup --enabled-managers=gradle-wrapper` (exit 0), filtered with the plan's `jq` expression, printed `9.9.3 0`: Renovate tracks the wrapper at 9.9.3 and no newer Gradle exists today (0 updates).

## Governed files changed on this branch

The merge hook asks the author about these, and the pull request needs the `governance-approved` label:

- `.qodana/profiles/courses.xml`
- `build-logic/src/main/kotlin/courses.governance.gradle.kts`
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt`
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt`

`git diff --name-only fedc2c2..HEAD` lists exactly the eight planned files plus the quick task's PLAN.md (committed before dispatch).

## Left unchanged on purpose

- `qodana.yaml` (exclude list included): a path exclude would leave the IDE reporting what the gate ignores, and that list holds paths whose findings are expected.
- `renovate.json5`: it already says only that a release inside the cooldown is adopted by hand as an author-approved exception listed in `docs/tooling.md`, so it implies no standing problem.
- `checkStaleSuppressions`: it checks detekt ids in Kotlin sources only, and no suppression of `LatestMinorVersion` exists.

## Deviations from Plan

**1. [Rule 3 - Blocking] KDoc line wrap rejected by Spotless**
- **Found during:** Task 1, regression-gate build
- **Issue:** the extended class KDoc of `QodanaProfileCheck.kt` was not in ktfmt's wrap.
- **Fix:** `spotlessApply` (only that file changed), then every Task 1 gate was run again on the final content.
- **Files modified:** `QodanaProfileCheck.kt`
- **Commit:** `81abe09`

**2. [Rule 3 - Blocking] Qodana first attempt killed for memory**
- **Found during:** Task 3
- **Issue:** the first `scripts/qodana.sh` run exited 137 ("terminated after running out of memory") while two other Qodana containers (quick tasks 261202-eop and 261202-dsd) ran in the shared colima VM. No analysis ran.
- **Fix:** waited until no other Qodana container ran and repeated the identical command once; it exited 0 with 0 problems. No configuration was changed and nothing of another agent's was stopped.

**3. [Rule 1 - Bug] Vale warning in the new ADR text**
- **Found during:** Task 2
- **Issue:** `Google.LyHyphens` on "supply-chain cooldown".
- **Fix:** reworded to "the cooldown that protects the supply chain"; Vale then reported 0 warnings.
- **Commit:** `3536b7d`

The architecture suite was also run for Task 1 content (the skill requires it for `.kt` and `.kts` changes), although the plan lists it only for Task 2.

## Known Stubs

None.

## Threat Flags

None. The change narrows no trust boundary beyond the planned switch-off, which `checkQodanaProfile` pins (T-edw-01), and the effective-profile comparison confirms that only `LatestMinorVersion` left the gate.

## Self-Check: PASSED

- Commits `81abe09` and `3536b7d` are ancestors of HEAD.
- All eight files of `files_modified` exist and carry the changes listed above.
- Working tree clean apart from this SUMMARY (not committed, by instruction).
