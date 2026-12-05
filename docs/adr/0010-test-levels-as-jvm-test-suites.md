---
status: "accepted"
date: "2026-12-05"
decision-makers: ["repository author"]
---

# ADR-0010: Test levels are JVM test suites, and `check` runs every one of them

## Context and Problem Statement

The project needs distinct test levels from the first module on (TEST-11), with shared helpers (TEST-12) and the agreed
libraries (TEST-14). The levels differ in what they need: DCB decisions can run in memory, a service needs its Spring
context and a database, and conditional appends need a real Axon Server. Gradle wires only the built-in `test` task into
`check`, so a suite that is added later is silently outside the done criterion unless something wires it.

The author and the agents that execute plans also need one command that means "done", and CI needs a layout that is both
fast and complete.

## Decision Drivers

- `check` and `build` must be the single done criterion for the author, GSD executors and CI, so that nobody reports green
  without the integration tests.
- The boundary between levels must be a real infrastructure boundary, not a convention.
- Tests that share infrastructure must be safe to run in parallel.
- The image of every container comes from the version catalog, pinned by digest (INFRA-09).
- Every level must count toward coverage (TEST-11).

## Considered Options

- Three suites, `test`, `componentTest` and `integrationTest`, from a `courses.test-suites` convention, with `check`
  running all of them (chosen).
- H2 in PostgreSQL mode for component tests.
- A `quickCheck` and a `fullCheck` aggregate next to `check`, or `integrationTest` outside `check` and run explicitly.
- One CI job for everything, or one job per suite.
- The shared Axon Server container holder of `axoniq-testcontainer` (`SharedAxonServerContainer`) as the singleton.
- Purging the shared Axon Server between tests.
- Adding Kover (coverage) in Phase 3, as RESEARCH first proposed.
- A Konsist rule over the `*.gradle.kts` scripts instead of a build-logic check, for the test-fixtures rule (amendment of
  2026-12-05).

## Decision Outcome

Chosen option: "three JVM test suites from one convention, all wired into `check`", because it makes the infrastructure
boundary the level boundary and the cheapest correct done criterion one command. The decisions D-15 to D-22 and TEST-11
settle the details:

- **The suites (D-15).** `test` is unit level: no Spring and no containers, and DCB decisions run on `AxonTestFixture` in
  memory. `componentTest` is one service with its Spring context, a real PostgreSQL in Testcontainers and Axon in
  memory. `integrationTest` runs against a real Axon Server container, with conditional appends and cross-service flows.
  The boundary between component and integration is Axon Server. A fourth suite, `architectureTest`, holds the Konsist
  rules of `:architecture-rules` and `:code-rules` (D-17), and the build logic keeps its TestKit tests in
  `functionalTest`.
- **H2 rejected.** H2 in PostgreSQL mode lacks `COLLATE "C"`, `ON CONFLICT` upserts, `jsonb` and dialect-faithful Flyway
  migrations, and it gives false confidence.
- **`check` and `build` run every suite (D-19).** The convention adds every suite's test task to `check`, and orders them
  with `mustRunAfter`. There is no `quickCheck` and no `fullCheck`. A human who wants a fast loop runs `./gradlew test` or
  `componentTest`. The Gradle build cache keeps unchanged integration tests from re-running, with one exception: the
  command service's suite re-runs in the GSD gates ([ADR-0004](0004-gsd-configuration.md)) and in the two CI jobs below.
- **Parallel CI jobs (D-20).** `build` runs
  `./gradlew build checkDependencyLicences checkStaleSuppressions checkTestFixtures -x integrationTest -x :build-logic:functionalTestLanes -x :koverVerify -x :checkCoverageTiers`
  (amendment of 2026-12-05), `integration-test` runs
  `./gradlew integrationTest :command-service:integrationTest --rerun` with the Kover tasks, and `functional-test`
  runs `./gradlew :build-logic:functionalTestLanes`, on a pull request only when it changes an input of the suite
  (amendment of 2026-12-01); `ci-success` aggregates all three, so together they are `check`. The
  TestKit suite of `build-logic` got its own job on 2026-11-25: it ran its fixtures one at a time then and took about 9
  of the 13.5 minutes of the `build` job (CI run 45507745588). It ran in four forks after the first amendment of
  2026-12-02 and runs in four balanced lanes since the second. Locally, `check` still runs it (D-19).
- **Shared infrastructure.** Testcontainers singletons live in a small `:test-support` module (D-18), because
  they belong to no module's types. Helpers for a module's own types live in that module's `testFixtures`: ID fixtures and
  `Arb` generators in the kernel, builders in events, the capture fixtures in the command service. The module owns its
  Axon Server singleton, started from the digest-pinned catalog image, instead of the `SharedAxonServerContainer` holder
  of `axoniq-testcontainer`, whose image is a hard-coded floating `latest` that bypasses the pin (UP-0007). Reuse across
  JVMs is opt-in and local only (`testcontainers.reuse.enable`), and CI never enables it.
- **Isolation by fresh data (D-16).** Tests on the shared Axon Server create their own entities from fresh TypeIDs and
  never purge the store. That is parallel-safe because DCB criteria select events by tag, and a global check such as name
  uniqueness uses unique data.
- **Fork settings per level (D-22).** Unit tests keep several forks. `componentTest` and `integrationTest` use one fork
  per module, so the container singletons and the Spring context cache are reused. In-fork JUnit parallelism waits for
  measurements.
- **Libraries (D-21).** Only what a suite uses is added: `kotest-property` and the assertion library of Kotest under the
  JUnit runner (the Kotest runner is not used, so JUnit and `AxonTestFixture` stay the one style), Testcontainers and
  Awaitility. Awaitility joined every suite in Phase 3 with the first eventually consistent test, the publication of
  decision records. MockK and `AxonTestFixture` arrive in Phase 3 with the first decisions.
- **Naming and style.** A test class ends with the suffix of its suite: `*Test`, `*ComponentTest`, `*IntegrationTest`,
  `*ArchitectureTest`, `*FunctionalTest`. A test function has a block body, because an expression-bodied test that returns
  a value is not run by JUnit and is skipped without a signal.
- **Coverage (TEST-11).** Kover is applied inside `courses.test-suites` with no test task excluded and no class filter, so
  `test`, `componentTest` and `integrationTest` all feed the module's coverage report. Aggregation across modules,
  thresholds and the CI reporting are left to TEST-08 in Phase 3. Leaving Kover itself to Phase 3, as RESEARCH first
  proposed, was rejected because TEST-11 is a Phase 2 requirement.

Amendment of 2026-11-28 (author decision): CI's Gradle jobs restore a Gradle user home that `setup-gradle` wrote from
main with `cache-provider: basic`. Its `~/.gradle/caches` includes the local build cache and cannot be narrowed (the
integration job of main push run 45839542899 loaded build-logic tasks FROM-CACHE). A pull request that leaves the
command service unchanged could therefore replay main's result, and a replayed pass of a suite that races a real
Axon Server proves nothing. The `integration-test` and `compose-smoke` jobs now name
`:command-service:integrationTest --rerun`. In `compose-smoke` a replay would also skip the host scenario against the
stack the job starts, because the running stack is no task input. The `:test-support` smoke suite, the unit and
component suites and compilation stay cacheable.

The cost is none for a pull request that changes the command service, because the suite executes anyway. Otherwise it
is about one minute in `integration-test` (the Phase 2 suite took about 57 seconds in CI run 46099471930) and a JVM
and Spring start in `compose-smoke`. Locally, the job command took 40 seconds warm with the re-run. The re-run cannot
make a job slower than a run in which every task executes. The cold local run of the job command took 71 seconds, and
cold CI runs of the Phase 2 job took 2 minutes 31 seconds to 3 minutes 8 seconds. So `timeout-minutes` stays 30 for
`integration-test` and 20 for `compose-smoke`. The gate side of the change is in
[ADR-0004](0004-gsd-configuration.md).

Amendment of 2026-12-01 (author decision): the TestKit suite of `build-logic` takes about 14 minutes and is the longest
CI job, and most pull requests, such as documentation, upstream records and domain code, cannot change its result. A pull
request now runs the suite only when its merge commit changes an input of it. The first step of `functional-test` after
the checkout runs `scripts/ci/functional-test-inputs.sh`. The script compares the merge commit that `actions/checkout`
checks out with its first parent, which is the base the pull request merges into, and the checkout fetches both with
`fetch-depth: 2`. When no input changed, every later step is skipped by its own `if:` and the job still ends with
`success`. A job that is skipped as a whole would count as a failure of `ci-success` under
[ADR-0001](0001-workflow-permissions-and-required-checks.md), so the job itself never carries an `if:`. The decision is
plain git in a repository script, so no third-party paths-filter action joins the supply chain and the decision is
testable locally.

The inputs come from what the suite reads, in the three groups of the script. First, `build-logic` and the build that
compiles and runs it: the settings, the properties, the version catalog, the wrapper, the daemon JVM criteria and
`.java-version`. Second, the repository files that the `functionalTest` task declares as inputs, which are the files the
fixtures copy or read, plus `scripts/ci`. Third, the environment of the job: the workflow, the `maven-central-mirror`
action, and the mise configuration, lock and run-control files that pin the shfmt and taplo the job installs; since the
second amendment of 2026-12-02 a change of `mise.toml` or `mise.lock` counts only through what the job reads, and
`.mise/locks` is no input. The root build
script, the module build scripts, documentation and the other workflows are deliberately not inputs, because the fixtures
never read them. The rule for the future is that a fixture that reads a new repository file declares it as a
`functionalTest` input, which Gradle needs anyway for the task to stay cacheable, after which
`scripts/ci/test-functional-test-inputs.sh` fails until the script lists the file.

The decision fails safe. Every push to main, every `workflow_dispatch` run and every other event runs the suite, and so
does a pull-request checkout whose HEAD lacks the two parents of a merge commit. Only a proven skip writes `skip=true`,
and the later steps run on `skip != 'true'`, so a missing step output runs the suite as well. The step prints why it
decided and every changed file, raises a notice annotation on a skip, and puts the file listing between
`::stop-commands::` and its random resume token, because a changed file name is text that the pull request author
controls.

The cost is that a skipped pull request relies on the last push run of main for the same inputs. The up-to-date branch
rule of the `main` ruleset makes the tip of main the base, and every push to main runs the suite in full. Drift outside
the repository, such as the runner image or a remote repository, shows on the next push to main, and `workflow_dispatch`
on a branch forces a full run. Locally, `check` still runs the suite (D-19), so no Gradle file changed.

Amendment of 2026-12-02 (quick task 261201-x4k): the TestKit suite of `build-logic` runs in parallel, in four forks
until the second amendment of 2026-12-02 replaced them with four balanced lanes. It ran serially
because every fixture included the real `build-logic` directory through `includeBuild`. Those nested builds compile that
directory into its own build directory, so two fixtures running at once would rewrite the classes the other one loads,
and in a fresh TestKit home, as on every CI runner, each fixture resolved the plugin classpath of `build-logic` again.
The Phase 1 finding that an injected plugin classpath cannot resolve the typed `libs` accessor no longer holds on Gradle
9.9.3: the runtime classpath of `build-logic` carries the accessor classes, and with them the accessor resolves.

The fixture now has two modes. By default it loads `build-logic` through `GradleRunner.withPluginClasspath` from a
frozen copy of its jar, which the `syncPluginUnderTest` task writes into `build-logic/build/plugin-under-test` before the
Test task starts, followed by the runtime dependencies of `build-logic`. The Test task gets that classpath as a
`@Classpath` input of a `CommandLineArgumentProvider`, so Gradle infers that the sync runs first. Five tests keep the
included mode, because their subject is the included build itself: the four tests of `CiMavenMirrorFunctionalTest`
assert the repositories of the included `build-logic` build, and `check depends on checkDiagrams` of
`DiagramsFunctionalTest` runs the root `check`, which `courses.root` wires to the `check` of the included `build-logic`.
A sixth test, `different majors fail and name the regeneration command` of `DaemonJvmCheckFunctionalTest`, first ran
its fixture daemon on JDK 21 in the included mode. It now creates the mismatch through `.java-version`, with the daemon
JVM properties at the build JDK, and runs in the default mode (author decision of 2026-12-02, chosen over the private
copy of `build-logic` that the debug session below proposed). So no fixture daemon runs on JDK 21, and the real
`build-logic` is compiled only on the build JDK. Every included-mode run holds an exclusive `FileChannel` lock on a file
under `build-logic/build/tmp/functionalTest`, across forks. The lock must stay: two included builds in different forks
would write the same build directory at the same time, and the configuration cache test holds it across both of its
runs.

Every fixture build also reads the outer Gradle user home's `caches` directory as a read-only dependency cache through
`GRADLE_RO_DEP_CACHE`, which halved the cold suite in the research for this task (505 seconds to 254 seconds). Gradle's
documentation advises against pointing the read-only cache at the cache of a Gradle installation in use, because that
cache may be written while it is read. That risk is accepted (author decision of 2026-12-02): Gradle never writes to a
read-only cache, a torn read can only fail a fixture build and never make one pass, the CI job runs no other Gradle work
while the Test task runs, and one line of `GradleFixture` reverts it. The forks are a fixed four rather than a share of
the processors, because a fork mostly waits on its fixture daemon.

No test may pass because the plugin is loaded differently. `GradleFixture.runAndFail` fails a test whose build output
carries a plugin-load failure (`was not found in any of the following sources`, a missing `LibrariesForLibs`
extension, `UnsupportedClassVersionError`, `NoClassDefFoundError`, or a missing included `build-logic`), so such a
failure cannot satisfy a test that expects some other failure. A canary test proves that a default fixture includes no
build and applies `courses.root` from a jar with the content of the frozen jar (Gradle loads it from a copy in its
transforms cache). A one-off mutation of a message in `JavaVersionFile.kt` failed the test that asserts that message
and re-ran `syncPluginUnderTest`, and every run counts exactly 308 tests: the 307 that existed before and the canary.

Measured locally on a 10-core Mac with 32 GB of memory, macOS 27.2.1, Temurin 25.0.5.1 and Gradle 9.9.3, each run with
`--rerun`: one fork with a cold TestKit home, on the code before this amendment, took 13 minutes 25 seconds (the test
window was 804 seconds) for 307 tests. Four forks with a cold TestKit home took 3 minutes 41 seconds (window 219
seconds), and with a warm one 3 minutes 51 seconds (window 229 seconds), each for 308 tests. The machine ran other work
during the four-fork runs (load average 6 to 11, against 3 at the start of the serial run), so the four-fork times are,
if anything, pessimistic. The summed resident memory of all `java` processes, sampled every 20 seconds, peaked at 5.9 GiB
in the cold run, 3.9 GiB above the sample taken before it. The research for
this task measured a warm serial run at 718 seconds. In CI the gain is smaller: the first run of the four-fork suite (pull
request #53, 2026-12-02) took 8 minutes 9 seconds for the `Functional tests` step on the 4-vCPU GitHub-hosted runner,
against 10 minutes 46 seconds for the serial suite in main run 46665561582 (2026-12-01). That single comparison
understates the gain: over 51 serial CI runs the median test window was 637 seconds, and the two first four-fork runs
had windows of 413 and 437 seconds, about a third less. Debug session `testkit-ci-speedup-gap` found why CI gains less
than a local machine. First, the read-only dependency cache serves the fixtures nothing on the runner: the outer Gradle
home there holds only what the outer build resolves, and it resolved that through the CI-only Maven Central mirror,
while the fixtures resolve from `mavenCentral()`, and Gradle keys its cache per repository; so every run downloads the
fixture dependencies again. Second, Gradle deals the test classes to the four forks up front, and the fork that gets
`CiMavenMirrorFunctionalTest` and its compiles of the real build logic finishes last at about twice the balanced time.
The CPU count matters little: four instead of ten CPUs cost only 4 to 11 percent in the same container.

The remedy for the first cause (quick task 261202-dsd) gives the fixtures a dependency cache of their own on CI. The
`functional-test` job sets `COURSES_TESTKIT_DIR` on its Gradle step. The functional-test tasks hand it to the test JVM
as the system property `testKitDir` through an `@Internal` argument provider, so the location never enters the task's
cache key, and `GradleFixture` uses it as the TestKit home of every fixture build. Elsewhere the variable stays unset,
and the functional-test tasks hand the fixtures one default home under `build-logic/build` (second amendment of
2026-12-02). Before the suite, the job restores that home's `caches/modules-2` with `actions/cache/restore`. The lock
files and `gc.properties` stay out of the saved entry, as Gradle's guidance for copying the dependency cache says; the
second amendment of 2026-12-02 corrects how. The key hashes the version catalog, the wrapper properties (a copied cache needs a compatible Gradle
version), `platform/build.gradle.kts` and the build scripts and sources of `build-logic`, and a prefix restore key
reuses the latest entry when one of them changes. Only a passing run on main without an exact hit saves the cache,
so pull requests only read it. An entry holds about 420 MB (the cold run below left 422 MB) and shares the repository's
10 GB cache budget with the setup-gradle and Qodana entries. The mirror init script stays out of the TestKit home: the
fixtures resolve from `mavenCentral()`, the repository the cached entries were written under, and
`CiMavenMirrorFunctionalTest` keeps testing the declared repositories. Every run that executes the suite also uploads
its XML results as the artifact `functional-test-results`, kept 30 days, so the CI test windows can be compared over
runs; the HTML reports keep their upload on a failure or a cancellation.

The effect on CI is small. Debug session `testkit-warm-cache-no-gain` compared the main runs before and after the
first warm run: the restored cache saves the runner only about 10 seconds of downloads per fork, net about 15 seconds on
the critical fork, and the summed class time, normalised by each run's speed factor, is the same cold and warm (927
seconds against 925 seconds), because the runner reaches Maven Central at data-centre speed. The cache is kept because
it spares Maven Central about 400 MB per run. Locally the gain looked large: on the same Mac with an outer Gradle home
that emulates the runner (fresh, the mirror init script in `init.d`, only the Gradle distribution reused), each run
with `--rerun` and four forks, the code before this remedy with a cold TestKit home took 8 minutes 27 seconds (test
window 384 seconds, summed class times 829 seconds), both changes with a cold TestKit home 7 minutes 45 seconds (window
357 seconds, class times 762 seconds), and both changes with a TestKit home that held only the restored
`caches/modules-2` of the cold run 5 minutes 41 seconds (window 238 seconds, class times 503 seconds), each for 308
tests in 28 result files, none skipped. That gain was the download time over the author's connection, which a runner
never pays, so it does not carry over. The round-robin fork imbalance, the second cause, is addressed by the second
amendment of 2026-12-02.

For this remedy the inputs in `scripts/ci/functional-test-inputs.sh`, the skip rule, D-19 and the job's
`timeout-minutes: 30` did not change.

Second amendment of 2026-12-02 (quick task 261202-ov2, author decision of 2026-12-02): the suite runs in four balanced
lanes, a hanging run leaves diagnostics behind, the TestKit dependency cache drops its lock files before the save, and
a change of `mise.toml` or `mise.lock` counts as an input of the suite only through what the job installs.

The lanes. Gradle deals the test classes of one Test task to its forks round-robin and up front. A model of that
dealing over the class files of the suite reproduced the fork groups of all six CI runs 271 to 281, and in every one of
them the fork that got `CiMavenMirrorFunctionalTest` ended at 1.3 to 1.8 times the balanced bound. More forks of the
one task do not help on the runner, because every test JVM takes a worker lease, so at most `--max-workers` of them run
at once across all Test tasks, four on the 4-vCPU runner (in Gradle 9.9.3 `ForkingTestDefinitionProcessor` takes a
lease per fork, and `TestMainAction` releases the task's own lease while it waits). With the per-class times of those
runs normalised by a per-run speed factor, the model gave 374 seconds for the critical fork as it was, 416 seconds for
one lane with `CiMavenMirrorFunctionalTest` plus three round-robin forks, which is worse, 261 seconds for one lane plus
four forks, which needs five leases, and 218 to 219 seconds for four explicit lanes from a longest-first assignment.
Those are model predictions, not results.

So `check` and the `functional-test` job run the suite through the lifecycle task `functionalTestLanes`, which depends
on four single-fork Test tasks, `functionalTestLane1` to `functionalTestLane4`. Lanes 1 to 3 run the explicit class
lists in `build-logic/build.gradle.kts`, assigned longest first from the normalised CI class times. Lane 1 holds the
two included-mode classes, `CiMavenMirrorFunctionalTest` and `DiagramsFunctionalTest`, so they never wait for each
other's lock. Lane 4 runs every class the lists do not name, so a new or renamed class still runs, and a check at
configuration time rejects a class listed for two lanes. `functionalTest` stays the whole suite in four round-robin
forks for a focused `--tests` run and is no longer wired into `check`. The shared inputs, system properties and
argument providers are declared once for all five tasks, and every one of them now passes `testKitDir`:
`COURSES_TESTKIT_DIR` on CI, and elsewhere one shared home under `build-logic/build/tmp/functionalTest/work`, the
directory that was TestKit's default home for the forks of the one task. The `build` job excludes
`:build-logic:functionalTestLanes`, and the `functional-test-results` artifact holds one directory per lane.

Measured on the same Mac with the method above (a fresh outer Gradle home with the mirror init script, a TestKit home
that held only the restored `caches/modules-2`) plus `--max-workers=4`, the runner's lease count, each run with
`--rerun`. The four round-robin forks of the code before this amendment took 8 minutes 17 seconds with a cold TestKit
home (window 365 seconds, summed class times 754 seconds, the fork with `CiMavenMirrorFunctionalTest` ending last while
the others ended at 93, 98 and 198 seconds), and 5 minutes 54 seconds and 5 minutes 28 seconds warm (windows 240 and 207
seconds, class times 507 and 494 seconds, the same fork last, the others ending at 150 seconds or earlier). The four
lanes took 4 minutes 54 seconds through `functionalTestLanes` and 4 minutes 34 seconds with every lane named, both warm
(windows 181 and 174 seconds, class times 468 and 490 seconds). The lanes started within a second of each other in
both runs and ended at 109, 181, 119 and 59 seconds and at 130, 174, 114 and 72 seconds; locally lane 2, with
`TestSuitesFunctionalTest`, `FormattingFunctionalTest` and `QualityGatesFunctionalTest`, ends last, because those
classes weigh more on the Mac than on the runner. Every run counted 311 tests in 28 result files, none skipped, and
each lane held exactly its planned classes. The load average before the runs was 2, 10, 36, 4 and 5, because other
agents shared the machine.

How the CI effect is read. The step time is no measure: it includes the outer build's setup, and the runners differ in
speed by a factor of 1.7. The window is: the earliest class start to the latest class end over the XML of every lane
directory of the `functional-test-results` artifact. A run's speed factor is the median, over the test cases whose mean
over the reference runs is at least 1 second, of the case's time divided by that mean, and the normalised window is the
window divided by the speed factor. The reference is the six four-fork runs 271 to 281, whose normalised windows were
418, 389, 379, 430, 368 and 398 seconds, median 393 seconds; their per-case means are kept in
`.planning/quick/261202-ov2-balance-the-testkit-forks-make-hangs-dia/261202-ov2-ci-reference.json`, because the
artifacts expire. The lanes' effect is the median normalised window of at least three runs with lanes against 393
seconds. This amendment claims no CI number for the lanes.

The cache correction. The restore and save steps of the TestKit dependency cache listed `caches/modules-2` with two
negated entries for its `*.lock` files and `gc.properties`. Those entries had no effect: actions/cache resolves its
paths without implicit descendants and archives a listed directory whole, so a negated pattern below it excludes
nothing (actions/toolkit#713, actions/cache#494). Both steps now list the one path
`${{ runner.temp }}/gradle-test-kit/caches/modules-2`, which keeps restore and save on one cache version (the first
main run after the merge starts a new one), and a step with the save step's condition deletes every `*.lock` file and
`gc.properties` below it before the save. The comments of the job and the remedy above now state the CI-measured
effect of the cache instead of the local one.

Hang diagnostics. CI run 282 hung for more than 29 minutes until the job timeout ended it, and left nothing that showed
where: Gradle writes the XML results only when a Test task ends, and the post-job cleanup killed seven java processes
without a trace. Four layers now make such a run diagnosable. First, every functional test has a default JUnit timeout
of 8 minutes (`build-logic/src/functionalTest/resources/junit-platform.properties`), about three times the largest
single test seen (152.6 seconds in the six CI runs on the slowest runner, 161 seconds locally with a cold TestKit home),
so one hung test plus the slowest normal step, about 12.5 minutes, still ends inside the step timeout. The test runs in
a separate thread, so it fails at the timeout even when the TestKit call ignores the interrupt, and JUnit prints a dump
of every thread to the test's standard output before it interrupts the test. A probe with a 5-second default ended the
four tests of `CiMavenMirrorFunctionalTest` with timeout failures that name each test in 22 seconds, and the class XML
held the stack of the blocked `GradleRunner` call in the failures and in the dump. Second, the `Functional tests` step
has `timeout-minutes: 22`, which leaves the job's 30 minutes room for the dumps and uploads. Third, a watchdog inside the
step runs `scripts/ci/dump-java-processes.sh` once when the Gradle command still runs after 18 minutes, beyond any
normal run, while the test workers still live; a step timeout cancels the Gradle client, and the cancellation stops the
test workers. A step after it runs the same script on a failure or a cancellation. The script writes the thread dump
with locks, the command line, the class-metadata summary (`VM.metaspace`) and the heap summary of every JVM, the process table and the TestKit daemon
logs, and never system properties, the environment or a heap dump. Fourth, the `functional-test-diagnostics` artifact
keeps those dumps and the lanes' binary test results for 7 days. While a lane runs, its results so far sit in
`binary/in-progress-results-generic.bin`, and a finished lane has `binary/results-generic.bin`, so a hung run still
shows which lanes ended and what the hung one ran.

Two probes on the real suite, with a random value in the environment of every fixture build, dumped the live test
workers with their `Test worker` thread inside `GradleRunner` and the fixture daemons of the TestKit home. The random
value appeared in no dump and no copied log: the TestKit daemon logs list environment variable names at debug level,
never their values, so the copy of those logs stays. The fixture daemons run with TestKit's default
`-XX:MaxMetaspaceSize=384m` and `-Xmx512m`, and the largest class-metadata use seen was 295 MB, 77 percent of the limit,
against 67, 50 and 49 percent for the others. No run of this task logged `OutOfMemoryError: Metaspace` or
`DaemonDisappearedException`, so the limit stays; raise it only when a run shows that error or a dump shows a fixture
daemon at 85 percent or more.

The mise inputs. The amendment of 2026-12-01 counted every change of `mise.toml`, `mise.lock` and `.mise` as an input,
so a Renovate pull request that bumps a tool the job never installs ran the whole suite: pull request #60 bumped
`npm:renovate` in `mise.toml`, in `mise.lock` and in its sidecar lock files under `.mise/locks`. The job installs only
`aqua:mvdan/sh` and `aqua:tamasfe/taplo` (the `install_args` of its mise-action step) and reads `min_version`. Now
`scripts/ci/functional-test-inputs.sh` compares the base and head versions of each of the two files with the standard
library's `tomllib` under `python3 -I`, after dropping from the top-level `tools` table every entry of a tool the job
does not install, and counts the file only when the rest differs. So `min_version`, `[settings]`, `[env]` and any other
table that can change an install still count, as do the shfmt and taplo entries and their lock entries. A missing file
on either side, TOML that does not parse, a missing python3 and any other failure of the comparison count the file, so
they run the suite. taplo is not an option, because the runner image does not ship it and mise-action installs it only
after the decision; the ubuntu-26.04 image ships Python 3.14.4, and `-I` keeps a module planted in the checkout off
the import path. The sidecar lock files under `.mise/locks` belong to npm and pipx tools the job never installs and
are no longer an input; every other mise location still is. The comparison prints only fixed text, and the file
listing stays inside the stop-commands block.

D-19 and the job's `timeout-minutes: 30` do not change.

Amendment of 2026-12-05 (author decision of 2026-12-05, quick task 261205-k9d): a `testFixtures` source set holds only
test helpers that tests of other modules consume. Code that any `main` source set needs lives in `main` and is consumed
with a plain project dependency. A module whose only code is test fixtures is a design error. The cause was the first
plan of quick task 261205-dbi, which put shared helpers into the test fixtures of one module, consumed them from `main`
of another through `implementation(testFixtures(...))` and needed a Dokka workaround because the first module's `main`
would have been empty. Review caught it; the build did not.

The build now does. `checkTestFixtures`, registered by `courses.kotlin-library` in every Kotlin module and run by
`check`, resolves the compile and runtime classpaths of `main` and fails when either reaches a variant with a
test-fixtures capability. The failure names the classpath, the edge and the capability. It also fails a module whose
`testFixtures` source set holds code while `main` holds none. The test configurations (`testImplementation`, the
configurations of the JVM test suites, `testFixturesApi` and `testFixturesImplementation`) never reach those classpaths,
so they consume test fixtures freely. CI's Build step names the task for the same reason as the licence and
stale-suppression checks: a build that lost the gate fails instead of skipping it.

The choice of a build-logic check over a Konsist rule rests on what each one sees. Every production configuration
(`api`, `implementation`, `compileOnly`, `compileOnlyApi`, `runtimeOnly`) feeds the compile or the runtime classpath of
`main`, so the resolved graph covers every spelling of the dependency and fixtures that reach `main` through another
module's `api`. A rule over the scripts sees only the text `testFixtures(` on a production line. The check runs per
module, reads the graph through lazy providers, is cacheable, and is safe under the configuration cache and isolated
projects. The empty-`main` flag is included because it is cheap and catches the second sign of the incident.

### Consequences

- Good, because there is one command, `./gradlew check`, that runs every level, and an executor cannot report green
  without the integration tests.
- Good, because the CI jobs run in parallel and still cover everything, and a missing suite wiring would show as a
  missing task.
- Good, because tests do not interfere through shared data, so parallel runs on one Axon Server are safe.
- Bad, because `check` needs a Docker daemon and takes longer than a unit-only loop. The remedy is the documented fast
  loop, not a second aggregate.
- Bad, because the JVM Test Suite API is still `@Incubating`, so a Gradle upgrade can change it. Renovate's pull request
  for that upgrade fails the build first.
- Bad, because the global state of the shared store is never cleaned, so a test that needs a pristine store must start its
  own container.

### Confirmation

- `TestSuitesFunctionalTest` runs TestKit builds that prove `check` depends on every suite, that a failing integration
  test fails `check`, that the suites run in order and that the infrastructure suites use one fork, and that Kover reports
  the code each suite reaches. `ContainerImageInputsFunctionalTest` proves that a new catalog image re-runs the tests.
- `TestNamingArchitectureTest` enforces the suffix rule and the block bodies.
- `koverXmlReport` of any module that applies the convention lists the code reached by every suite; no module needs
  coverage configuration of its own.
- `ci.yml` has the three jobs and the `ci-success` aggregate, which makes all three required through ADR-0001.
- `scripts/ci/test-functional-test-inputs.sh`, run by the `lint` job, proves the decision on real merge commits and
  shallow clones and fails when the list misses a declared `functionalTest` input or a file a fixture copies.
- The canary test of `ConventionsFunctionalTest` proves that a default-mode fixture includes no build and applies
  `courses.root` from a jar with the content of the frozen `plugin-under-test` jar, and `GradleFixture.runAndFail` fails
  a test whose build could not load the conventions, so the parallel suite cannot pass on a fixture that loads nothing.
- `build-logic/build.gradle.kts` rejects, at configuration time, a test class listed for two lanes, and lane 4 runs
  every class the other lists do not name, so the lanes can neither run a class twice nor drop one.
- `scripts/ci/test-dump-java-processes.sh`, run by the `lint` job, proves on a stub `jcmd` that the dump script dumps
  every JVM but the entry of `jcmd` itself, survives a JVM that `jcmd` cannot reach, copies the TestKit daemon logs and never a heap
  dump, prints nothing it dumped, and leaves no `sleep` behind when a TERM ends its wait.
- The `mise` cases of `scripts/ci/test-functional-test-inputs.sh` prove that the pull request #60 shape and a
  comment-only change skip the suite, that a change of `min_version`, `[settings]`, `[env]` or the shfmt and taplo
  entries runs it, that malformed TOML on either side, a failing python3 and a deleted file run it, and that the
  script's job-tool list equals the `install_args` of the `functional-test` job.
- `TestFixturesCheckFunctionalTest` proves that `implementation`, `api`, `compileOnly`, `runtimeOnly`, a
  `requireCapability` declaration and a transitive `api` exposure each fail `checkTestFixtures`, that the test
  configurations pass and an unchanged rerun is up to date, and that test fixtures without `main` code fail;
  `checkTestFixtures` runs from `check` in every Kotlin module, and CI's Build step names it (amendment of 2026-12-05).

## Pros and Cons of the Options

### Three suites from one convention

- Good, because the level is a build concept with its own sources, dependencies, fork settings and task.
- Good, because a new module gets the levels by applying one plugin.
- Bad, because it relies on an incubating Gradle API.

### H2 in PostgreSQL mode

- Good, because it starts in-process, with no container.
- Bad, because it lacks the PostgreSQL features the read models use and gives false confidence, which is worse than a slower
  test.

### `quickCheck` and `fullCheck` aggregates, or `integrationTest` outside `check`

- Good, because a fast loop would exist as a named task.
- Bad, because there would be two meanings of "done" and executors would pick the cheap one. A human can run a single
  suite task.

### One CI job, or one job per suite

- A single job would serialize the unit and integration levels, and a job per suite would repeat the checkout and Gradle
  setup for every level. Parallel jobs split the cost where the cost is: at the Axon Server boundary, and at the TestKit
  suite of `build-logic`, which alone was about two thirds of a single `build` job while it ran serially.

### The shared container holder of `axoniq-testcontainer`

- Good, because it is the library's own mechanism for sharing one container.
- Bad, because its image is the floating `latest`, which can move to a release the project has not verified, even one that
  is marked "do not use" (UP-0007).

### Purging the shared Axon Server between tests

- Good, because every test would start from an empty store.
- Bad, because a purge would delete events that a test running in parallel still reads. Fresh IDs give the isolation
  without that interference (D-16).

### Kover in Phase 3

- Good, because it defers one plugin.
- Bad, because TEST-11 asks for coverage per level in this phase, and adding the plugin later would leave the first suites
  without numbers.

### A Konsist rule over the Gradle scripts for the test-fixtures rule

- Good, because it runs without TestKit and reads like the configuration rule of `ContractsArchitectureTest`.
- Bad, because it sees only one spelling. It misses `requireCapability`, variables, bundles, conventions and transitive
  exposure through another module's `api`, and it reports from the suite of another module.

## More Information

- Decisions: D-15 to D-22, D-11 (test ID sources) and TEST-11, TEST-12, TEST-14.
- Upstream record: [UP-0007](../upstream/0007-shared-testcontainer-latest-image.md), reported as AxonIQ/axoniq-framework#812.
- The amendment of 2026-11-28 (author decision, recorded by quick task 261128-fk7) changes the `integration-test` and
  `compose-smoke` jobs. Revisit it when another module gets an Axon Server integration suite (add its path to both jobs
  and to the gate command of ADR-0004) and when a job approaches its timeout.
- The amendment of 2026-12-02 (quick task 261201-x4k) runs the TestKit suite in four forks. Lower the forks to 3 or 2
  when a CI run shows memory pressure, drop the read-only dependency cache if a fixture build ever fails reading it,
  and revisit the list of included-mode tests when `courses.root` stops reaching the included build. Drop the TestKit
  dependency cache of the `functional-test` job when a restored cache fails a fixture build or its entries evict the
  setup-gradle or Qodana caches.
- The second amendment of 2026-12-02 (quick task 261202-ov2) runs the suite in four lanes. Rebalance the lane lists
  when the `functional-test-results` windows show one lane ending far after the others, revisit the per-test timeout
  when a legitimate test passes 3 minutes on CI, and drop the TestKit dependency cache if its entries evict the
  setup-gradle or Qodana caches or a restored cache fails a fixture build.
- The amendment of 2026-12-05 (quick task 261205-k9d) adds `checkTestFixtures`. When a module gets a second production
  source set, for example the `aot` source set of Spring Boot's AOT plugin, add its classpaths to the check, which reads
  only `main` today.
- Revisit the fork settings when measurements justify in-fork parallelism, the level boundaries when the Axon Server
  boundary stops being the cost driver, and the convention when the JVM Test Suite API leaves incubation.
