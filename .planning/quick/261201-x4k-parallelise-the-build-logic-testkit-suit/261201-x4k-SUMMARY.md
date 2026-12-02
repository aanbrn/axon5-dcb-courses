---
phase: quick-261201-x4k
plan: 01
subsystem: build-logic tests
tags: [gradle, testkit, functionalTest, ci, adr-0010]
status: complete
requires: []
provides:
  - TestKit fixtures that load build-logic from a frozen snapshot jar via withPluginClasspath
  - functionalTest in four forks
affects: [build-logic, ci functional-test job, ADR-0010, ADR-0004]
tech-stack:
  added: []
  patterns:
    - Sync task output as a @Classpath CommandLineArgumentProvider input (inferred task dependency, no dependsOn)
    - Cross-fork FileChannel lock for included-build fixtures
    - GRADLE_RO_DEP_CACHE on the outer Gradle home for TestKit builds
key-files:
  created:
    - .planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md
  modified:
    - build-logic/build.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ConventionsFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/DiagramsFunctionalTest.kt
    - .github/workflows/ci.yml
    - scripts/ci/functional-test-inputs.sh
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - docs/adr/0004-gsd-configuration.md
    - docs/tooling.md
    - .planning/phases/01-repository-build-ci-foundation/01-RESEARCH.md
decisions:
  - "TestKit fixtures load build-logic from a frozen snapshot jar via withPluginClasspath; six tests keep includeBuild under a cross-fork lock; GRADLE_RO_DEP_CACHE on the outer Gradle home; functionalTest runs in four forks (ADR-0010 amendment 2026-12-02)"
metrics:
  duration: ~60 min
  completed: 2026-12-02
actuals:
  tokens: 13000
  tasks: 3
  commits: 6
plan_head_before: e198d1f350696ec7b5b33801bd5dc37251878bfb
plan_head_after: 394adfa
---

# Phase quick-261201-x4k Plan 01: Parallelise the build-logic TestKit suite Summary

The build-logic TestKit suite now runs in four forks: default fixtures inject a frozen copy of the build-logic jar
(`syncPluginUnderTest`) through `GradleRunner.withPluginClasspath`, six tests keep `includeBuild` of the real directory
under a cross-fork `FileChannel` lock, every fixture build reads the outer dependency cache through
`GRADLE_RO_DEP_CACHE`, and a cold local run went from 13 min 25 s (one fork) to 3 min 41 s (four forks) with 308 tests
green.

## Measurements

Machine: Mac with 10 cores and 32 GB, macOS 27.2.1, Temurin 25.0.5.1+2, Gradle 9.9.3. Every run is
`mise x -- ./gradlew :build-logic:functionalTest --rerun --console=plain`; "cold" means
`build-logic/build/tmp/functionalTest/work` deleted first. Memory is the summed RSS of all `java` processes, sampled every
20 s.

| Run | Code | Forks | TestKit home | Exit | Gradle duration | XML window | Tests (files) | Peak java RSS | Load average |
|-----|------|-------|--------------|------|-----------------|------------|---------------|---------------|--------------|
| Baseline | e198d1f (= 667e052 code) | 1 | cold | 0 | 13m 25s | 804 s | 307 (28), 0 skipped/failed/errors | not sampled | about 3 |
| After, cold | Task 2 content before the detekt refactor | 4 | cold | 0 | 3m 41s | 219 s | 308 (28), 0 skipped/failed/errors | 5.9 GiB (idle sample 2.0 GiB) | 6 to 11 |
| After, warm | same | 4 | warm | 0 | 3m 51s | 229 s | 308 (28), 0 skipped/failed/errors | 4.8 GiB (idle sample 0.4 GiB) | 8 to 11 |
| `:build-logic:check` | 9388f87 content | 4 | warm | 0 | 4m 5s (whole check) | 242 s | 308 (28), 0 skipped/failed/errors | not sampled | about 7.5 |
| `:build-logic:check` after the Qodana fix | 394adfa content | 4 | warm | 0 | 3m 56s (with spotlessCheck) | 231 s | 308 (28), 0 skipped/failed/errors | not sampled | not recorded |

The machine was busy with other work during the four-fork runs (load average 6 to 11), so the four-fork numbers are
pessimistic. The warm run was not faster than the cold one, because the slowest fork (the one that holds
`CiMavenMirrorFunctionalTest`, whose fixture compiles the included build-logic) bounds the window either way. No CI wall
time is claimed; it is to be read from the first CI run that executes the suite.

## Included-mode tests (six)

- `CiMavenMirrorFunctionalTest`: all four tests (their subject is the repositories of the real included `build-logic`
  build); the configuration cache reuse test holds the lock across both of its runs through `GradleFixture.exclusively`.
- `DaemonJvmCheckFunctionalTest`: `different majors fail and name the regeneration command` (its fixture daemon runs on
  JDK 21).
- `DiagramsFunctionalTest`: `check depends on checkDiagrams` (courses.root wires root `check` to the included build).

## Mutation check

`.java-version must hold` changed to `.java-version must contain` in
`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt`, then
`mise x -- ./gradlew :build-logic:functionalTest --tests '*ConventionsFunctionalTest' --console=plain`:

- `> Task :build-logic:jar` and `> Task :build-logic:syncPluginUnderTest` executed (not UP-TO-DATE).
- 6 tests completed, 1 failed: `a java-version file that is not a numeric JDK major version fails the build with its
  text`. `BUILD FAILED`.
- Reverted with the Edit tool; `git diff --quiet -- build-logic/src/main` held, and HEAD equals 667e052 for
  `build-logic/src/main`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The canary could not pin the code-source path**
- **Found during:** Task 2
- **Issue:** Gradle loads an injected jar from a copy in the TestKit home's transforms cache
  (`.gradle-test-kit/caches/9.9.3/transforms/<hash>/transformed/original/build-logic.jar`), so the printed code source
  never ends with `/plugin-under-test/build-logic.jar`. The copy is byte-identical to the snapshot (same SHA-256).
- **Fix:** the canary prints `INCLUDED-BUILDS [...]` and the SHA-256 of the jar the `courses.root` class came from, and
  asserts that no build is included, that the first `pluginClasspath` entry ends with `/plugin-under-test/build-logic.jar`
  and that its SHA-256 matches. An included-mode fixture would print `INCLUDED-BUILDS [build-logic]`, so the canary
  still pins the loading path. ADR-0010 describes the canary in these terms.
- **Commit:** 9388f87

**2. [Rule 1 - Bug] A race the per-run lock would leave open**
- **Found during:** Task 1 (design review, before any race was observed)
- **Issue:** `a second run with the init script reuses the configuration cache` runs two included-mode builds; between
  them the JDK 21 test of another fork could recompile build-logic and break the configuration cache reuse.
- **Fix:** `GradleFixture.exclusively` is public and reentrant per fixture; that test wraps both runs in it.
- **Commit:** 6c2c460

**3. [Rule 3 - Blocking] detekt TooManyFunctions on GradleFixture (13 > 11)**
- **Found during:** Task 2, `:build-logic:check`
- **Fix:** `pathWithout`, the new guard `requireConventionsLoaded` and its signature list moved to file-level private
  declarations; no suppression.
- **Commit:** 9388f87

**4. [Rule 1 - Bug] Qodana TaskMissingDescription on syncPluginUnderTest**
- **Found during:** Task 3, first `scripts/qodana.sh` run (exit 255, 1 problem)
- **Fix:** the Sync task has a description.
- **Commit:** 394adfa

**5. Process: first baseline attempt cancelled**
- The first baseline run started while the build script was being edited; the fixtures include the real build-logic,
  so the edit could reach nested builds. The edit was undone, the run cancelled after about a minute, and the baseline
  re-run from a cold TestKit home on the unchanged code. Only the clean re-run is reported.

**6. Wording:** the plan's verification said "28 result files" for 308 tests; that holds (the canary is in an existing
class).

## Verification

| Command | Result | Commit |
|---------|--------|--------|
| `mise x -- ./gradlew :build-logic:functionalTest --tests '*ConventionsFunctionalTest' --tests '*CiMavenMirrorFunctionalTest' --tests '*DaemonJvmCheckFunctionalTest' --tests '*DiagramsFunctionalTest' --console=plain` (tracer) | BUILD SUCCESSFUL, 35 tests | 6c2c460 content |
| Task 1 grep gates and `--dry-run` naming `:build-logic:syncPluginUnderTest`; no `dependsOn` on the sync task | all hold | 6c2c460 |
| `mise x -- ./gradlew :build-logic:functionalTest --rerun --console=plain` cold and warm (four forks) | BUILD SUCCESSFUL, 28 files, 308 tests, 0 skipped/failed/errors each | 9388f87 content before the detekt refactor |
| `mise x -- ./gradlew :build-logic:check spotlessCheck --console=plain` | BUILD SUCCESSFUL (functionalTest executed: 308 tests) | 394adfa |
| `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` | BUILD SUCCESSFUL | 394adfa |
| `mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 394adfa |
| `bash scripts/ci/test-functional-test-inputs.sh` | 131 passed, 0 failed; INPUTS identical to 667e052 | ed22bca |
| `mise x -- actionlint` | clean | 394adfa |
| `mise x -- zizmor --no-progress .github/workflows .github/actions` | no findings | 394adfa |
| `git ls-files -z '*.sh' \| xargs -0 -r mise x -- shellcheck` | clean | 394adfa |
| `mise x -- editorconfig-checker` | clean | 394adfa |
| `mise x -- reuse lint` | compliant, 948/948 | 394adfa |
| `git ls-files -z \| xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude` | clean | 394adfa |
| `git ls-files -z -- '*.md' \| xargs -0 -r mise x -- vale --no-global --config .vale.ini` | 0 errors, 0 warnings, 0 suggestions in 62 files | 394adfa |
| `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-x4k scripts/qodana.sh` (first run) | exit 255, 1 problem (TaskMissingDescription), HEAD d3185dd | d3185dd |
| `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-x4k scripts/qodana.sh` | exit 0, 0 problems, HEAD 394adfa | 394adfa |
| `git diff --quiet 667e052 HEAD -- .planning/config.json build-logic/src/main` | unchanged | 394adfa |

## Commits

- 6c2c460 test(quick-261201-x4k): load the conventions from a frozen build-logic jar in TestKit fixtures
- 9388f87 test(quick-261201-x4k): run the build-logic TestKit suite in four forks
- ed22bca ci(quick-261201-x4k): describe the parallel TestKit suite in the functional-test job
- e990532 docs(quick-261201-x4k): record the parallel TestKit suite
- d3185dd docs(quick-261201-x4k): complete todo - Parallelise the build-logic TestKit suite
- 394adfa fix(quick-261201-x4k): describe the syncPluginUnderTest task

## Decision for STATE.md

TestKit fixtures load build-logic from a frozen snapshot jar via withPluginClasspath; six tests keep includeBuild under
a cross-fork lock; GRADLE_RO_DEP_CACHE on the outer Gradle home; functionalTest runs in four forks (ADR-0010 amendment
2026-12-02).

The todo `2026-11-30-parallelise-build-logic-testkit-suite.md` was completed through the GSD verb (`query
todo.complete`); its line under Pending Todos in STATE.md is for the orchestrator to remove.

## Open points for the author

- The ADR-0004 revisit trigger "the build-logic TestKit suite becomes fast enough to join the test gate" now applies.
  Whether it joins the gate is a decision on `.planning/config.json` (governed), out of scope here.
- The CI wall time of the four-fork suite is to be read from the first CI run that executes it and recorded in the
  ADR-0010 amendment of 2026-12-02 then.

## Threat Flags

None beyond the plan's threat model (T-x4k-04 is the accepted read-only cache risk, recorded in ADR-0010).

## Self-Check: PASSED
