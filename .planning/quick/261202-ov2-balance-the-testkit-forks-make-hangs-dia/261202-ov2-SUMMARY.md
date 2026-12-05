---
phase: quick-261202-ov2
plan: 01
subsystem: testing
tags: [gradle, testkit, github-actions, junit, mise, ci]
status: complete
requires:
  - phase: quick-261202-dsd
    provides: COURSES_TESTKIT_DIR, the testkit-deps cache steps and the functional-test-results artifact
provides:
  - four balanced single-fork TestKit lanes behind functionalTestLanes, wired into check and CI
  - JUnit per-test timeout with thread dump, step timeout, watchdog and failure dumps, functional-test-diagnostics
  - corrected TestKit dependency cache paths with lock cleanup before the save
  - TOML-aware mise inputs of the functional-test decision step
affects: [build-logic, ci, adr-0010, adr-0004, verify-touched-modules]
actuals:
  tokens: 35700
  tasks: 3
  commits: 5
plan_head_before: 95de9e4d9fe25e943bb5f064a06b24a696e8c996
plan_head_after: 7d45210993728d6a4f6109a68680419436f1a402
tech-stack:
  added: []
  patterns:
    - "Explicit single-fork Test lanes plus a lifecycle task instead of round-robin forks of one Test task"
    - "Stub-jcmd hermetic shell tests for a CI diagnostics script"
    - "python3 -I with stdlib tomllib for a fail-safe TOML comparison in a CI decision step"
key-files:
  created:
    - build-logic/src/functionalTest/resources/junit-platform.properties
    - scripts/ci/dump-java-processes.sh
    - scripts/ci/test-dump-java-processes.sh
    - .planning/quick/261202-ov2-balance-the-testkit-forks-make-hangs-dia/261202-ov2-ci-reference.json
  modified:
    - build-logic/build.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - .github/workflows/ci.yml
    - scripts/ci/functional-test-inputs.sh
    - scripts/ci/test-functional-test-inputs.sh
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - docs/adr/0004-gsd-configuration.md
    - docs/tooling.md
    - .claude/skills/verify-touched-modules/SKILL.md
key-decisions:
  - "check and CI run the TestKit suite through functionalTestLanes (four single-fork lanes with explicit class lists, lane 4 by exclusion); functionalTest stays for focused --tests runs"
  - "Per-test JUnit timeout 8 m in SEPARATE_THREAD mode with thread dump on timeout (chosen by a 5-second probe)"
  - "Fixture-daemon Metaspace stays at TestKit's 384m: peak measured 295 MB (77 percent), no OutOfMemoryError: Metaspace"
  - "mise.toml and mise.lock compared with python3 -I and stdlib tomllib (taplo is not on the runner before the decision); every non-tool table counts"
requirements-completed: [CICD-01, INFRA-12, TEST-11]
duration: 106min
completed: 2026-12-02
---

# Phase quick-261202-ov2 Plan 01: Balance the TestKit forks, make hangs diagnosable and narrow the mise suite inputs Summary

**The build-logic TestKit suite runs in four balanced single-fork lanes behind `functionalTestLanes`, a hanging run
now fails per test after 8 minutes with a thread dump and leaves JVM dumps and binary results as
`functional-test-diagnostics`, the TestKit cache deletes its lock files before the save, and a `mise.toml` or
`mise.lock` change counts as a suite input only when a `tomllib` comparison finds a change outside other tools'
`[tools]` entries.**

## Performance

- Duration: about 106 minutes (11:20Z to 13:06Z)
- Tasks: 3 of 3
- Files: 13 changed (4 created, 9 modified)

## Accomplishments

- Part 2: `functionalTestLane1` to `functionalTestLane4` (single fork each; lanes 1 to 3 explicit lists, lane 4 by
  exclusion; configuration-time duplicate check), lifecycle task `functionalTestLanes` in `check`, shared settings
  declared once (15 `"../X"` literals unchanged), one shared TestKit home default; CI runs and excludes the lanes and
  uploads `functionalTestLane*/*.xml`.
- Part 3: `junit-platform.properties` (8 m, SEPARATE_THREAD, thread dump), `scripts/ci/dump-java-processes.sh` with 37
  hermetic tests, `Functional tests` step `timeout-minutes: 22` with an 18-minute watchdog, a failure-or-cancel dump
  step, and the `functional-test-diagnostics` artifact (dumps plus `build-logic/build/test-results/*/binary/`, 7 days).
  The job keeps `timeout-minutes: 30`.
- Part 1: restore and save list the single path `${{ runner.temp }}/gradle-test-kit/caches/modules-2`; a main-only step
  with the save step's `if:` deletes `*.lock` and `gc.properties` before the save; the comments and ADR-0010 state the
  CI-measured effect.
- Part 4: TOML-aware comparison in `scripts/ci/functional-test-inputs.sh`, `.mise/locks` no longer an input, 31 new
  `mise` cases (162 tests in all, was 131).
- ADR-0010 second amendment of 2026-12-02, updated living text in ADR-0010, ADR-0004, docs/tooling.md and the
  verify-touched-modules skill; CI reference JSON (median normalised window 393.3 s).

## Measurements (local; machine: 10 CPUs, 32 GiB, macOS 27.2.1, Temurin 25.0.5.1+2, Gradle 9.9.3)

Method: 261202-dsd (fresh outer Gradle home with the mirror init script and the wrapper symlinked; S0 cold TestKit home,
every later run a fresh TestKit home with only `caches/modules-2` of the S0 seed copied without `*.lock` and
`gc.properties`, passed as `COURSES_TESTKIT_DIR`) plus `--max-workers=4`, every run `--rerun` (A1 through
`functionalTestLanes`, whose lanes had no history and executed).

| Run | Code | Load before | Gradle | XML window | Sum of class times | Fork / lane ends (s) | Start spread | Last class | Files / tests / skipped |
|-----|------|-------------|--------|------------|--------------------|----------------------|--------------|------------|-------------------------|
| S0 | HEAD, 4 forks, cold | 1.95 | 8m 17s | 364.9 s | 753.7 s | 92.9, 97.6, 198.3, **364.9** (CiMavenMirror fork) | 0.0 s | ToolingTableCheck | 28 / 311 / 0 |
| B1 | HEAD, 4 forks, warm | 10.12 | 5m 54s | 240.1 s | 507.0 s | 39.5, 78.0, 149.6, **240.1** (CiMavenMirror fork) | 0.0 s | ToolingTableCheck | 28 / 311 / 0 |
| B2 | HEAD, 4 forks, warm | 35.68 | 5m 28s | 206.8 s | 494.2 s | 67.6, 77.9, 142.0, **206.8** (CiMavenMirror fork) | 0.0 s | ToolingTableCheck | 28 / 311 / 0 |
| A1 | lanes via functionalTestLanes, warm | 4.13 | 4m 54s | 180.8 s | 468.0 s | L1 108.9, **L2 180.8**, L3 119.4, L4 59.0 | 0.0 s | UpstreamRecordCheck (lane 2) | 28 / 311 / 0 |
| A2 | lanes named with --rerun, warm | 5.33 | 4m 34s | 173.8 s | 489.8 s | L1 129.8, **L2 173.8**, L3 113.9, L4 72.4 | 0.0 s | UpstreamRecordCheck (lane 2) | 28 / 311 / 0 |

S0 critical fork chain: CiMavenMirror 157, ContainerImageInputs 34, Diagrams 52, Formatting 23, LineWidth 4, TestSuites
88 and five small classes. `lanes-check.py` passed on A1 and A2 (exactly the four lane directories, each with exactly
its planned seven classes, 28 files, 311 tests, 0 skipped, lane start spread 0.0 s under `--max-workers=4`). Locally
lane 2 (TestSuites, Formatting, QualityGates) ends last because those classes weigh more on the Mac than on the runner;
no CI number is claimed for the lanes (the reading method is in the ADR-0010 second amendment).

## Task 2 probes

- Timeout probe (default temporarily `5 s`, SEPARATE_THREAD): `:build-logic:functionalTest --tests
  '*CiMavenMirrorFunctionalTest' --rerun` ended in 22 s (BUILD FAILED, as intended) with 4 of 4 tests failing
  `java.util.concurrent.TimeoutException: <test name>() timed out after 5 seconds`, each caused by an
  `ExecutionTimeoutException` whose stack is the blocked `DefaultGradleRunner.build` call; the class XML system-out held
  the dump of every thread, with the test thread `junit-timeout-thread-1` WAITING inside GradleRunner. SEPARATE_THREAD
  kept; `8 m` restored (the file never held `5 s` in a commit).
- Dump probe 1 (90 s and about 230 s after the first lane task line): 12 and 5 JVMs dumped. Locally lanes 1, 3 and 4 had
  ended by 90 s, so probe 1 held one test worker of this run (lane 2) and its fixture daemon. Probe 2 (about 25 s and
  64 s after the line; the workers were 64 s old): 15 JVMs with three test workers (lanes 1 to 3; lane 4 ended at
  44.8 s) each with its `Test worker` thread inside GradleRunner, and their three fixture daemons; at the second dump
  the daemons had stopped between `jcmd -l` and the dump (AttachNotSupportedException written into their files, script
  exit 0).
- Binary results: a running lane keeps `binary/in-progress-results-generic.bin` (lane 2: 4096 bytes at probe 1), a
  finished lane has `binary/results-generic.bin` (final size when the lane ends); `output-events.bin` stayed 0 bytes.
- Canary: a random hex value in `COURSES_DUMP_CANARY` reached every fixture build; `grep -rF` of both runs' values over
  all four probe directories found nothing. The TestKit daemon logs list environment variable names (not values) at
  debug level, so the daemon-log copy stays.
- Metaspace (TestKit default `-XX:MaxMetaspaceSize=384m`, `-Xmx512m`): fixture daemons used 295.2 MB (77 %), 256.8 MB
  (67 %), 193.1 MB (50 %) and 187.0 MB (49 %). No `OutOfMemoryError: Metaspace` and no `DaemonDisappearedException` in
  any log of this task or in the copied daemon logs. Peak below 85 %: the limit stays 384m, GradleFixture and
  ExecutableOnPathFunctionalTest unchanged.

## Task Commits

1. Task 1 (tracer): `0882178` test(quick-261202-ov2): run the build-logic TestKit suite in four balanced lanes.
   Tracer verify re-run end to end and passed before expansion.
2. Task 2: `ea0149d` ci(quick-261202-ov2): make a hanging functional-test run diagnosable and delete the cache lock
   files before saving
3. Task 3: `7240de7` ci(quick-261202-ov2): count mise changes as functional-test inputs only through the job's settings
   and tools; `3c8e41a` docs(quick-261202-ov2): record the TestKit lanes, the hang diagnostics, the cache correction and
   the mise inputs
4. Qodana fix: `7d45210` fix(quick-261202-ov2): write the nested-class pattern of a lane as a multi-dollar string

## Planner choices kept

- The decision step compares with the runner image's `python3` and stdlib `tomllib` under `-I`, not taplo, because the
  image does not ship taplo and mise-action installs it only after the decision.
- Only the `[tools]` entries of tools the job does not install are ignored; `min_version`, `[settings]`, `[env]` and
  every other table count (the fail-safe reading).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] ktfmt layout of build-logic/build.gradle.kts**
- Found during: Task 1 (the regression-gate build failed in `:spotlessKotlinGradleCheck`)
- Fix: applied the two reported layout changes with the Edit tool (no `spotlessApply`, the file is governed); reran
  `:build-logic:check` and the build on the formatted content.
- Commit: 0882178

**2. [Rule 1 - Bug] Qodana CanConvertToMultiDollarString / CanUnescapeDollarLiteral (2 problems)**
- Found during: Task 3, first Qodana run on 3c8e41a (exit 255)
- Fix: the nested-class pattern is now `$$"**/$$simpleName$*.class"`; same pattern text, so the lanes' task inputs are
  unchanged (their results came FROM-CACHE and `lanes-check.py` passed on them). Qodana reran on 7d45210: exit 0.
- Commit: 7d45210

**3. [Rule 1 - Bug] Vale spelling errors on `Metaspace` and `jcmd` in the ADR**
- Fix: rephrased with code spans (`VM.metaspace`, `jcmd`) and "class-metadata"; no vocabulary entry added.
- Commit: 3c8e41a

**4. [Rule 3 - Blocking] ps keyword**
- `ps -o etimes` does not exist on macOS, so the dump script uses `etime` (works on Linux and macOS).
- Commit: ea0149d

### Other deviations

- Dump probe timing: the plan's 90 s and 180 s probes came after most local lanes had ended (local lanes take 45 to
  190 s), so a second probe run dumped at about 25 s and 64 s. No probe held all four live test workers: lane 4 ends
  within about 45 s locally, before the earliest dump of run 2. Three live workers with their GradleRunner stacks and
  their fixture daemons were captured; the four lanes' simultaneous start is shown by the XML of A1 and A2.
- The timeout probe's XML shows the blocked thread's stack in the failure text and in the dump; the JDK ThreadInfo
  format prints `WAITING`, not the literal `java.lang.Thread.State` the behavior block names.
- Edits to the Task 3 scripts were drafted early (RED run: 152 passed, 10 failed against the old script), set aside in
  the session scratchpad and re-applied with the Edit tool after the Task 2 commit, so that every Task 1 and Task 2 gate
  ran on exactly the committed content.
- The CI lint renormalisation check was first run with staged changes in the index (which it reports as a diff); it was
  rerun on the committed HEAD 3c8e41a with a clean index and passed.

## Verification (verify-touched-modules section 7)

| Command | Result | Commit |
|---------|--------|--------|
| `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL in 2m 59s (lanes executed) | 0882178 content |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL in 23s (lanes UP-TO-DATE) | 0882178 content |
| `mise x -- ./gradlew :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 0882178 content |
| `mise x -- actionlint`; `mise x -- zizmor --no-progress .github/workflows .github/actions` | clean; no findings | 0882178 content |
| `mise x -- bash scripts/ci/test-functional-test-inputs.sh` | 131 passed, 0 failed | 0882178 content |
| Task 1 dry-run guards (`check --dry-run` 5 lane lines, 0 `functionalTest SKIPPED`; build-job dry-run 0 lane lines; ci.yml greps 2 / 0 / 1; 15 literals) | as expected | 0882178 content |
| `python3 -I lanes-check.py A1-results` / `A2-results` | exit 0 / exit 0 | 0882178 content |
| `mise x -- ./gradlew :build-logic:check --console=plain` | BUILD SUCCESSFUL (lanes UP-TO-DATE: they executed and passed on this exact content in probe run 2) | ea0149d content |
| `mise x -- ./gradlew build --console=plain`; `spotlessCheck` | BUILD SUCCESSFUL; BUILD SUCCESSFUL | ea0149d content |
| `actionlint`, `zizmor`, `git ls-files -z '*.sh' \| xargs -0 -r mise x -- shellcheck` | clean | ea0149d content |
| `mise x -- bash scripts/ci/test-dump-java-processes.sh` | 37 passed, 0 failed (RED first: 14 passed, 23 failed on a no-op stub) | ea0149d content |
| Task 2 ci.yml greps (0 negated paths, 2 path lines, 14 skip conditions, 1 `timeout-minutes: 22`, 2 dump calls, 1 diagnostics artifact, 3 `timeout-minutes: 30`) | as expected | ea0149d content |
| `mise x -- bash scripts/ci/test-functional-test-inputs.sh` (mise python 3.15.2 and PATH python 3.12.1) | 162 passed, 0 failed (31 `ok   - mise` lines) both | 7240de7 |
| `mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL | 3c8e41a |
| CI lint steps: actionlint, zizmor, shellcheck, editorconfig-checker, reuse lint, typos, vale, renormalisation check, renovate-config-validator --strict, docker compose config --quiet | all PASS | 3c8e41a |
| every shell test `git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh'` (12 scripts) | all "N passed, 0 failed" | 3c8e41a |
| `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-ov2 scripts/qodana.sh` | exit 255, 2 problems (fixed in 7d45210) | 3c8e41a |
| `:build-logic:check`, `build`, `:tooling:architecture:architectureTest spotlessCheck` after the fix | BUILD SUCCESSFUL x3 (lanes FROM-CACHE, lanes-check passed on their results) | 7d45210 content |
| `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-ov2 scripts/qodana.sh` | exit 0, 0 problems, "analysing the committed HEAD 7d45210" | 7d45210 |

Nothing was pushed. The measurement directory `$HOME/.cache/axon5-dcb-courses/quick-261202-ov2` is deleted after this
SUMMARY; `pgrep -fl '[q]uick-261202-ov2'` found no process.

## Open Points

- Read the lanes' CI effect with the ADR-0010 method (normalised XML windows of every lane directory, speed factor
  against `261202-ov2-ci-reference.json`) from at least three runs after the merge, against the reference median of
  393 s.
- Debug sessions `testkit-warm-cache-no-gain` and `testkit-ci-speedup-gap` can record their fixes as applied.
- The first main run after the merge starts a new `testkit-deps` cache version (the path list changed).

## Self-Check: PASSED

- Files: junit-platform.properties, dump-java-processes.sh, test-dump-java-processes.sh, 261202-ov2-ci-reference.json
  exist.
- Commits 0882178, ea0149d, 7240de7, 3c8e41a, 7d45210 are ancestors of HEAD.
