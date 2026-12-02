---
status: diagnosed
trigger: "DATA_START --diagnose expected: with the TestKit fixtures' dependency cache restored (PR #61, ADR-0010 amendment of 2026-12-02), the \"Functional tests\" step of the CI functional-test job gets about as much faster as it did locally, where the restored caches/modules-2 cut the test window from 357 s to 238 s (Gradle time 7m45s cold to 5m41s warm, four forks, 308 tests); actual: on the GitHub-hosted runner the step takes about the same warm as cold: run 278 (main, cache miss, saved) 7m41s, run 280 (PR #60, exact cache hit, 371 MB restored in 3 s) 8m17s, run 281 (main, restore-key hit) 7m08s, versus 8m09s for the four-fork suite before #61; also question whether a Renovate bump of npm:renovate in mise.toml/mise.lock (PR #60, run 282) needs to run the whole suite at all, since scripts/ci/functional-test-inputs.sh treats every mise config/lock change as a suite input; errors: none, all runs pass; timeline: since PR #61 merged 2026-12-02 ~05:58 UTC; repro: CI run ids 46821051004 (278), 46829736566 (280), 46830537217 (281), 46832693850 (282, in progress); each now uploads the per-class XML as artifact functional-test-results DATA_END"
created: 2026-12-02
updated: 2026-12-02
goal: find_root_cause_only
---

# Debug session: testkit-warm-cache-no-gain

## Symptoms

- expected: with the TestKit fixtures' dependency cache restored (PR #61), the CI "Functional tests" step speeds up about as much as locally (test window 357 s to 238 s; Gradle 7m45s cold to 5m41s warm; four forks, 308 tests).
- actual: warm and cold take about the same on the runner: run 278 (main, cache miss, saved) 7m41s; run 280 (PR #60, exact hit, 371 MB restored in 3 s) 8m17s; run 281 (main, restore-key hit) 7m08s; before #61 the four-fork suite took 8m09s.
- second question: whether a Renovate bump of npm:renovate in mise.toml/mise.lock (PR #60, run 282) needs to run the whole suite, since scripts/ci/functional-test-inputs.sh treats every mise config/lock change as a suite input.
- errors: none; all runs pass.
- timeline: since PR #61 merged on 2026-12-02 around 05:58 UTC.
- repro: CI runs 46821051004 (278), 46829736566 (280), 46830537217 (281), 46832693850 (282); each uploads the per-class XML as artifact `functional-test-results`.

## Constraints

- Diagnose only: no fix, no commit to code or CI, no push, no GitHub writes (read-only `gh` only).
- Prior diagnosis to build on: .planning/debug/testkit-ci-speedup-gap.md and the ADR-0010 amendment of 2026-12-02; quick task 261202-dsd (PLAN and SUMMARY under .planning/quick/261202-dsd-*).
- Do not run `docker image prune`, remove Docker images/containers not created by the session, or stop Gradle daemons not started by the session; leave no background command running.

## Current Focus

- kb_check: MemPalace CLI absent; keyword fallback on knowledge-base.md (testkit, modules-2, actions/cache, GRADLE_RO_DEP_CACHE, functional-test) found no entry - no known-pattern candidate. Prior session testkit-ci-speedup-gap (diagnosed, not in KB) is the base.
- bug_class: Bohrbug-like performance gap measured on a noisy population (per-runner speed varies 1.7x) - route: reproduction (CI-faithful container) + differential comparison; SBFL not applicable (no failing test)
- hypothesis: CONFIRMED H2 + H3 (AND-gate), H1 refuted - see reasoning_checkpoint
- test: complete - D1 cold, D2 warm (Maven Central blocked), D3 second-generation warm; CI artifacts of six runs and logs of fifteen
- expecting: n/a
- next_action: return ROOT CAUSE FOUND to the orchestrator (diagnose-only); fix directions for the author to choose
- reasoning_checkpoint:
    hypothesis: "The restored TestKit dependency cache works on CI but removes only about 10 s of download time per fork there (runners reach Maven Central at data-centre speed), against 60-80 s per fork on the author's connection; that net 10-15 s on the critical fork is buried under a 1.7x runner speed spread (six Azure regions and AWS), under the round-robin critical fork that still bounds the window, and under a 28-111 s outer-home overhead in the step times the trigger compares."
    confirming_evidence:
      - "D2: a modules-2 archived and restored exactly like actions/cache (lock file and gc.properties included) lets all 311 tests pass with Maven Central and the plugin portal unreachable; window 434 -> 264 s on 4 CPUs locally."
      - "Per test: the 11 tests that carry 310 s of download cost locally carry 43 s on CI (normalised cold minus warm), all top seven with the same sign - the cache is used on CI, the saving is small."
      - "Normalised summed class time on CI: cold 927 s, warm 925 s; per-run speed factor 0.718-1.238; windows 303-440 s cold and 313-460 s warm."
      - "Step times mix 28-37 s (outer hit) and 73-111 s (outer miss) pre-test overhead; run 280 had the shortest pre-test and the longest window."
    falsification_test: "If H1 held, D2 would fail on resolution with Maven Central blocked (it passed) and the download-heavy tests would show no consistent cold-warm difference on CI (they show 5-11 s with one sign). If downloads were expensive on CI, the CI cold-warm difference on those tests would approach the local 310 s (it is 43 s)."
    fix_rationale: "Diagnose-only. A dependency cache cannot buy what the runner does not spend; the remaining CI window is uncached CPU work on the critical fork (fixture daemon start-up, Gradle API jar, Kotlin DSL script compiles, classpath transforms, included-mode compiles) and the round-robin imbalance, so the levers are the fork balance (prior root cause 2) and, if wanted, caching more of the TestKit home than modules-2, measured over enough runs to beat runner variance."
    blind_spots: "The container runs arm64 M1 cores, not the runner's x86 vCPUs; the local network cost is the author's, not a typical one; CI has only three cold and three warm samples; the per-test attribution assumes the median-ratio speed factor removes runner speed; run 282's timeout cause is unknown."
    candidate_causes:
      - "environment: download speed of the runner (Azure/AWS to Maven Central) vs the author's connection - CONFIRMED as the reason the gain is small"
      - "environment: runner heterogeneity (speed factor 0.72-1.24) - CONFIRMED as what sets the window spread"
      - "code/config: restored cache not used (wrong path, unflushed index, lock file, gc.properties) - REFUTED (D2, per-test CI evidence, save path)"
      - "measurement: step time includes the setup-gradle-dependent outer overhead and the #61 mismatch-test change - CONFIRMED as distorting the trigger's comparison"
    and_gate: "yes - the gain is invisible because the saving is small on CI AND the window varies far more than that saving between runners; a large saving (as locally) would show despite the variance, and with identical runners a 10-15 s saving would still be measurable over a few runs."

## Evidence

- timestamp: 2026-12-02T07:53:00Z
  checked: Knowledge base and prior session
  found: No KB entry on TestKit, modules-2, actions/cache or GRADLE_RO_DEP_CACHE. Prior session testkit-ci-speedup-gap predicted "a CI run with a warm, repository-matched TestKit dependency cache should land near the warm emulation (about 230-290 s)"; that warm emulation was a --rerun in the same container, so its TestKit home kept everything (transforms, Kotlin DSL script cache, generated Gradle API jar, jars cache), not only caches/modules-2.
  implication: The 230-290 s prediction assumed more than the CI cache restores; only the local R2 run of 261202-dsd (modules-2 only, 238 s on 10 M1 cores) matches what CI restores.

- timestamp: 2026-12-02T07:55:00Z
  checked: Step timings (gh api jobs) and job logs of every four-fork functional-test job since PR #53 (14 jobs), parsed with scratchpad/wcache/scripts/logwin.py - region, setup-gradle (outer) cache state, testkit-deps state, pre-test overhead (step start to functionalTestClasses) and test window (functionalTestClasses to BUILD SUCCESSFUL)
  found: |
    Before #61 (old code, default TestKit home, always cold): run 258 Azure westus2 outer-miss window 413 s; 259 AWS us-west-2 miss 437; 261 Azure centralus hit 438; 263 westus3 hit 417; 265 centralus hit 412; 267 eastus2 hit 466; 274 centralus hit 461; 277 westus3 hit 640 (outlier). Median 437.5 s.
    After #61, TestKit cache miss: 271 (PR #61) centralus outer-miss window 303 s; 275 (PR #61) eastus3 miss 440; 278 (main) centralus miss 368. Median 368 s.
    After #61, TestKit cache restored: 279 (PR #58 branch) AWS us-west-2 prefix hit, outer miss 313 s; 280 (PR #60) Azure eastus exact hit, outer hit 460; 281 (main) centralus prefix hit, outer miss 329. Median 329 s.
    Pre-test overhead: 28-37 s with an outer (setup-gradle) cache hit, 73-111 s with a miss (Gradle distribution download, outer dependency downloads through the mirror, build-logic compiled without the build cache).
  implication: The runners are heterogeneous (six Azure regions plus AWS us-west-2), and the windows spread 303-460 s inside each cache state. The step times the trigger compares (7m41s, 8m17s, 7m08s vs 8m09s) mix the window with a 28-111 s outer-home overhead that depends on the setup-gradle key, not on the TestKit cache: run 280 (exact TestKit hit) had the fastest pre-test (37 s) and the slowest window (460 s). Since #61 both cold and warm windows are about 70-100 s below the pre-#61 median - that drop belongs to the default-mode mismatch test (no JDK 21 daemon, no JDK 21 recompile under the lock), not to the cache.

- timestamp: 2026-12-02T07:57:00Z
  checked: functional-test-results artifacts of runs 271, 275, 278 (cold) and 279, 280, 281 (warm), downloaded to scratchpad/wcache/artifacts/r<run>; per-class windows, sums and fork chains (scripts/xmlrun.py)
  found: |
    r271 cold: window 299.8 s, sum 680.8 s; r275 cold: 436.2 / 1007.6; r278 cold: 364.7 / 903.1; r279 warm: 310.0 / 688.6 (311 tests); r280 warm: 455.8 / 1102.7; r281 warm: 326.0 / 762.9 (311 tests). 308 or 311 tests, 0 failures, 28 files each.
    Every run has the same fork chains: the fork holding CiMavenMirror + ContainerImageInputs + Diagrams + Formatting + LineWidth + TestSuites + 5 small classes ends last (300-456 s), at 1.3-1.8x the LPT bound (170-276 s); the CiMavenMirror class alone is 118-176 s.
  implication: The critical fork is still the round-robin CiMavenMirror fork (root cause 2 of the prior session, unaddressed), so the window follows that fork's serial chain; cold and warm runs cannot be told apart by window or sum.

- timestamp: 2026-12-02T07:58:00Z
  checked: Per-testcase times across the six runs, normalised by a per-run speed factor (median ratio of each test's time to its six-run mean over tests of at least 1 s; scripts/cmp.py)
  found: |
    Speed factors: r271 0.718, r275 1.122, r278 0.963 (cold); r279 0.721, r280 1.238, r281 0.819 (warm) - a 1.7x spread between runners. Normalised summed time: cold mean 927 s, warm mean 925 s.
    The first test of each fork (the one that pays downloads in a cold home) is NOT faster when warm: CiMavenMirror "with the init script ... original order" cold 126.5 / warm 137.6 s; DependencyLicenceCheck "a malformed expression fails closed" 58.1 / 68.0; ComposeVersions "... test-only reaper is stale" 63.8 / 69.9; CoverageTiers "a whole backend below its bound ..." 66.9 / 70.7. The largest cold-minus-warm differences of any test are 5-11 s, on tests whose raw times scatter by the same amount.
    Locally (261202-dsd R1 -> R2, same machine) the restored modules-2 cut the summed class time 762 -> 503 s (about 65 s per fork).
  implication: On CI the restored cache saves at most a few seconds per fork - an order of magnitude below the local 65 s per fork - and the per-runner speed factor explains the window spread. Either the cache is not used (H1) or fixture downloads cost little on the runner (H2); the CI data alone cannot separate the two, because no fixture output reaches the XML (empty system-out) or the job log.

- timestamp: 2026-12-02T07:59:00Z
  checked: TestKit home location on CI (logs of 278/280/281, actions/cache restore and save commands, gh cache list)
  found: COURSES_TESTKIT_DIR=/home/runner/work/_temp/gradle-test-kit on the Gradle step; restore extracts with `tar -xf ... -P -C <workspace>` and save archives `/home/runner/work/_temp/gradle-test-kit/caches/modules-2` minus *.lock and gc.properties. Run 278 saved 389,303,074 B from that path (so the fixture builds' Gradle user home is the TestKit dir); run 281 restored it by prefix and saved 389,280,054 B under a new key. setup-gradle exports GRADLE_USER_HOME=/home/runner/.gradle, which GradleFixture passes to every fixture build through withEnvironment(System.getenv()), but the save proves the dependency cache was written under the TestKit dir anyway.
  implication: H1a (wrong location) is refuted: restore path, COURSES_TESTKIT_DIR and the directory the fixtures fill are the same. H1b (restored index incomplete because the fixture daemons, which TestKit keeps alive after the build, had not flushed it when the save step ran) and H2 remain.

- timestamp: 2026-12-02T08:01:00Z
  checked: actions/cache v6.1.0 (55cc8345) save-only bundle, fetched read-only with `gh api` into scratchpad/wcache/upstream/save-only.js - resolvePaths and @actions/glob globGenerator
  found: resolvePaths creates the globber with `implicitDescendants: false`, so the pattern `.../gradle-test-kit/caches/modules-2` yields only that directory; the `!.../modules-2/*.lock` and `!.../gc.properties` patterns can only drop yielded paths and none of those files is yielded. The manifest then names the directory, and `tar --posix -cf cache.tzst ... --files-from manifest.txt` (no --no-recursion, no --exclude besides cache.tzst, as the 278 save log shows) archives it recursively.
  implication: The CI cache carries modules-2/modules-2.lock and gc.properties, contrary to the workflow comment and the ADR-0010 amendment ("Lock files and gc.properties stay out"); the local R2 run that showed the 238 s window had them removed. The CI archive is also taken about 0.4 s after BUILD SUCCESSFUL, while the TestKit fixture daemons are still alive. Whether either matters to Gradle is tested in experiment D.

- timestamp: 2026-12-02T08:06:00Z
  checked: Run 282 (PR #60, 65738ec, Azure eastus) after it ended - jobs API and the functional-test job log (job 143293437829)
  found: The functional-test job was cancelled by `timeout-minutes: 30` (07:26:47-07:57:04), and ci-success failed. Outer setup-gradle cache exact hit, testkit-deps exact hit on testkit-deps-Linux-432d12... (saved by run 281, which had itself restored the 278 entry by prefix), functionalTestClasses at 07:27:39.9, then no output until "The operation was canceled" at 07:57:00.6 - more than 29 minutes inside :build-logic:functionalTest against a normal 300-460 s. No test failure was logged; the results upload found no XML (Gradle writes the XML only when the task ends) and the reports upload found nothing. Post-job cleanup terminated bash, tee and seven java processes (pids 2764, 2867, 2974, 3028, 3189, 4311, 5927); every completed functional-test job of runs 271-281 left exactly two java orphans (the outer daemon and one more), so the TestKit fixture daemons are normally gone by the job's end.
  implication: The first run that restored a second-generation entry (saved by a warm run) hung or slowed far beyond any earlier run. It may be unrelated to the cache (for example the fixture-daemon Metaspace exhaustion the 261202-dsd summary deferred, which can leave a TestKit client waiting on a daemon that never answers) or caused by restored state (modules-2.lock, gc.properties or index files carried from run to run); the job leaves no evidence of which test hung. Experiment D adds a third leg (D3) that restores a cache saved by a warm run, mirroring 278 -> 281 -> 282.

- timestamp: 2026-12-02T08:08:00Z
  checked: Question 2 - what the functional-test job takes from mise (run 280 log of the mise-action step, mise.toml, scripts/ci/functional-test-inputs.sh and its test, the fixtures' repository reads, and the files and mise.toml lines changed by the dev-tools Renovate pull requests of the last week)
  found: |
    The job reads `min_version` from mise.toml (the mise it installs), then jdx/mise-action runs `mise install --locked aqua:mvdan/sh aqua:tamasfe/taplo` with MISE_DISABLE_TOOLS=java,node; `mise ls` shows every other tool "(missing)". mise.toml has `min_version`, `[settings]` (idiomatic_version_file_enable_tools = node, java; locked = true) and `[tools]`, no `[env]`. No fixture reads the repository's mise.toml or mise.lock (copyFromRepo covers .editorconfig, .nvmrc, .prettierrc.yaml, .taplo.toml, config/**, governance/dependency-licences.json, platform/build.gradle.kts, renovate.json5, Qodana profiles; the fixtures that mention mise.toml write their own), and neither file is a `functionalTest` task input.
    The script lists mise.toml, mise.lock and the whole `.mise` directory as inputs (group 3, "every mise configuration, lock and rc location"), and scripts/ci/test-functional-test-inputs.sh pins `.mise/locks/npm-renovate/probe/package.json` as a path that must run the suite. `.mise/locks/**` holds only aube/uv lock files of npm and pipx tools, which this job never installs; only `.mise/config.toml`, `.mise/conf.d` and similar names are mise configuration.
    PR #60 changes mise.toml (one line: npm:renovate 44.261.3 -> 44.262.1), mise.lock (the npm:renovate entry) and .mise/locks/npm-renovate/**. Every dev-tools Renovate PR of the last week (#25, #26, #30, #33, #40, #44, #50, #57, #60) changed only tools the job does not install (npm:renovate, npm MCP servers, uv, gh, zizmor, lefthook); none touched shfmt, taplo, `min_version` or `[settings]`. Only the jdx/mise bumps (#31, #43) changed `min_version`, which the job does use.
  implication: A bump of an unrelated mise tool cannot change what the functional-test job installs or what any fixture reads, so it does not need the suite; it runs it only because the skip rule is path-granular and over-approximates group 3 on purpose (fail safe, every push to main runs the suite anyway). Narrowing it is a policy choice: drop `.mise/locks` from the inputs (no mise configuration lives there), and treat mise.toml / mise.lock changes as inputs only when they touch `min_version`, `[settings]`, `[env]` or the aqua:mvdan/sh and aqua:tamasfe/taplo entries - which needs a TOML-aware comparison instead of a pathspec. Malformed mise files would still fail the lint and doctor jobs, which install the full toolset.

- timestamp: 2026-12-02T08:10:00Z
  checked: Upstream reports on actions/cache exclusions (web search)
  found: actions/toolkit issue #713 ("!" exclusion under a cached directory excludes nothing, attributed to `implicitDescendants: false`) and actions/cache issue #494, whose README fix lists the directory's children (`dir/*`) before the negation instead of the directory itself.
  implication: The ineffective exclusion in the functional-test job is a known actions/cache limitation, not a misreading of the bundle; the working form is `.../modules-2/*` plus the negations, or deleting the two files in a step before the save.

- timestamp: 2026-12-02T08:18:00Z
  checked: Experiment D1 - image wcdiag-d:1 (eclipse-temurin:25-jdk arm64, node 26.13.1, taplo 0.10.0, shfmt 3.14.1, libatomic1, zstd; tree of 8ed32ed at the CI workspace path; outer GRADLE_USER_HOME with the mirror init script in init.d and only the outer build's own artifacts), container --cpuset-cpus=0-3 --memory=14g, COURSES_TESTKIT_DIR=/home/runner/work/_temp/gradle-test-kit (fresh), `./gradlew :build-logic:functionalTest --console=plain`, then the actions/cache save emulated byte for byte (manifest `../../_temp/gradle-test-kit/caches/modules-2`, `tar --posix -cf ... -P -C <workspace> --files-from manifest --use-compress-program zstdmt`); scripts in scratchpad/wcache/docker-ctx/d-run2.sh, results in scratchpad/wcache/out-d1/out
  found: BUILD SUCCESSFUL in 7m 33s (454 s); 28 files, 311 tests, 0 failures; window 434.1 s, sum 921.2 s; the same fork chains as every CI run (CiMavenMirror fork 434 s; LPT bound 231 s); cgroup CPU 890 s over the run, about 2.0 of 4 CPUs busy. TestKit home after the run: caches/modules-2 433 MB, caches/9.9.3 466 MB (generated Gradle API jars, Kotlin DSL script cache, transforms - not cached on CI), journal-1, jars-9. The archive (387,675,525 B, CI's was 389,303,074 B) holds modules-2/modules-2.lock and modules-2/gc.properties. At the save, only the outer Gradle daemon and a Kotlin compile daemon started from the TestKit home (age 64 s) were alive - no fixture Gradle daemon; 5 s later only the outer daemon.
  implication: The emulation reproduces the CI save (size within 0.5 percent, lock file and gc.properties included). H1b is refuted - TestKit stops its fixture daemons when the test JVMs exit, before BUILD SUCCESSFUL, so the archived index is not taken from live daemons.

- timestamp: 2026-12-02T08:22:00Z
  checked: Experiment D2, first attempt (restore D1's archive, outer build --offline, all Maven hosts blocked)
  found: The outer build failed in 10 s: the image had resolved only the outer compile classpath, not functionalTestRuntimeClasspath (junit-platform-launcher, kotest), so --offline could not resolve it. A probe container showed that `--add-host <host>:127.0.0.1` plus `<host>:::1` makes curl fail on repo.maven.apache.org ("Could not connect", 1 ms) and makes java.net.InetAddress return only loopback addresses, while the Google mirror stays reachable (HTTP 200).
  implication: Setup error, no data. D2 is rerun with only repo.maven.apache.org, repo1.maven.org and the plugin portal blocked and no --offline: the outer build resolves through the mirror first (init.d), and every fixture build that needs anything from mavenCentral() beyond the restored cache fails with a connection error.

- timestamp: 2026-12-02T08:25:00Z
  checked: Experiment D2 - fresh container from wcdiag-d:1 (4 CPUs, 14 GB), D1's archive restored the way actions/cache restores (`tar -xf ... -P -C <workspace> --use-compress-program unzstd`, 1.4 s, lock file and gc.properties included), repo.maven.apache.org, repo1.maven.org, plugins.gradle.org and plugins-artifacts.gradle.org mapped to 127.0.0.1 and ::1 (Google mirror reachable for the outer build), `./gradlew :build-logic:functionalTest --console=plain`; results in scratchpad/wcache/out-d2/out. Host load average 5-7 from other agents during the run.
  found: BUILD SUCCESSFUL in 4m 45s (286 s, D1 454 s); 28 files, 311 tests, 0 failures; window 264.4 s (D1 434.1 s), sum 673.2 s (D1 921.2 s); same fork chains, CiMavenMirror fork last at 264 s (LPT bound 169 s). The archive D2 saved afterwards is 387,664,295 B.
  implication: H1 is refuted. A modules-2 archived and restored exactly as the CI job does - lock file and gc.properties included - is complete and used: every fixture build of all 311 tests resolved without reaching Maven Central or the plugin portal. On this machine and network the restored cache cuts the 4-CPU window by 170 s (39 percent) and the summed class time by 248 s, which matches 261202-dsd R1 -> R2 (-119 s window, -260 s summed, 10 cores).

- timestamp: 2026-12-02T08:27:00Z
  checked: Where the download cost sits, per test - local cold minus warm (D1 - D2) against the same tests on CI, normalised by the per-run speed factor (scripts/dlcost.py over r271/r275/r278 cold and r279/r280/r281 warm)
  found: |
    Locally 11 tests carry 310 s of download cost (at least 5 s each): CiMavenMirror "without the init script ..." 82 s, Conventions "editing the java-version file ..." 65.5 s, Diagrams "check depends on checkDiagrams" 39.9 s, DependencyLicenceCheck SBOM test 27.3 s, ContainerImageInputs "a second identical run ..." 22.9 s, CiMavenMirror "... first plugin and dependency repository ..." 20.0 s, QualityGates spotless test 18.9 s, TestSuites "check depends on ..." 16.4 s, and three of 5-7 s. The first test of each fork is not cheaper warm, locally or on CI (local 74 -> 85 s, 36.5 -> 46.4 s, 37.3 -> 43.5 s, 42.6 -> 41.3 s): with dependencies at hand the four fixture daemons reach the CPU-heavy start-up work (Gradle API jar, Kotlin DSL scripts, classpath transforms) at the same moment.
    On CI the same 11 tests are faster in the warm runs, with the same sign on the top seven (11.3, 5.7, 6.9, 5.0, 5.7, 8.8, 2.0 s), but they sum to 43 s normalised against 310 s locally - about one seventh. The share on the critical CiMavenMirror fork (CiMavenMirror, Diagrams, ContainerImageInputs, TestSuites tests) is about 26 s before the warm start-up penalty of its first test (+11 s normalised).
  implication: H2 is confirmed and H1 is refuted on CI as well: the restored cache is used there (the download-heavy tests get consistently faster), but the downloads it removes cost the runner only about 10 s per fork, because the runners fetch Maven Central from Azure/AWS at data-centre speed, while locally they cost about 60-80 s per fork over the author's connection. A net gain of roughly 15 s on the critical fork cannot be seen in windows that spread 303-460 s with runner speed.

- timestamp: 2026-12-02T08:30:00Z
  checked: Experiment D3 - the archive saved by the warm run D2 (second generation, as run 282 restored the entry that warm run 281 saved after restoring 278's) restored into a fresh container, same blocking and limits as D2; results in scratchpad/wcache/out-d3/out
  found: BUILD SUCCESSFUL in 4m 25s (266 s); 28 files, 311 tests, 0 failures; window 247.6 s, sum 575.0 s; the watchdog never fired. Archive sizes over the generations 387,675,525 -> 387,664,295 -> 387,664,324 B.
  implication: A second-generation entry is complete and usable, so run 282's timeout is not explained by the cache chain itself (one sample, so an intermittent hang is not ruled out). Its cause stays unknown: the job captures nothing from a run that never ends (no XML, no reports, no thread dumps).

- timestamp: 2026-12-02T08:31:00Z
  checked: Clean-up
  found: Containers wcdiag-d1/d2/d3 removed, the probe container ran with --rm, image wcdiag-d:1 removed with `docker rmi` (no prune; the pre-existing eclipse-temurin:25-jdk image stays); the three 388 MB archives and the exported source tree deleted from the scratchpad; the two host Gradle daemons seen afterwards belong to other sessions and were left alone; no background command left running.
  implication: No side effects outside the scratchpad besides Docker's build cache layers of the deleted image.

## Eliminated

- hypothesis: H1a - the fixture builds do not use the restored cache because their Gradle user home differs from the restore path (for example because setup-gradle's GRADLE_USER_HOME reaches them through withEnvironment(System.getenv())).
  evidence: Run 278 saved 389 MB from /home/runner/work/_temp/gradle-test-kit/caches/modules-2, the COURSES_TESTKIT_DIR the fixtures used; D2 restored to the same path and needed no Maven Central access.
  timestamp: 2026-12-02T07:59:00Z

- hypothesis: H1b - the archived index is incomplete because the save step runs while TestKit fixture daemons still hold unflushed cache state.
  evidence: D1 listed the java processes 0.1 s after BUILD SUCCESSFUL - no fixture Gradle daemon was alive (only the outer daemon and a Kotlin compile daemon); CI jobs leave only two java orphans at their end. D2 resolved everything from such an archive.
  timestamp: 2026-12-02T08:18:00Z

- hypothesis: H1c - the restored modules-2.lock or gc.properties (which the ineffective actions/cache exclusions let through) make Gradle distrust or rebuild the restored cache.
  evidence: D2 and D3 restored archives that contain both files and passed all 311 tests with Maven Central unreachable, 170-187 s faster than cold.
  timestamp: 2026-12-02T08:30:00Z

## Specialist Review

- specialist_hint: general (maps to the engineering:debug skill)
- result: not run - the debug session manager has no Skill tool in this runtime, so the review could not be invoked. The root cause and fix directions are unreviewed by a specialist; the fix choice (plan or manual) is left to the author, since the goal is find_root_cause_only.

## Resolution

root_cause: |
  Question 1 - the restored cache works, but on the runner it has almost nothing to save, and what it saves is far smaller than the run-to-run spread (AND-gate of two confirmed causes, plus a measurement artefact).
  (1) environment: downloads are cheap on the runner. The fixtures do use the restored caches/modules-2 on CI (the 11 download-heavy tests are consistently faster in warm runs), and an archive taken and restored exactly as actions/cache does serves every fixture build with Maven Central unreachable (D2, D3). But GitHub's runners fetch Maven Central at data-centre speed: those 11 tests carry 43 s of download time summed over the four forks on CI (normalised cold minus warm) against 310 s on the author's connection - about 10 s per fork instead of 60-80 s. The local R1 -> R2 gain (and D1 -> D2, 434 -> 264 s on 4 CPUs) is the author's network latency, which a runner never pays. On the critical CiMavenMirror fork the net saving is about 15 s (26 s of downloads minus the warm start-up penalty of its first test: with dependencies at hand the four fixture daemons hit their CPU-heavy start-up - Gradle API jar, Kotlin DSL scripts, classpath transforms, none of which modules-2 holds - at the same moment).
  (2) environment: runner heterogeneity and the critical fork set the window. The runs came from six Azure regions and AWS us-west-2; a per-run speed factor (median per-test ratio) spans 0.72-1.24, so the window spreads 303-440 s cold and 313-460 s warm and the normalised summed class time is the same cold and warm (927 vs 925 s). Every run, CI and container, still ends on the round-robin fork with CiMavenMirror + TestSuites + 9 more classes at 1.3-1.8x the balanced bound (prior session's root cause 2, unaddressed).
  (3) measurement: the trigger compares step times, which add a 28-37 s (setup-gradle hit) or 73-111 s (miss) outer pre-test overhead that depends on the setup-gradle key, not on the TestKit cache - run 280 had the shortest pre-test and the longest window - and it compares against 8m09s of the pre-#61 suite. What did change with #61 is the median window (437 s over eight pre-#61 four-fork runs, about 330-370 s after), in cold and warm runs alike, from moving the daemon JVM mismatch test to the default mode.
  Side findings: (a) the `!.../*.lock` and `!.../gc.properties` exclusions of the testkit-deps cache are ineffective - actions/cache resolves paths with implicitDescendants: false and tars the listed directory recursively (actions/toolkit#713, actions/cache#494) - harmless to Gradle (D2, D3) but contrary to the workflow comment and the ADR-0010 amendment; (b) run 282 (PR #60, exact hit on a second-generation entry, Azure eastus) was cancelled by timeout-minutes: 30 after more than 29 minutes in :build-logic:functionalTest with no failure logged and nothing uploaded (Gradle writes the XML only when the task ends); D3 shows a second-generation entry is not broken by itself, so the hang's cause is unknown and the job cannot capture it today.
  Question 2 - a bump of an unrelated mise tool does not need the suite. The job uses only `min_version`, `[settings]` and the aqua:mvdan/sh and aqua:tamasfe/taplo entries of mise.toml and mise.lock (`mise install --locked` of those two, every other tool "(missing)"), no fixture reads either file, and `.mise/locks/**` holds only npm/pipx lock files the job never installs. The suite runs on such PRs because scripts/ci/functional-test-inputs.sh lists mise.toml, mise.lock and the whole `.mise` directory as path inputs (a deliberate, fail-safe over-approximation; its test pins `.mise/locks/npm-renovate/probe/package.json` as an input). All nine dev-tools Renovate PRs of the last week changed only tools the job does not install.
fix:
verification:
files_changed: []
