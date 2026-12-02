---
phase: quick-261202-dsd
plan: 01
subsystem: build-logic TestKit suite, CI functional-test job
tags: [testkit, ci, actions-cache, gradle, build-logic, adr-0010]
status: complete
requires:
  - quick-261201-x4k (four-fork TestKit suite, GradleFixture default and included modes)
  - debug session testkit-ci-speedup-gap (root causes 1 and 2, fixes 1, 2 and 4)
provides:
  - COURSES_TESTKIT_DIR -> testKitDir system property -> GradleRunner.withTestKitDir wiring (CI only)
  - testkit-deps Actions cache of the fixtures' caches/modules-2, written from main only
  - functional-test-results artifact (XML of every executed run, 30 days)
  - daemon JVM mismatch test in the default mode (five included-mode tests left)
affects:
  - .github/workflows/ci.yml functional-test job
  - build-logic functionalTest task and GradleFixture
tech-stack:
  added: []
  patterns:
    - "@Internal CommandLineArgumentProvider for an optional, location-only system property"
    - "actions/cache restore plus main-only save with identical path lists and lock/gc.properties exclusions"
key-files:
  created: []
  modified:
    - build-logic/build.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt
    - .github/workflows/ci.yml
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - docs/tooling.md
    - .planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md
decisions:
  - "The TestKit home location is an @Internal argument-provider value read lazily from COURSES_TESTKIT_DIR, so it never enters the functionalTest cache key or the configuration cache fingerprint; verified by a configuration-cache reuse that switched back to the default home"
  - "GradleFixture.governance lost its includeBuildLogic parameter, because no caller passes it after the mismatch test moved to the default mode"
  - "The DaemonJvmCheckFunctionalTest helper writes toolchainVersion=25 itself (buildJdkProperties), because every caller passed 25 and Qodana reported SameParameterValue"
metrics:
  duration: "about 95 minutes (10:13 to 11:48, 2026-12-02)"
  completed: 2026-12-02
actuals:
  tokens: 7035
  tasks: 3
  commits: 4
plan_head_before: 2d74a5e9b3f7983549023981b4b229005fa62a56
plan_head_after: 5fa7f1c
---

# Phase quick-261202-dsd Plan 01: Warm the TestKit fixture dependency cache in CI Summary

The CI `functional-test` job now gives the TestKit fixtures their own home (`COURSES_TESTKIT_DIR`, forwarded by an
`@Internal` argument provider as `testKitDir` and used by `GradleFixture.withTestKitDir`), restores its
`caches/modules-2` with `actions/cache/restore` and saves it from passing main runs only; the daemon JVM mismatch test
runs in the default mode so no fixture daemon runs on JDK 21; every executed run uploads its XML results as
`functional-test-results`. Locally a restored dependency cache cut the CI-like run from 7 min 45 s to 5 min 41 s
(test window 357 s to 238 s).

## Commits

| Task | Commit | Message |
| ---- | ------ | ------- |
| 1 | 608fb06 | ci(quick-261202-dsd): cache the TestKit fixtures' dependencies in the functional-test job |
| 2 | 1542eee | test(quick-261202-dsd): check the daemon JVM mismatch without a JDK 21 fixture daemon |
| 3 | 202fef0 | docs(quick-261202-dsd): record the TestKit dependency cache and the five included-mode tests |
| Qodana fix | 5fa7f1c | test(quick-261202-dsd): write the daemon JVM properties at the build JDK without a parameter |

Nothing was pushed. The branch is the executor worktree branch `worktree-agent-ac4061164d3e48fe4`.

## Measurements

Machine: 10 CPUs, 32 GiB, macOS 27.2.1, Temurin 25.0.5.1+2, Gradle 9.9.3. Each run: a fresh outer Gradle home with the
mirror init script in `init.d` and only the wrapper distribution symlinked (emulates the CI runner), four forks,
`:build-logic:functionalTest --rerun --console=plain`.

| Run | Code | TestKit home | Gradle duration | XML window | Sum of class times | Files / tests / skipped | Class ending last | `caches/modules-2` | Load before |
| --- | ---- | ------------ | --------------- | ---------- | ------------------ | ----------------------- | ----------------- | ------------------ | ----------- |
| R0 | 2d74a5e (before) | default, cold (`build-logic/build` absent) | 8m 27s | 383.7 s | 828.5 s | 28 / 308 / 0 | ToolingTableCheckFunctionalTest | 423M | 1.95 |
| R1 | Decisions 1 and 2 | `tk-cold`, fresh | 7m 45s | 356.7 s | 762.4 s | 28 / 308 / 0 | NoticeCheckFunctionalTest | 422M | 4.17 |
| R2 | Decisions 1 and 2 | `tk-warm`, only `caches/modules-2` of tk-cold without `*.lock`/`gc.properties` | 5m 41s | 237.7 s | 502.8 s | 28 / 308 / 0 | ToolingTableCheckFunctionalTest | 421M | 13.93 (29.79 after) |

Between 103 and 123 s of each Gradle duration lie outside the test window (outer-build downloads into the fresh outer
home; R0 also compiled build-logic from scratch). R2 shared the machine with another agent's suite run, so its numbers
are pessimistic. The CI effect is not measured yet (see Open Points).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Cleanup] Removed the unused `includeBuildLogic` parameter of `GradleFixture.governance`**
- **Found during:** Task 2
- **Issue:** after the mismatch test left the included mode, no caller passed the parameter.
- **Fix:** dropped it and said in the KDoc that the governance fixture runs in the default mode.
- **Files modified:** GradleFixture.kt
- **Commit:** 1542eee

**2. [Rule 1 - Bug] Qodana SameParameterValue on the properties helper of DaemonJvmCheckFunctionalTest**
- **Found during:** Task 3, `scripts/qodana.sh` on 202fef0 (exit 255, 1 problem)
- **Issue:** after the rewrite every caller passed `"25"` to `properties(version)`.
- **Fix:** the helper is now `buildJdkProperties()` and writes `toolchainVersion=25` itself, with a KDoc saying why.
- **Files modified:** DaemonJvmCheckFunctionalTest.kt
- **Commit:** 5fa7f1c

**3. [Rule 1 - Format] spotlessKotlinCheck wrapped a KDoc line of GradleFixture** (Task 2, fixed by `spotlessApply`
before commit 1542eee) and **Vale flagged `functionalTest` as code** in the ADR (Task 3, back-ticked before 202fef0).

**4. Ledger file not written.** The worktree sandbox refused writes under `.git/worktrees/...`, so the plan ledger was not
persisted; `plan_head_before` is the known plan commit 2d74a5e and `commits: 4` is `git log --oneline 2d74a5e..HEAD`.

## Deferred Issues (out of scope, pre-existing, local only)

- **TestKit fixture daemons can exhaust Metaspace locally.** Fixture daemons run with TestKit's default
  `-XX:MaxMetaspaceSize=384m` and serve up to about 180 fixture builds each in one suite run (non-heap 72 to 79 percent
  at the end of a passing run). Three `:build-logic:check` runs on 5fa7f1c (11:30 to 11:40) failed with
  `DaemonDisappearedException` / `StreamCorruptedException` after `java.lang.OutOfMemoryError: Metaspace` in a daemon
  (113, 2 and 1 failed tests); the daemons wrote `build-logic/java_pid<pid>.hprof` (about 300 MB each, deleted). A fifth
  run passed with 308 tests, 0 failures. Not caused by this plan (local runs use the same default home and daemons as
  before); CI starts fresh daemons each run. A remedy (for example a `gradle.properties` with
  `org.gradle.jvmargs` in every fixture, or fewer builds per daemon) is a separate decision.
- **`ContainerImageInputsFunctionalTest > changing a catalog image runs the integration suite again` flaked** twice
  (UP_TO_DATE instead of SUCCESS after the catalog change) while the machine had a load average above 20 from another
  agent's suite; it passed in the other eight runs of this plan.

## Threat Flags

None beyond the plan's threat model. T-dsd-03 check: `TEST-...DaemonJvmCheckFunctionalTest.xml` has an empty
`<system-out>`, and no result file matches `PATH=`, `HOME=`, `GITHUB_` or `TOKEN`.

## Verification

| # | Command | Result | Content / commit |
| - | ------- | ------ | ---------------- |
| 1 | probe: `COURSES_TESTKIT_DIR="$M/tk-probe" mise x -- ./gradlew :build-logic:functionalTest --tests '*NoticeCheckFunctionalTest' --rerun --console=plain`, then the same without the variable | BUILD SUCCESSFUL twice; home created in tk-probe and not in the default location, then the default home used with "Configuration cache entry reused" | 608fb06 |
| 2 | Task 1 grep gates (withTestKitDir 1, requireConventionsLoaded 1, COURSES_TESTKIT_DIR 2, `"../X"` literals 15, restore 2, save 2, non-comment modules-2 paths 6, cache-hit 1, results name 1, always() 1, skip conditions 11) | all as expected | 608fb06 |
| 3 | `mise x -- actionlint` | clean | 608fb06, 202fef0 |
| 4 | `mise x -- zizmor --no-progress .github/workflows .github/actions` | No findings | 608fb06, 202fef0 |
| 5 | `bash scripts/ci/test-functional-test-inputs.sh` | `131 passed, 0 failed` | 608fb06 (also in the 11-script run on 202fef0) |
| 6 | `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL in 4m 7s | 608fb06 |
| 7 | `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` | BUILD SUCCESSFUL in 31s | 608fb06 |
| 8 | `mise x -- ./gradlew :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 608fb06 |
| 9 | `mise x -- ./gradlew :build-logic:functionalTest --tests '*DaemonJvmCheckFunctionalTest' --rerun --console=plain` | 9 tests, 0 failures; with the mutation (`.java-version` 25) 1 failure, `UnexpectedBuildSuccess` at line 51; mutation reverted | 1542eee |
| 10 | Task 2 grep gates (`properties("21")`/includeBuildLogic 0, toolchainVersion=25 1, JDK 21 1, included-mode opt-ins 2, count after R1 and R2 `28 308 0`) | all as expected | 1542eee |
| 11 | `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL in 3m 59s; after the spotlessApply KDoc rewrap BUILD SUCCESSFUL in 4s (functionalTest UP-TO-DATE, bytecode unchanged) | 1542eee |
| 12 | `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` | first `:spotlessKotlinCheck` FAILED (KDoc line width), fixed; then BUILD SUCCESSFUL in 28s | 1542eee |
| 13 | `mise x -- ./gradlew :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 1542eee |
| 14 | `mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 202fef0 |
| 15 | `git ls-files -z '*.sh' \| xargs -0 -r mise x -- shellcheck` | clean | 202fef0 |
| 16 | `mise x -- editorconfig-checker` | clean | 202fef0 |
| 17 | `mise x -- reuse lint` | compliant with REUSE 3.3 | 202fef0 |
| 18 | `git ls-files -z \| xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude` | clean | 202fef0 |
| 19 | `git ls-files -z -- '*.md' \| xargs -0 -r mise x -- vale --no-global --config .vale.ini` | first 1 error (`functionalTest` as code), fixed; then 0 errors in 64 files | 202fef0 |
| 20 | line-ending renormalisation check of the lint job (temporary index copy, `git add --renormalize .`, `git diff --cached --exit-code --stat`) | no change | 202fef0 |
| 21 | `mise x -- renovate-config-validator --strict renovate.json5` | validated | 202fef0 |
| 22 | `docker compose config --quiet` | exit 0 | 202fef0 |
| 23 | `git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' \| xargs -0 -r -n1 bash` | 11 scripts, every one `N passed, 0 failed` | 202fef0 |
| 24 | `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-dsd scripts/qodana.sh` | exit 255, 1 problem (SameParameterValue), HEAD 202fef0 | 202fef0 |
| 25 | `mise x -- ./gradlew :build-logic:check --console=plain` | runs 1 to 4 failed (ContainerImageInputs flake; Metaspace OOM of fixture daemons, see Deferred Issues); run 5 BUILD SUCCESSFUL in 2m 56s, 28 files, 308 tests, 0 skipped, 0 failures | 5fa7f1c |
| 26 | `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` | BUILD SUCCESSFUL | 5fa7f1c |
| 27 | `mise x -- ./gradlew :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 5fa7f1c |
| 28 | `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-dsd scripts/qodana.sh` | exit 0, 0 problems, HEAD 5fa7f1c | 5fa7f1c |

The Task 1 tracer gate passed: its automated verify ran end to end on the committed content before Task 2 started.

## Open Points

- Read the CI effect from the pull request's own run (no cache saved yet, so it shows only the mismatch-test change)
  and from the next two main runs after the merge (the first saves `testkit-deps-*`, the second is the first warm run),
  using the `functional-test-results` artifact; then record the numbers in the ADR-0010 amendment of 2026-12-02.
- Debug session `testkit-ci-speedup-gap` can record fix 1 and fix 4 as applied and fix 2 as replaced by the
  default-mode mismatch test (author decision of 2026-12-02).
- The round-robin fork imbalance (root cause 2) is still open.
- The local TestKit daemon Metaspace exhaustion (Deferred Issues) needs a decision.

## Self-Check: PASSED
