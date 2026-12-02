---
status: diagnosed
trigger: "expected: the four-fork build-logic TestKit suite (PR #53, ADR-0010 amendment of 2026-12-02) runs in CI about as much faster as it does locally, where it went from 13m25s (one fork, cold TestKit home) to 3m41s (four forks, cold); actual: on the 4-vCPU GitHub-hosted runner the \"Functional tests\" step of the functional-test job took 8m09s (PR #53 run, 2026-12-02 01:07:37-01:15:46 UTC) against 10m46s for the serial suite (main run 46665561582, 2026-12-01 15:01:03-15:11:49), only about 25 percent less; errors: none, the suite passes; timeline: first CI run of the four-fork suite on 2026-12-02; repro: any CI run of the functional-test job that does not skip the suite (push to main, or a PR touching its inputs), e.g. the PR #53 run on branch gsd/phase-4-parallel-testkit and the next push run of main 6def2ea"
created: 2026-12-02T02:00:00Z
updated: 2026-12-02T03:55:00Z
---

## Current Focus

bug_class: Bohrbug (deterministic performance gap; reproducible on every four-fork CI run, two samples 413 s and 437 s; reproduced in a 4-CPU Linux container at 474 s)
hypothesis: CONFIRMED (multi-cause, see reasoning_checkpoint and Resolution.root_cause)
test: complete - experiments B (Mac, CI-like cache) and C (Linux containers, 4/10 CPUs, cold/warm, 4/2 forks) done
expecting: n/a
next_action: return ROOT CAUSE FOUND to the orchestrator (diagnose-only); fix direction for the author to choose
reasoning_checkpoint:
  hypothesis: "The CI window gains only about 1.5x (step about 25 percent) while the local measurement gained 3.6x because the local after-run had every fixture dependency available through GRADLE_RO_DEP_CACHE (the developer's ~/.gradle, same repository as the fixtures) while on CI that cache can never serve the fixtures (it holds only the outer build's artifacts, and all of them are keyed to the CI mirror repository the fixtures do not use), so every CI run downloads about 420 MB of fixture dependencies into a fresh TestKit home; and because Gradle's up-front round-robin over sorted class files always stacks CiMavenMirror (the included-mode compile chain with the JDK 21/25 recompile under the cross-fork lock) with TestSuites and nine more classes on one fork, which bounds the window at about twice the balanced bound in every environment. The step comparison adds about 45 s of cold outer home to both four-fork runs and uses one serial sample out of a 539-772 s distribution."
  confirming_evidence:
    - "Probe: GRADLE_RO_DEP_CACHE populated through MavenCentralMirror gives a mavenCentral() build 'No cached version ... available for offline mode'; same repository resolves offline (evidence 02:05)."
    - "Experiment B (Mac, 10 cores, CI-like outer home): window 394 s vs 219 s with the full ~/.gradle; TestKit home downloaded 418 MB / 106 groups vs 163 MB / 62 groups in the outer home (02:20)."
    - "4-CPU container, same cache state except dependency availability: cold 474 s vs warm 258 s; sum of class times 1166 s vs 514 s (03:20, 03:26)."
    - "Fork chains in B, c4 cold, c4 warm, c10 cold, c10 warm all put CiMavenMirror + TestSuites + 9 classes on one fork, which ends last; dispatch model of 61 sorted non-anonymous class files reproduces the groups exactly (02:22, 02:30, 03:05)."
    - "CI logs: both four-fork runs had a setup-gradle cache MISS (pre-test 76 s and 84 s vs median 34 s); serial windows over 51 runs median 637 s, range 539-772 s (01:45)."
  falsification_test: "A four-fork run whose TestKit fixtures find every dependency locally would show no window drop on 4 CPUs (observed: 474 -> 258 s), and the last fork would not be the CiMavenMirror one (observed: it is in all six four-fork runs measured); a CI run with a warm, repository-matched TestKit dependency cache should land near the warm emulation (about 230-290 s) - if it stays near 425 s the cache part is wrong."
  fix_rationale: "Diagnose-only. The fix directions act on the two causes that separate local from CI: make fixture dependencies available on CI under the repository the fixtures use (cache or pre-seed the TestKit home), and take the included-mode compile chain off the shared fork (own Test task or lane, private build-logic copy for the JDK 21 test) so round-robin cannot stack it on the heaviest classes."
  blind_spots: "No per-class data from CI itself (reports upload only on failure); the runner's CPU model is inferred from third-party data; container vCPUs are M1 cores without SMT; emulation downloads came over a home network, not Azure; the container's outer home was populated without the mirror, so its included-mode fixtures got more cache hits than CI's would; the fork-count option is sized only on M1 cores."
  candidate_causes:
    - "data/config: GRADLE_RO_DEP_CACHE content (outer build only) and repository keying (CI mirror vs mavenCentral()) - CONFIRMED"
    - "code/config: round-robin dispatch over sorted class files + included-mode lock chain with JDK 21/25 recompiles on the critical fork - CONFIRMED"
    - "environment: 4 SMT vCPUs vs 10 M1 cores - minor (4-11 percent in emulation), ELIMINATED as main cause"
    - "config/measurement: exact-key setup-gradle cache miss (cold outer home, +42-52 s on the step) and a single noisy serial sample - CONFIRMED as contributor to the 25 percent step figure"
  and_gate: "yes - the local 3.6x needs both a complete, repository-matched dependency cache and the fork split; CI has only the fork split, and the critical fork caps that split in both places. Removing only one cause leaves the other: warm dependencies on 4 CPUs still end at 258 s against a 129 s balanced bound; a balanced split with cold dependencies still pays about 216 s of downloads."
mode: find_root_cause_only
kb_check: MemPalace CLI absent (mempalace not found); keyword fallback on knowledge-base.md found no entry on TestKit, forks or CI wall time — no known-pattern candidate

## Symptoms

expected: The four-fork build-logic TestKit suite (PR #53, ADR-0010 amendment of 2026-12-02) runs in CI about as much faster as it does locally, where it went from 13m25s (one fork, cold TestKit home) to 3m41s (four forks, cold).
actual: On the 4-vCPU GitHub-hosted runner the "Functional tests" step of the functional-test job took 8m09s (PR #53 run, 2026-12-02 01:07:37-01:15:46 UTC) against 10m46s for the serial suite (main run 46665561582, 2026-12-01 15:01:03-15:11:49), only about 25 percent less.
errors: None; the suite passes.
reproduction: Any CI run of the functional-test job that does not skip the suite (a push to main, or a pull request touching its inputs), for example the PR #53 run on branch gsd/phase-4-parallel-testkit and the next push run of main 6def2ea.
started: First CI run of the four-fork suite on 2026-12-02.

## Eliminated

- hypothesis: H-CPU - four forks oversubscribe the 4 vCPUs, and that is the main reason the CI gain is small.
  evidence: Same container image and cache state, 4 vs 10 CPUs - cold 474 s vs 420 s (-11 percent), warm 258 s vs 247 s (-4 percent); the 4-CPU cgroup was busy on average 2.11 (cold) and 2.98 (warm) of 4 CPUs. The CI window (413 s, 437 s) is below the 4-CPU cold emulation (474 s). CPU can add a modest share on the SMT runner but is not what separates 3.6x from 1.5x.
  timestamp: 2026-12-02T03:38:00Z

- hypothesis: A Maven Central HTTP 429 made scripts/ci/retry-on-rate-limit.sh run the Gradle step twice in the four-fork runs.
  evidence: Both four-fork job logs (143131365136, 143135405078) hold exactly one "Welcome to Gradle" and one "BUILD SUCCESSFUL" whose duration matches the step (8m 8s); no rate-limit or retry message.
  timestamp: 2026-12-02T02:50:00Z

- hypothesis: The serial baseline was flattered by a warm outer Gradle home, so the comparison is unfair to the four-fork run.
  evidence: For the old serial fixtures the outer home does not matter - serial windows with a cache hit (n=40, median 641 s) and with a miss (n=11, median 611 s) do not differ; only the pre-test overhead does (34 s vs 98 s), and that is outside the test window.
  timestamp: 2026-12-02T02:50:00Z

## Evidence

- timestamp: 2026-12-02T01:30:00Z
  checked: Knowledge base (MemPalace CLI absent, keyword fallback on .planning/debug/knowledge-base.md)
  found: No entry mentions TestKit, forks, CI wall time or GRADLE_RO_DEP_CACHE.
  implication: No known-pattern candidate; open-ended investigation.

- timestamp: 2026-12-02T01:32:00Z
  checked: Task timeline of the "Functional tests" step in the job logs of PR #53 run 46784644850 (job 143131365136) and serial main run 46665561582 (job 142736662049), --console=plain timestamps
  found: Serial run - Gradle home restored (exact key match), build-logic tasks FROM-CACHE, compileFunctionalTestKotlin done 15:01:35, BUILD SUCCESSFUL 15:11:49 -> pre-test overhead 32 s, test window 614 s. PR #53 run - Gradle distribution downloaded, no FROM-CACHE task (14 of 14 executed), compileFunctionalTestKotlin done 01:08:53, BUILD SUCCESSFUL 01:15:46 -> pre-test overhead 76 s, test window 413 s.
  implication: The test window itself fell 614 -> 413 s (-33 %, 1.49x); about 44 s of the 8m09s step is extra cold-start overhead of the outer build, not the suite.

- timestamp: 2026-12-02T01:33:00Z
  checked: gradle/actions/setup-gradle cache summary in both job logs
  found: Serial run - "Requested Key: setup-java-Linux-x64-gradle-6304f5...; Restored Key: same (exact match)". PR #53 run - "Requested Key: setup-java-Linux-x64-gradle-f6c542...; Restored Key: (empty)", "Entry not saved: cache is read-only". The key is the setup-java style hash of **/*.gradle*, gradle/*.versions.toml etc., exact match only; PR #53 changed build-logic/build.gradle.kts.
  implication: PR #53 ran with a completely cold outer Gradle user home, so GRADLE_RO_DEP_CACHE pointed at a home holding only what this one job's outer build had just downloaded.

- timestamp: 2026-12-02T01:35:00Z
  checked: 261201-x4k-RESEARCH.md measurement table (git show 6def2ea:...), local 10-core Mac
  found: H2 (new fixture code) cold TestKit home WITHOUT GRADLE_RO_DEP_CACHE - 1 fork 818 s, 4 forks 505 s (1.62x). H2 WITH GRADLE_RO_DEP_CACHE - 4 forks 254 s, 2 forks 303 s; cold serial with the cache was never measured. Research note - "818 s to 254 s is mostly the cache, not the forks"; "sum of class times 1148 s without the read-only cache, 540 s with it". The ADR headline 13m25s -> 3m41s compares old-code serial without the read-only cache against new-code four forks with a fully populated read-only cache (the developer's ~/.gradle).
  implication: The local 3.6x is a product of two effects (read-only cache about 2x, forks about 1.6-2x). Only the fork effect is portable to a runner whose outer Gradle home lacks the fixtures' artifacts; the like-for-like local fork-only gain (1.62x) matches the CI test-window gain (1.49x).

- timestamp: 2026-12-02T01:36:00Z
  checked: Functional tests step durations of all 72 non-skipped functional-test jobs since 2026-12-01T10:05Z (gh run view --json jobs)
  found: Serial-suite step times range 231-879 s; main pushes (warm Gradle home) 593-793 s (median about 652 s); the four-fork runs are 489 s (PR #53, cold home) and main push 46785837019 (6def2ea) completed 01:25:20.
  implication: The serial baseline is a noisy distribution, not a single 646 s value; a single-sample comparison has a wide error band.

- timestamp: 2026-12-02T01:45:00Z
  checked: All 53 completed functional-test job logs (18 more were cancelled by concurrency and excluded); per job the setup-gradle restore result, the Gradle-distribution download, pre-test overhead (step start -> functionalTestClasses) and test window (functionalTestClasses -> BUILD SUCCESSFUL)
  found: Serial suite (13 actionable tasks) n=51 - window median 637 s (min 539, max 772, mean 653); cache hit n=40 median 641 s, cache MISS n=11 median 611 s (outer-home state does not matter to the old fixtures, which had no read-only cache); pre-test overhead median 34 s on a hit, 98 s on a miss. Four-fork suite (14 tasks) n=2 - PR #53 window 413 s, main push 6def2ea (run 46785837019, job 143135405078) window 437 s, both with a cache MISS and the Gradle distribution downloaded, pre-test 76 s and 84 s.
  implication: Like for like, the four forks cut the CI test window by about 1.50x (637 -> 425 s median); the step-level "25 percent" additionally carries about 45 s of cold-outer-home overhead that both four-fork runs happened to pay and most serial runs did not. Both four-fork samples so far ran with a cold outer Gradle home.

- timestamp: 2026-12-02T01:47:00Z
  checked: Cache save in main run 46785837019 (functional-test job and build job)
  found: Both jobs requested key setup-java-Linux-x64-gradle-f6c542..., restored nothing, and failed to save with "Unable to reserve cache with key ..., another job may be creating this cache". The key is identical for every Gradle job of a run; the first job to finish (integration-test, done 01:20:06) wins the save.
  implication: On a warm run the functional-test job restores the Gradle home of whichever job won the save race, so GRADLE_RO_DEP_CACHE never holds a deterministic set, and never the TestKit fixtures' own artifacts unless that job happened to resolve them. A PR that changes any *.gradle* file or the catalog always gets a cold home (exact-match key, PRs read-only).

- timestamp: 2026-12-02T01:48:00Z
  checked: Local serial XML results left in the main checkout (build-logic/build/test-results/functionalTest, 307 tests, old code, written 2026-12-02 00:55 +07)
  found: Window 716 s, sum of class times 716 s (serial). Heaviest classes - TestSuites 77 s, Formatting 76 s, QodanaProfile 41 s, UpstreamRecord 41 s, QualityGates 39 s, DependencyLicence 38 s; the remaining 22 classes 7-36 s. Local Mac = Apple M1 Pro (8 performance + 2 efficiency cores), 32 GB.
  implication: The CI serial window (median 637 s) is not slower than the local warm serial window (716 s), so per-fixture latency on the runner is not the problem in serial mode; the CI gap must come from what changes when four fixtures run at once (CPU sharing, download contention, fork imbalance).

- timestamp: 2026-12-02T01:55:00Z
  checked: .github/actions/maven-central-mirror, scripts/ci/maven-central-mirror.init.gradle.kts, courses.settings, CiMavenMirrorFunctionalTest, ADR-0016 (all at 6def2ea)
  found: CI installs the mirror init script only into the outer GRADLE_USER_HOME/init.d, so the outer build resolves through "MavenCentralMirror" (maven-central.storage-download.googleapis.com) first. Fixture builds run in TestKit's own Gradle user home without init.d and resolve from the declared mavenCentral() only (ADR-0016 lists this as a residual; CiMavenMirrorFunctionalTest proves "without the init script both builds keep exactly the declared repositories"). Locally neither build has the mirror.
  implication: On CI the outer cache that GRADLE_RO_DEP_CACHE exposes was written under a different repository than the one the fixtures ask. If Gradle's module-metadata cache is keyed per repository (to be probed), even artifacts the outer build holds are misses for the fixtures on CI, while locally they are hits.

- timestamp: 2026-12-02T01:56:00Z
  checked: Runner hardware (job logs print no CPU model; GitHub docs; third-party Geekbench and runs-on.com records)
  found: GitHub documents 4 vCPU / 16 GB for public-repo ubuntu-latest (the logs show image ubuntu-26.04, Azure westus2). Third-party Geekbench runs of GitHub Ubuntu runners report AMD EPYC 7763 with 2 cores / 4 threads, and runs-on.com marks the 4-vCPU runner as SMT. Confidence MEDIUM (not printed by these jobs).
  implication: The runner likely has 2 physical cores with 2 hardware threads each, against 8 performance + 2 efficiency cores on the author's M1 Pro.

- timestamp: 2026-12-02T02:05:00Z
  checked: Probe of GRADLE_RO_DEP_CACHE keying (scratchpad exp-repo, Gradle 9.9.3, gson 2.11.0) - home h1 populated through a maven repo named MavenCentralMirror at maven-central.storage-download.googleapis.com (CI's mirror), then fresh homes reading h1 read-only
  found: (1) mavenCentral() + --offline -> "No cached version of com.google.code.gson:gson:2.11.0 available for offline mode" (read-only cache miss). (2) Control, same mirror repository + --offline -> resolves (hit). (3) mavenCentral() online -> resolves, --info shows "Found locally available resource with matching checksum: [https://repo.maven.apache.org/.../gson-2.11.0.jar, <h1 path>]" for every POM and jar, and the fresh writable home gets its own copy of all 6 files.
  implication: CONFIRMED (keying part) - the read-only cache is keyed per repository. On CI the outer home (and every other job's home, which all use the mirror init script) can never give the fixtures, which ask mavenCentral(), a cache hit; at best Gradle saves the body of a file it already has, still paying one HTTP request to repo.maven.apache.org per POM and per jar and a copy into the shared TestKit home. The halving that GRADLE_RO_DEP_CACHE gave locally (505 s -> 254 s) cannot happen on CI by construction.

- timestamp: 2026-12-02T02:20:00Z
  checked: Experiment B - 6def2ea tree (git archive export) on the 10-core M1 Pro, `./gradlew :build-logic:functionalTest --no-daemon`, four forks, fresh TestKit home, fresh GRADLE_USER_HOME that only this outer build populated (no mirror, so the repository matches the fixtures'), CPU and java RSS sampled every ~4 s; results in <scratchpad>/results-B-cihome
  found: 308 tests pass. Total 613 s, of which 219 s outer build with a cold home and a 394 s test window (author's run with the full ~/.gradle home - 219 s window). Sum of class times 964 s (research with the full home - 540 s). The TestKit home downloaded 418 MB, 755 files, 106 groups, against 163 MB / 62 groups in the outer home; the extra groups are mostly the import chain of the platform BOMs (org.springframework.*, org.apache.*, io.netty, org.testcontainers, org.axonframework, ...), detekt, ktfmt / google-java-format, Kotlin compiler artifacts. First classes of each fork were inflated by the downloads (Conventions 115 s vs 29 s serial, DependencyLicenceCheck 88 s vs 37 s). Average busy cores in the window 4.71 of 10 (p90 8.6, max 9.9); peak java RSS 4.6 GiB.
  implication: H-CACHE CONFIRMED on its own - an outer home that holds only the outer build's artifacts turns the local 219 s window into 394 s even with 10 cores and a matching repository, which is the CI figure (413 s, 437 s). Four forks demand about 4.7 M1 cores on average with peaks near 10, more than a 4-vCPU runner offers.

- timestamp: 2026-12-02T02:22:00Z
  checked: Fork chains of experiment B, rebuilt from the XML start/end times (each class starts within milliseconds of the previous class of the same fork)
  found: Fork A - CoverageTiers, BuildScriptLintCheck, DaemonJvmCheck (157 s), GeneratedFileCheck, NoticeCheck, done at 208 s. Fork B - DependencyLicenceCheck, GovernedPathsFormat, ImageReferenceCheck, PrTemplateCheck, done at 120 s, then idle 274 s. Fork C - CiMavenMirror (217 s), ContainerImageInputs, Diagrams, Formatting, LineWidth, TestSuites (80 s), AskRulesCheck, AskRulesCheckInputShape, ConfigPolicyCheck, QodanaProfileCheck, ToolingTableCheck, done at 394 s. Fork D - 8 classes, done at 243 s. So 4/5/11/8 test classes per fork, not 7 each; ideal balance would be 964/4 = 241 s.
  implication: H-IMBALANCE CONFIRMED - Gradle dispatches every scanned class file (helpers and Kotlin synthetic classes included, because JUnit Platform detection happens in the worker) round-robin up front, with no work stealing, so the test classes land unevenly and in file-system order; the fork that gets CiMavenMirror (four included-mode tests under the cross-fork lock, each compiling the included build-logic) plus TestSuites bounds the window. Here imbalance alone cost 394 - 241 = 153 s (39 percent of the window). File-system order differs between APFS and the runner's ext4, so the CI assignment is unknown but just as unbalanced by construction.

- timestamp: 2026-12-02T02:30:00Z
  checked: Simulation of Gradle's dispatch against the observed fork chains of B - the 206 class files of build-logic/build/classes/kotlin/functionalTest walked in sorted order, anonymous classes (names ending in $<digits>) dropped, the rest dealt round-robin to 4 forks; plus a longest-first (LPT) assignment of B's measured class times
  found: The model reproduces B exactly - 61 candidate class files (28 test classes and 33 non-test ones such as $Companion, GradleFixture and the withClue inline classes), giving 8 / 4 / 11 / 5 test classes per fork and the observed groups (fork C = CiMavenMirror, ContainerImageInputs, Diagrams, Formatting, LineWidth, TestSuites + 5 governance classes). The in-fork order is alphabetical, so the walk is sorted and the assignment depends only on class-file names, not on the file system - CI gets the same assignment. With B's class times an LPT assignment would finish in 241 s (= sum/4) against the 394 s round-robin result; the lower bound of any assignment is the single CiMavenMirror class, 217 s.
  implication: The imbalance is deterministic and structural - the same fork always carries the four included-mode CiMavenMirror tests and the heaviest default class (TestSuites). It explains why the local warm run was no faster than the cold one (ADR-0010 summary: "the slowest fork ... bounds the window either way") and caps every environment's four-fork speedup at about sum/critical-fork.

- timestamp: 2026-12-02T02:40:00Z
  checked: Per-test times of the heavy classes in experiment B (XML testcase times)
  found: CiMavenMirror (fork C, starts at 0 s) - first included-mode test 161.1 s, second 51.4 s, third 1.8 s, fourth 2.6 s. DaemonJvmCheck (fork A, starts at 38 s) - "different majors fail and name the regeneration command" (included mode, fixture daemon on JDK 21) 150.3 s, its 8 other tests 0.5-1.5 s each. Diagrams "check depends on checkDiagrams" (included mode) 27.6 s, the 16 others 0.3-1.5 s. Conventions "editing the java-version file invalidates the configuration cache" 101.4 s (first heavy fixture of its fork, cold TestKit home); DependencyLicenceCheck first test 25.9 s and its SBOM test 43.4 s. TestSuites 80 s spread over 15 tests of 0.3-17.7 s.
  implication: The single-fork critical path is the included-mode chain. The first included-mode fixture compiles the real build-logic in a nested build and resolves its plugin classpath into the TestKit home; the JDK 21 test then waits for the cross-fork lock (about 120 s) and recompiles build-logic on JDK 21; the next JDK 25 included-mode test recompiles it again (51 s). These compiles are serial by design (the lock) and CPU-heavy (Kotlin DSL precompiled script plugins), and they sit on the same fork as TestSuites. In the old serial suite the same compile was charged to the very first fixture and CiMavenMirror took 7.4 s.

- timestamp: 2026-12-02T03:05:00Z
  checked: First container run (Linux arm64 on colima, --cpuset-cpus=0-3, four forks, cold TestKit home, outer home from the outer build only) - discarded for timing because the image lacked libatomic1 (node failed to start, so 14 Prettier/node tests failed in under a second) and JDK 21 (the JDK 21 test failed after 112 s); results kept in <scratchpad>/dpeek-c4-f4
  found: Same fork groups as on macOS - the fork holding CiMavenMirror (197 s), Diagrams, TestSuites and 8 more classes ended at 390 s, the other three at 145 s, 195 s and 275 s; sum of class times 1005 s; the cgroup used on average 1.93 of its 4 CPUs over the window; peak memory 6.8 GiB of 14.
  implication: The round-robin assignment is the same on Linux overlay/ext4 as on APFS, so CI runs this exact assignment. Even with 4 CPUs and the Prettier work missing, the cold four-fork run kept only about half the CPUs busy - it waits on downloads, the lock and idle forks more than on CPU.

- timestamp: 2026-12-02T03:20:00Z
  checked: Experiment C, container c4-f4 cold (corrected image: libatomic1 + openjdk-21; Linux arm64, --cpuset-cpus=0-3, --memory=14g, four forks, cold TestKit home, outer home from the outer build only) - the closest emulation of a CI run; results in <scratchpad>/dres-c4-f4 (cold-*)
  found: 308 tests, 0 failures. Window 474 s (CI 413 s and 437 s), total 494 s. Sum of class times 1166 s; cgroup CPU busy on average 2.11 of 4 over the window; peak memory 7.7 GiB. Forks end at 138 s, 244 s, 309 s and 474 s; the last one is again CiMavenMirror (273 s) + TestSuites (96 s) + Diagrams (39 s) + ContainerImageInputs (34 s) + Formatting (21 s) + 6 small classes. A longest-first assignment of the same class times would end at 292 s; the largest single class is 273 s.
  implication: The emulation reproduces the CI window within about 10 percent. Even on 4 CPUs the cold run is not CPU-bound on average (about half the CPU idle), so the CI window is set by the critical fork's serial chain (included-mode compiles + downloads) and by the uneven round-robin, not by raw CPU capacity.

- timestamp: 2026-12-02T03:26:00Z
  checked: Experiment C, container c4-f4 warm - same container, --rerun right after the cold run, so the TestKit home holds every fixture dependency (the condition the local "with GRADLE_RO_DEP_CACHE" runs approximate)
  found: 308 tests, 0 failures. Window 258 s (cold 474 s), total 265 s. Sum of class times 514 s (cold 1166 s); CPU busy on average 2.98 of 4; peak memory 7.4 GiB. Forks end at 40 s, 88 s, 128 s and 258 s; the last is CiMavenMirror (129 s) + TestSuites (70 s) + Formatting (20 s) + ContainerImageInputs (16 s) + Diagrams (11 s) + 6 small classes. Balanced (LPT) bound 129 s, equal to the CiMavenMirror class alone.
  implication: On 4 CPUs, fixture dependencies that are not available locally cost 216 s of the 474 s window (46 percent) and more than double the summed fixture time. With them available the window halves, and the round-robin imbalance then dominates - the critical fork is exactly twice the balanced bound while two forks sit idle for 130-218 s.

- timestamp: 2026-12-02T03:33:00Z
  checked: Experiment C, container c10-f4 cold (--cpuset-cpus=0-9, otherwise identical to c4-f4 cold)
  found: 308 tests, 0 failures. Window 420 s (c4 cold 474 s), total 444 s. Sum of class times 1033 s; CPU busy on average 2.88 of 10; peak memory 8.4 GiB. Same fork groups; the CiMavenMirror fork ends at 420 s (CiMavenMirror 241 s, TestSuites 82 s), the others at 125 s, 216 s and 273 s. LPT bound 259 s.
  implication: In the CI condition (cold TestKit home, outer-only cache) 2.5 times the CPUs buys only 54 s (11 percent). H-CPU is a minor contributor there; the cold window is governed by downloads and the critical fork.

- timestamp: 2026-12-02T03:38:00Z
  checked: Experiment C, container c10-f4 warm (--rerun after its cold run)
  found: 308 tests, 0 failures. Window 247 s (c4 warm 258 s); sum 525 s; CPU busy on average 3.95 of 10; peak 7.5 GiB. Forks end at 47 s, 94 s, 138 s and 247 s; the last is CiMavenMirror (121 s) + TestSuites (64 s) + Formatting (21 s) + ContainerImageInputs (20 s) + Diagrams (10 s) + 6 small classes. LPT bound 132 s.
  implication: H-CPU ELIMINATED as a main cause, at least on M1-class cores - with every dependency local, 10 CPUs beat 4 CPUs by 11 s (4 percent), and with cold dependencies by 54 s (11 percent). Four forks need about 3 to 4 busy cores. The runner's 4 SMT vCPUs (likely 2 physical EPYC 7763 cores) offer less than 4 M1 cores, so CPU can add a modest share on CI, but the measured CI window (413-437 s) is already below the 4-CPU container's (474 s), so it cannot explain the gap.

- timestamp: 2026-12-02T03:50:00Z
  checked: Experiment C, container c4-f2 cold (4 CPUs, maxParallelForks = 2 edited in the container copy only, cold TestKit home); warm leg skipped. Prediction from the dispatch model with the c4 four-fork class times - 2 forks 783/383 s cold, 387/128 s warm; 3 forks 754/110/302 s cold, 305/74/135 s warm
  found: 308 tests, 0 failures. Window 510 s (four forks 474 s); total 539 s. One fork ran 19 test classes and ended at 510 s (CiMavenMirror 184 s, TestSuites 78 s, Conventions 57 s, Diagrams 45 s, ...), the other ran 9 and ended at 172 s. Sum of class times 682 s (four forks 1166 s); CPU busy 1.81 of 4; peak 6.3 GiB. A balanced two-fork split of these class times would end at 341 s.
  implication: Fewer forks do not help on 4 CPUs - with round-robin dealing, two forks are as lopsided as four (19 vs 9 classes) and slower overall. The much lower summed time at two forks (682 s vs 1166 s) shows how much four forks inflate each fixture in the cold condition (download and cache-lock contention plus CPU); a balanced two-fork split (341 s) would already beat today's four forks (474 s). Balance, not fork count, is the lever.

- timestamp: 2026-12-02T03:52:00Z
  checked: Clean-up after the experiments
  found: All experiment containers removed, image dcbdiag-cold removed, `docker image prune -f` removed only the dangling layers of these builds (all pre-existing images still listed, including docker.axoniq.io/axoniq/axonserver:<none>, which shares its ID with the tagged image); no java process from the scratchpad runs left; no background command left running.
  implication: No side effects on the main checkout, the user's ~/.gradle (experiments used scratch Gradle homes; the cache probe read only ~/.gradle/wrapper) or the colima VM beyond the build cache of the docker daemon.

## Resolution

root_cause: |
  Two confirmed causes act together (AND-gate), plus a measurement artefact in the 25 percent figure.
  (1) Fixture dependencies are local in the local measurement and remote on CI (data/config). The local after-run read every fixture dependency from the developer's ~/.gradle through GRADLE_RO_DEP_CACHE, resolved from the same mavenCentral() the fixtures use. On CI the outer home holds only what `:build-logic:functionalTest`'s outer build resolves (62 groups, 163 MB, vs 106 groups / 418 MB / 755 files the fixtures need: the platform BOM import chain, detekt, ktfmt, the Kotlin 2.4 compiler, ...), and everything in it was resolved through the CI-only Maven Central mirror init script, while the fixtures run in TestKit's own user home without that script and ask mavenCentral(). Gradle keys the read-only cache per repository, so the fixtures get no hit at all (at best a checksum reuse that still costs one request per file). Every CI run therefore downloads the fixture dependencies into a fresh TestKit home, with four fixture daemons contending at the start. Emulated on 4 CPUs this costs 216 s of a 474 s window and doubles the summed fixture time (1166 s vs 514 s); on the Mac, 394 s vs 219 s. This is the factor of about 1.8 that the local 3.6x had and CI never gets.
  (2) A deterministic fork imbalance puts the included-mode compile chain on the critical fork (code/config). Gradle deals the 61 non-anonymous class files of the suite (28 test classes and 33 helper, companion and inline classes) round-robin in sorted order to the forks, up front and without work stealing. With four forks this always gives 8/4/11/5 test classes, and the fork with 11 holds CiMavenMirrorFunctionalTest - whose four included-mode fixtures compile the real build-logic in a nested build, wait on the cross-fork lock while the JDK 21 test compiles it on JDK 21, then recompile it on JDK 25 - together with TestSuites, Diagrams, Formatting, ContainerImageInputs and six more. That fork ends last in every run measured (B, container c4/c10 cold/warm, the author's local run) at about twice the balanced bound (258 s vs 129 s warm on 4 CPUs; 474 s vs 292 s cold), while two forks idle for minutes. It caps the four-fork gain everywhere; with three or two forks the same dealing is even more lopsided.
  (3) Measurement: the 25 percent compares step times. Both four-fork runs had a setup-gradle cache miss (exact-match key, any *.gradle* change) and paid 76-84 s before the first test instead of the usual 32-36 s, and the serial side is one sample (614 s window) from a distribution of 539-772 s (median 637 s over 51 runs). Like for like the test window fell 637 -> 425 s, 1.5x.
  CPU capacity (4 SMT vCPUs) is a minor contributor: 10 vs 4 CPUs in the same container gained 4 percent warm and 11 percent cold, and the CI window is already below the 4-CPU emulation.
fix:
verification:
files_changed: []
